package com.qa_training_app.utils;

import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.CategoryApi;
import com.qa_training_app.api.DashboardAndUsersApi;
import com.qa_training_app.api.PlantApi;
import com.qa_training_app.api.SaleApi;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.zip.ZipFile;

/** Builds test data through the app and isolates the scenarios that depend on exact totals. */
public class DashboardAndUsersFixture implements AutoCloseable {

    private static final String SCHEMA = "qa_training_m4_suite";
    private static final LocalDateTime BASE_DATE = LocalDateTime.of(2026, 11, 25, 19, 0);
    private static final LocalDateTime ALOE_PURCHASED_AT = BASE_DATE.plusDays(1).plusMinutes(17);
    public static final LocalDateTime MINT_SOLD_AT = BASE_DATE.plusDays(1).plusMinutes(15);
    private static AppServer app;
    private static Settings settings;

    private final TestContext context;
    private Connection connection;
    private APIRequestContext publicRequests;
    private APIRequestContext adminRequests;
    private String adminToken;

    public DashboardAndUsersFixture(TestContext context) {
        this.context = context;
    }

    public void open() throws Exception {
        startApp();
        context.baseUrl = app.baseUrl();
        connection = settings.connectToSchema();
        try {
            if (!SCHEMA.equals(connection.getCatalog())
                    || readLong("SELECT GET_LOCK('qa_training_m4_suite:scenario', 60)") != 1) {
                throw new SQLException("Could not lock the dedicated Dashboard and User Management test schema.");
            }
            resetData();
        } catch (SQLException | RuntimeException error) {
            try {
                close();
            } catch (SQLException closeError) {
                error.addSuppressed(closeError);
            }
            throw error;
        }
    }

    private static synchronized void startApp() throws Exception {
        if (app != null) {
            return;
        }
        Settings local = Settings.load();
        local.ensureSchema();
        app = AppServer.startIsolated(local.jdbcUrl(), Map.of(
                "SPRING_DATASOURCE_USERNAME", local.databaseUsername(),
                "SPRING_DATASOURCE_PASSWORD", local.databasePassword()));
        settings = local;
    }

    public static synchronized void stopApp() {
        if (app != null) {
            app.close();
            app = null;
            settings = null;
        }
    }

