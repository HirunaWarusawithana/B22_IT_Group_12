package com.qa_training_app.utils;

import com.qa_training_app.config.Config;

import java.math.BigDecimal;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Seeds only the dedicated local schema, with dates independent of test execution time. */
public class M4Fixture implements AutoCloseable {

    private static final String SCHEMA = "qa_training_m4_suite";
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2026, 11, 25, 19, 0);
    private static final LocalDateTime ALOE_PURCHASED_AT = BASE_DATE.plusDays(1).plusMinutes(17);
    public static final LocalDateTime MINT_SOLD_AT = BASE_DATE.plusDays(1).plusMinutes(15);

    private Connection connection;

    public void open() throws SQLException {
        String jdbcUrl = Config.requiredEnvironmentVariable("SPRING_DATASOURCE_URL");
        validateUrl(jdbcUrl);
        connection = DriverManager.getConnection(jdbcUrl,
                Config.requiredEnvironmentVariable("SPRING_DATASOURCE_USERNAME"),
                Config.requiredEnvironmentVariable("SPRING_DATASOURCE_PASSWORD"));
        try {
            if (!SCHEMA.equals(connection.getCatalog())
                    || readLong("SELECT GET_LOCK('qa_training_m4_suite:scenario', 60)") != 1) {
                throw new SQLException("Could not lock the dedicated M4 test schema.");
            }
            transaction(() -> {
                userId("user");
                userId(Config.requiredEnvironmentVariable("QA_ADMIN_USERNAME"));
                execute("DELETE FROM sales");
                execute("DELETE FROM plants");
                execute("DELETE FROM categories WHERE parent_id IS NOT NULL");
                execute("DELETE FROM categories");
                execute("DELETE FROM revoked_tokens");
                execute("DELETE FROM users WHERE role = 'CLIENT' AND username <> 'user'");
                execute("UPDATE users SET status = 'ACTIVE', token_version = token_version + 1, created_at = ? "
                        + "WHERE role = 'CLIENT' AND username = 'user'", BASE_DATE.minusDays(2));
            });
        } catch (SQLException | RuntimeException error) {
            try {
                close();
            } catch (SQLException closeError) {
                error.addSuppressed(closeError);
            }
            throw error;
        }
    }

    private static void validateUrl(String jdbcUrl) {
        if (!jdbcUrl.startsWith("jdbc:mysql://")) {
            throw new IllegalArgumentException("Set SPRING_DATASOURCE_URL to the local " + SCHEMA + " MySQL schema.");
        }
        URI uri = URI.create(jdbcUrl.substring("jdbc:".length()));
        if (!("127.0.0.1".equals(uri.getHost()) || "localhost".equals(uri.getHost()))
                || !("/" + SCHEMA).equals(uri.getPath()) || uri.getUserInfo() != null) {
            throw new IllegalArgumentException("M4 fixtures are restricted to the local " + SCHEMA + " MySQL schema.");
        }
    }

    public void seedClients() throws SQLException {
        transaction(() -> {
            insertClient("zoo_m4", "Zoo M4", "zoo@m4.example", "ACTIVE", BASE_DATE.minusDays(1));
            insertClient("amber_m4", "Amber M4", "amber@maple-m4.example", "INACTIVE", BASE_DATE);
        });
    }

    public void addPaginationClients() throws SQLException {
        transaction(() -> {
            for (int i = 1; i <= 8; i++) {
                String username = "m4page%02d".formatted(i);
                insertClient(username, "Page Client " + i, username + "@m4.example", "ACTIVE",
                        BASE_DATE.plusMinutes(i));
            }
        });
    }

    private void insertClient(String username, String fullName, String email, String status, LocalDateTime createdAt)
            throws SQLException {
        execute("""
                INSERT INTO users (username, full_name, email, password_hash, role, status, created_at)
                SELECT ?, ?, ?, password_hash, 'CLIENT', ?, ? FROM users WHERE username = 'user'
                """, username, fullName, email, status, createdAt);
    }

    public void seedInventoryAndSales() throws SQLException {
        transaction(() -> {
            // Explicit fixture IDs keep category and plant relationships visible.
            execute("""
                    INSERT INTO categories (id, name, parent_id, created_at)
                    VALUES (1, 'Indoor', NULL, ?), (2, 'Outdoor', NULL, ?)
                    """, BASE_DATE, BASE_DATE);
            execute("""
                    INSERT INTO categories (id, name, parent_id, created_at)
                    VALUES (3, 'Succulent', 1, ?), (4, 'Ferns', 1, ?), (5, 'Herbs', 2, ?)
                    """, BASE_DATE, BASE_DATE, BASE_DATE);
            execute("""
                    INSERT INTO plants (name, category_id, price, quantity, created_at)
                    VALUES ('Aloe Vera', 3, 12.50, 20, ?), ('Jade Plant', 3, 8.50, 3, ?),
                           ('Boston Fern', 4, 8.00, 0, ?), ('Basil', 5, 4.20, 5, ?), ('Mint', 5, 3.20, 4, ?)
                    """, BASE_DATE, BASE_DATE, BASE_DATE, BASE_DATE, BASE_DATE);
            insertSale("Aloe Vera", null, 2, new BigDecimal("12.50"), MINT_SOLD_AT.minusMinutes(3));
            insertSale("Mint", userId("user"), 1, new BigDecimal("3.20"), MINT_SOLD_AT);
        });
    }

    public void seedPremiumPlant() throws SQLException {
        execute("""
                INSERT INTO plants (name, category_id, price, quantity, created_at)
                VALUES ('Premium Aloe', 3, 1250.00, 10, ?)
                """, BASE_DATE);
    }

    public void setStock(String plant, int quantity) throws SQLException {
        execute("UPDATE plants SET quantity = ? WHERE id = ?", quantity, plantId(plant));
    }

    public long stock(String plant) throws SQLException {
        return readLong("SELECT quantity FROM plants WHERE name = ?", plant);
    }

    public void seedPurchasesForInactiveClient() throws SQLException {
        transaction(() -> {
            insertSale("Aloe Vera", userId("user"), 1, new BigDecimal("12.50"), ALOE_PURCHASED_AT);
            execute("UPDATE users SET status = 'INACTIVE' WHERE username = 'user'");
        });
    }

    private void insertSale(String plant, Long buyer, int quantity, BigDecimal unitPrice, LocalDateTime soldAt)
            throws SQLException {
        execute("""
                INSERT INTO sales (plant_id, customer_id, quantity, unit_price, total_price, sold_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """, plantId(plant), buyer, quantity, unitPrice, unitPrice.multiply(BigDecimal.valueOf(quantity)),
                soldAt);
    }

    public long userId(String username) throws SQLException {
        return readLong("SELECT id FROM users WHERE username = ?", username);
    }

    public long plantId(String name) throws SQLException {
        return readLong("SELECT id FROM plants WHERE name = ?", name);
    }

    private long readLong(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(sql, parameters);
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                throw new SQLException("Required M4 fixture row is missing.");
            }
            return rows.getLong(1);
        }
    }

    private void execute(String sql, Object... parameters) throws SQLException {
        try (PreparedStatement statement = prepare(sql, parameters)) {
            statement.executeUpdate();
        }
    }

    private PreparedStatement prepare(String sql, Object... parameters) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql);
        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
        return statement;
    }

    private void transaction(SqlWork work) throws SQLException {
        connection.setAutoCommit(false);
        try {
            work.run();
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    @Override
    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
            connection = null;
        }
    }

    @FunctionalInterface
    private interface SqlWork {
        void run() throws SQLException;
    }
}