    /** The app has no API for removing clients and restoring the default-account baseline. */
    private void resetData() throws SQLException {
        connection.setAutoCommit(false);
        try {
            userId("user");
            userId(adminUsername());
            execute("DELETE FROM sales");
            execute("DELETE FROM plants");
            execute("DELETE FROM categories WHERE parent_id IS NOT NULL");
            execute("DELETE FROM categories");
            execute("DELETE FROM revoked_tokens");
            execute("DELETE FROM users WHERE role = 'CLIENT' AND username <> 'user'");
            execute("UPDATE users SET status = 'ACTIVE', token_version = token_version + 1, created_at = ? "
                    + "WHERE role = 'CLIENT' AND username = 'user'", BASE_DATE.minusDays(2));
            connection.commit();
        } catch (SQLException | RuntimeException error) {
            connection.rollback();
            throw error;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    public String adminUsername() {
        return settings.adminUsername();
    }

    public String adminPassword() {
        return settings.adminPassword();
    }

    public String clientPassword() {
        return settings.clientPassword();
    }

    public String adminToken() {
        if (adminToken == null) {
            APIResponse login = new AdminAuthApi(publicRequests()).login(adminUsername(), adminPassword());
            adminToken = token(login, "Admin");
        }
        return adminToken;
    }

    public String clientToken() {
        return token(fixtureApi().loginClient("user", clientPassword()), "Client");
    }

    private String token(APIResponse login, String role) {
        String token = data(login, 200, "sign in as the test " + role).get("token").getAsString();
        Check.isTrue(!token.isBlank(), role + " login returned an empty token");
        return token;
    }

    public void seedClients() throws SQLException {
        registerClient("zoo_m4", "Zoo M4", "zoo@m4.example", BASE_DATE.minusDays(1));
        registerClient("amber_m4", "Amber M4", "amber@maple-m4.example", BASE_DATE);
        deactivateClient("amber_m4");
    }

    public void addPaginationClients() throws SQLException {
        for (int i = 1; i <= 8; i++) {
            String username = "m4page%02d".formatted(i);
            registerClient(username, "Page Client " + i, username + "@m4.example", BASE_DATE.plusMinutes(i));
        }
    }

    private void registerClient(String username, String fullName, String email, LocalDateTime createdAt)
            throws SQLException {
        String password = "Test!5" + UUID.randomUUID().toString().substring(0, 12);
        APIResponse response = fixtureApi().registerClient(fullName, email, username, password);
        data(response, 201, "register test Client " + username);
        execute("UPDATE users SET created_at = ? WHERE username = ?", createdAt, username);
    }

    public void seedInventoryAndSales() throws SQLException {
        CategoryApi categories = new CategoryApi(adminRequests());
        long indoor = createCategory(categories, "Indoor", null);
        long outdoor = createCategory(categories, "Outdoor", null);
        long succulent = createCategory(categories, "Succulent", indoor);
        long ferns = createCategory(categories, "Ferns", indoor);
        long herbs = createCategory(categories, "Herbs", outdoor);
        long aloe = createPlant("Aloe Vera", succulent, "12.50", 20);
        createPlant("Jade Plant", succulent, "8.50", 3);
        createPlant("Boston Fern", ferns, "8.00", 0);
        createPlant("Basil", herbs, "4.20", 5);
        long mint = createPlant("Mint", herbs, "3.20", 4);

        APIResponse sale = new SaleApi(adminRequests()).create(aloe, 2);
        setSaleDate(data(sale, 201, "create the Aloe Vera Admin sale"), MINT_SOLD_AT.minusMinutes(3));
        buyPlant(mint, MINT_SOLD_AT);
        // Restore the scenario's current-stock preconditions after recording its historical sales.
        setStock("Aloe Vera", 20);
        setStock("Mint", 4);
    }

    public void seedPremiumPlant() {
        CategoryApi categories = new CategoryApi(adminRequests());
        long succulent = -1;
        APIResponse response = categories.subCategories();
        Check.areEqual(200, response.status(), "Read fixture sub-categories");
        for (var item : Json.body(response).getAsJsonArray("data")) {
            JsonObject category = item.getAsJsonObject();
            if ("Succulent".equals(category.get("name").getAsString())) {
                succulent = category.get("id").getAsLong();
                break;
            }
        }
        Check.isTrue(succulent > 0, "The Succulent fixture category is missing");
        createPlant("Premium Aloe", succulent, "1250.00", 10);
    }

    public void setStock(String plant, int quantity) throws SQLException {
        long id = plantId(plant);
        PlantApi plants = new PlantApi(adminRequests());
        JsonObject saved = data(plants.get(id), 200, "read fixture plant " + plant);
        data(plants.update(id, Map.of(
                "name", saved.get("name").getAsString(),
                "categoryId", saved.get("categoryId").getAsLong(),
                "price", saved.get("price").getAsBigDecimal(),
                "quantity", quantity)), 200, "set fixture stock for " + plant);
    }

    public long stock(String plant) throws SQLException {
        PlantApi plants = new PlantApi(adminRequests());
        return data(plants.get(plantId(plant)), 200, "read fixture stock for " + plant).get("quantity").getAsLong();
    }

    public void seedPurchasesForInactiveClient() throws SQLException {
        buyPlant(plantId("Aloe Vera"), ALOE_PURCHASED_AT);
        setStock("Aloe Vera", 20);
        deactivateClient("user");
    }

    private void deactivateClient(String username) throws SQLException {
        data(fixtureApi().changeUserStatus(adminToken(), userId(username), "deactivate"), 200,
                "deactivate fixture Client " + username);
    }

    private void buyPlant(long plantId, LocalDateTime soldAt) throws SQLException {
        APIResponse purchase = fixtureApi().purchase(clientToken(), plantId, 1);
        setSaleDate(data(purchase, 201, "create a fixture purchase"), soldAt);
    }

    private void setSaleDate(JsonObject sale, LocalDateTime soldAt) throws SQLException {
        // The sale endpoints always use the current time. Set dates needed by the Sri Lanka time checks.
        execute("UPDATE sales SET sold_at = ? WHERE id = ?", soldAt, sale.get("id").getAsLong());
    }

    private long createCategory(CategoryApi categories, String name, Long parent) {
        return data(categories.create(name, parent), 201, "create fixture category " + name).get("id").getAsLong();
    }

    private long createPlant(String name, long category, String price, int stock) {
        APIResponse created = new PlantApi(adminRequests()).create(Map.of(
                "name", name, "categoryId", category, "price", new BigDecimal(price), "quantity", stock));
        return data(created, 201, "create fixture plant " + name).get("id").getAsLong();
    }

    private DashboardAndUsersApi fixtureApi() {
        return new DashboardAndUsersApi(publicRequests());
    }

    private APIRequestContext publicRequests() {
        if (publicRequests == null) {
            publicRequests = context.request != null ? context.request : context.playwright.request()
                    .newContext(new APIRequest.NewContextOptions().setBaseURL(context.baseUrl));
        }
        return publicRequests;
    }

    private APIRequestContext adminRequests() {
        if (adminRequests == null) {
            adminRequests = context.playwright.request().newContext(new APIRequest.NewContextOptions()
                    .setBaseURL(context.baseUrl).setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + adminToken())));
        }
        return adminRequests;
    }

    private JsonObject data(APIResponse response, int expected, String action) {
        Check.areEqual(expected, response.status(), "Setup could not " + action);
        JsonObject body = Json.body(response);
        Check.areEqual(true, body.get("success").getAsBoolean(), "Setup could not " + action);
        return body.getAsJsonObject("data");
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
                throw new SQLException("Required Dashboard and User Management test data is missing.");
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

    @Override
    public void close() throws SQLException {
        if (connection != null) {
            connection.close();
            connection = null;
        }
    }

    private record Settings(String jdbcUrl, String serverUrl, String databaseUsername, String databasePassword,
                            String adminUsername, String adminPassword, String clientPassword) {

        static Settings load() throws IOException {
            Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
            Object local;
            Path file = Path.of("app", "application.yml");
            try (InputStream input = Files.newInputStream(file)) {
                local = yaml.load(input);
            }
            Object defaults;
            try (ZipFile jar = new ZipFile(AppServer.applicationJar().toFile());
                 InputStream input = jar.getInputStream(jar.getEntry("BOOT-INF/classes/application.yml"))) {
                defaults = yaml.load(input);
            }
            String configuredUrl = setting("SPRING_DATASOURCE_URL", local, null, "spring.datasource.url");
            if (!configuredUrl.startsWith("jdbc:mysql://")) {
                throw new IllegalArgumentException("Set a local MySQL JDBC URL in app/application.yml.");
            }
            URI uri = URI.create(configuredUrl.substring("jdbc:".length()));
            String host = uri.getHost();
            if (!("localhost".equals(host) || "127.0.0.1".equals(host)) || uri.getUserInfo() != null) {
                throw new IllegalArgumentException("Dashboard and User Management tests require a local MySQL server.");
            }
            int port = uri.getPort() == -1 ? 3306 : uri.getPort();
            String server = "jdbc:mysql://" + host + ":" + port + "/";
            String client = setting("APP_SEED_CLIENT_USERNAME", local, defaults, "app.seed.client.username");
            Check.areEqual("user", client, "Configured default Client username");
            return new Settings(server + SCHEMA + "?serverTimezone=UTC", server,
                    setting("SPRING_DATASOURCE_USERNAME", local, null, "spring.datasource.username"),
                    setting("SPRING_DATASOURCE_PASSWORD", local, null, "spring.datasource.password"),
                    setting("QA_ADMIN_USERNAME", local, defaults, "app.seed.admin.username"),
                    setting("QA_ADMIN_PASSWORD", local, defaults, "app.seed.admin.password"),
                    setting("QA_CLIENT_PASSWORD", local, defaults, "app.seed.client.password"));
        }

        private static String setting(String environmentName, Object local, Object defaults, String key) {
            String override = System.getenv(environmentName);
            if (override != null) {
                return override;
            }
            Object value = valueAt(local, key);
            if (value == null) {
                value = valueAt(defaults, key);
            }
            if (value == null) {
                throw new IllegalStateException("Set " + key + " in app/application.yml.");
            }
            return value.toString();
        }

        private static Object valueAt(Object node, String path) {
            for (String key : path.split("\\.")) {
                if (!(node instanceof Map<?, ?> map)) {
                    return null;
                }
                node = map.get(key);
            }
            return node;
        }

        Connection connectToSchema() throws SQLException {
            return DriverManager.getConnection(jdbcUrl, databaseUsername, databasePassword);
        }

        void ensureSchema() throws SQLException {
            try {
                connectToSchema().close();
            } catch (SQLException error) {
                if (error.getErrorCode() != 1049) {
                    throw schemaError(error);
                }
                try (Connection connection = DriverManager.getConnection(serverUrl, databaseUsername, databasePassword);
                     Statement statement = connection.createStatement()) {
                    statement.execute("CREATE DATABASE IF NOT EXISTS " + SCHEMA);
                } catch (SQLException createError) {
                    throw schemaError(createError);
                }
            }
        }

        private SQLException schemaError(SQLException cause) {
            return new SQLException("Cannot open the dedicated " + SCHEMA + " schema. Check local MySQL and "
                    + "grant the database user in app/application.yml access to this schema.", cause);
        }
    }
}
