package com.qa_training_app.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.CategoryApi;
import com.qa_training_app.api.AuthApi;
import com.qa_training_app.api.DashboardAndUsersApi;
import com.qa_training_app.api.PlantApi;
import com.qa_training_app.api.PlantsApi;
import com.qa_training_app.api.SaleApi;
import com.qa_training_app.api.SalesApi;
import com.qa_training_app.config.Config;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntFunction;
import java.util.function.LongFunction;

/** Creates scenario-specific data through the shared app's APIs. */
public class DashboardAndUsersFixture {

    private static final int LOW_STOCK_THRESHOLD = 5;

    private final TestContext context;
    private final String suffix = UUID.randomUUID().toString().substring(0, 8);
    private final String searchKey = "m4" + suffix;
    private final String password = "Test!5" + suffix;
    private final Map<String, JsonObject> clients = new HashMap<>();
    private final Map<String, Long> plants = new HashMap<>();
    private final Map<String, Instant> purchaseDates = new HashMap<>();
    private final LinkedList<Long> categories = new LinkedList<>();
    private final List<Long> sales = new ArrayList<>();
    private APIRequestContext publicRequests;
    private APIRequestContext adminRequests;
    private JsonObject admin;
    private JsonObject baseline;
    private long succulent;

    public DashboardAndUsersFixture(TestContext context) {
        this.context = context;
    }

    public String searchKey() {
        return searchKey;
    }

    public String username(String name) {
        return name + "_" + searchKey;
    }

    public String plantName(String name) {
        return name + " " + searchKey;
    }

    public long adminId() {
        adminToken();
        return admin.getAsJsonObject("user").get("id").getAsLong();
    }

    public String adminToken() {
        if (admin == null) {
            APIResponse login = new AdminAuthApi(publicRequests()).login(Config.adminUsername(), Config.adminPassword());
            admin = data(login, 200, "sign in as Admin");
        }
        return admin.get("token").getAsString();
    }

    public String clientToken() {
        APIResponse login = new AuthApi(publicRequests()).login(username("shopper"), password);
        return data(login, 200, "sign in as the fixture Client").get("token").getAsString();
    }

    public JsonObject baseline() {
        return baseline;
    }

    private void rememberDashboard() {
        if (baseline == null) {
            baseline = data(api().dashboardSummary(adminToken()), 200, "read the initial Dashboard");
        }
    }

    public void seedClients() {
        registerShopper();
        registerClient("zoo", "Zoo M4", "zoo");
        registerClient("amber", "Amber M4", "maple");
        deactivateClient("amber");
    }

    public void addPaginationClients() {
        for (int i = 1; i <= 8; i++) {
            String name = "page%02d".formatted(i);
            registerClient(name, "Page Client " + i, name);
        }
    }

    public void registerShopper() {
        rememberDashboard();
        if (!clients.containsKey("shopper")) {
            registerClient("shopper", "M4 Shopper", "shopper");
        }
    }

    private void registerClient(String name, String fullName, String emailPrefix) {
        APIResponse response = new AuthApi(publicRequests()).registerLikeTheBrowser(fullName, emailPrefix + "-" + searchKey + "@example.com",
                username(name), password);
        clients.put(name, data(response, 201, "register fixture Client " + name));
    }

    public long userId(String name) {
        return clients.get(name).get("id").getAsLong();
    }

    public Instant registeredAt(String name) {
        return Instant.parse(clients.get(name).get("registeredAt").getAsString());
    }

    public void seedInventoryAndSales() {
        registerShopper();
        long indoor = createCategory("I", null);
        long outdoor = createCategory("O", null);
        succulent = createCategory("S", indoor);
        long ferns = createCategory("F", indoor);
        long herbs = createCategory("H", outdoor);
        long aloe = createPlant("Aloe Vera", succulent, "12.50", 20);
        createPlant("Jade Plant", succulent, "8.50", 3);
        createPlant("Boston Fern", ferns, "8.00", 0);
        createPlant("Basil", herbs, "4.20", 5);
        createPlant("Mint", herbs, "3.20", 4);

        recordSale(data(new SaleApi(adminRequests()).create(aloe, 2), 201, "create the Admin sale"));
        buyPlant("Mint", 1);
        // Restore the stock levels the Dashboard scenario needs after recording the two sales.
        setStock("Aloe Vera", 20);
        setStock("Mint", 4);
    }

    public void seedPremiumPlant() {
        createPlant("Premium Aloe", succulent, "1250.00", 10);
    }

    public void setStock(String plant, int quantity) {
        long id = plantId(plant);
        PlantApi plantApi = new PlantApi(adminRequests());
        JsonObject saved = data(plantApi.get(id), 200, "read fixture plant " + plant);
        data(plantApi.update(id, Map.of(
                "name", saved.get("name").getAsString(),
                "categoryId", saved.get("categoryId").getAsLong(),
                "price", saved.get("price").getAsBigDecimal(),
                "quantity", quantity)), 200, "set fixture stock for " + plant);
    }

    public long stock(String plant) {
        return data(new PlantApi(adminRequests()).get(plantId(plant)), 200, "read stock for " + plant)
                .get("quantity").getAsLong();
    }

    private void deactivateClient(String name) {
        data(api().changeUserStatus(adminToken(), userId(name), "deactivate"), 200,
                "deactivate fixture Client " + name);
    }

    public void buyPlant(String plant, int quantity) {
        JsonObject purchase = data(api().purchase(clientToken(), plantId(plant), quantity), 201, "buy " + plant);
        recordSale(purchase);
        purchaseDates.put(plant, Instant.parse(purchase.get("purchaseDate").getAsString()));
    }

    public Instant purchaseDate(String plant) {
        return purchaseDates.get(plant);
    }

    private void recordSale(JsonObject sale) {
        sales.add(sale.get("id").getAsLong());
    }

    private long createCategory(String code, Long parent) {
        APIResponse created = new CategoryApi(adminRequests()).create(code + suffix, parent);
        long id = data(created, 201, "create fixture category").get("id").getAsLong();
        categories.addFirst(id); // Remove sub-categories before their parents.
        return id;
    }

    private long createPlant(String name, long category, String price, int stock) {
        APIResponse created = new PlantApi(adminRequests()).create(Map.of(
                "name", plantName(name), "categoryId", category, "price", new BigDecimal(price), "quantity", stock));
        long id = data(created, 201, "create fixture plant " + name).get("id").getAsLong();
        plants.put(name, id);
        return id;
    }

    public long plantId(String name) {
        return plants.get(name);
    }

    public int countLowStockPlants(int totalPlants) {
        APIResponse response = new PlantsApi(adminRequests()).plantsInStock();
        Check.areEqual(200, response.status(), "Read plants in stock");
        int atOrAboveThreshold = 0;
        for (JsonElement plant : Json.body(response).getAsJsonArray("data")) {
            if (plant.getAsJsonObject().get("quantity").getAsInt() >= LOW_STOCK_THRESHOLD) {
                atOrAboveThreshold++;
            }
        }
        // Subtract from the full total so zero-stock plants count as low stock too.
        return totalPlants - atOrAboveThreshold;
    }

    public Totals totalsFromLists() {
        CategoryApi categoryApi = new CategoryApi(adminRequests());
        int main = arraySize(categoryApi.mainCategories());
        int sub = arraySize(categoryApi.subCategories());
        List<JsonObject> allPlants = readPages(page -> new PlantApi(adminRequests()).list(page));
        int lowStock = (int) allPlants.stream()
                .filter(plant -> plant.get("quantity").getAsInt() < LOW_STOCK_THRESHOLD).count();
        List<JsonObject> allSales = readPages(page -> new SalesApi(adminRequests()).list(page));
        BigDecimal revenue = allSales.stream().map(sale -> sale.get("totalPrice").getAsBigDecimal())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int active = clientCount("ACTIVE");
        int inactive = clientCount("INACTIVE");
        return new Totals(main, sub, allPlants.size(), lowStock, allSales.size(), revenue, active, inactive);
    }

    private int clientCount(String status) {
        return data(api().listUsers(adminToken(), Map.of("status", status, "size", "1")), 200, "count Clients")
                .get("totalElements").getAsInt();
    }

    private int arraySize(APIResponse response) {
        Check.areEqual(200, response.status(), "Read categories");
        return Json.body(response).getAsJsonArray("data").size();
    }

    private List<JsonObject> readPages(IntFunction<APIResponse> request) {
        List<JsonObject> rows = new ArrayList<>();
        int pages;
        int page = 1;
        do {
            JsonObject result = data(request.apply(page), 200, "read list page " + page);
            for (JsonElement element : result.getAsJsonArray("content")) {
                rows.add(element.getAsJsonObject());
            }
            pages = result.get("totalPages").getAsInt();
        } while (++page <= pages);
        return rows;
    }

    public void cleanUp() {
        if (sales.isEmpty() && plants.isEmpty() && categories.isEmpty()) {
            return;
        }
        List<String> failures = new ArrayList<>();
        SalesApi salesApi = new SalesApi(adminRequests());
        // The sell form navigates on success. Find its sale by this scenario's unique plant.
        Long premiumPlant = plants.get("Premium Aloe");
        if (premiumPlant != null) {
            try {
                JsonObject result = data(salesApi.searchSales(plantName("Premium Aloe")), 200, "find the browser sale");
                for (JsonElement element : result.getAsJsonArray("content")) {
                    JsonObject sale = element.getAsJsonObject();
                    if (sale.get("plantId").getAsLong() == premiumPlant
                            && "ADMIN".equals(sale.get("customerType").getAsString())) {
                        recordSale(sale);
                    }
                }
            } catch (AssertionError | RuntimeException error) {
                failures.add("Could not find the sale created in the browser: " + error.getMessage());
            }
        }
        remove(sales, salesApi::deleteSale, failures);
        remove(plants.values(), new PlantApi(adminRequests())::delete, failures);
        remove(categories, new CategoryApi(adminRequests())::delete, failures);
        Check.isTrue(failures.isEmpty(), String.join("\n", failures));
    }

    private void remove(Iterable<Long> ids, LongFunction<APIResponse> delete, List<String> failures) {
        for (long id : ids) {
            try {
                APIResponse response = delete.apply(id);
                if (!response.ok() && response.status() != 404) {
                    failures.add("Could not remove fixture record: " + response.url() + " returned " + response.status());
                }
            } catch (RuntimeException error) {
                failures.add("Could not remove fixture record " + id + ": " + error.getMessage());
            }
        }
    }

    private DashboardAndUsersApi api() {
        return new DashboardAndUsersApi(publicRequests());
    }

    private APIRequestContext publicRequests() {
        if (publicRequests == null) {
            publicRequests = context.request != null ? context.request : context.playwright.request()
                    .newContext(new APIRequest.NewContextOptions().setBaseURL(Config.baseUrl()));
        }
        return publicRequests;
    }

    private APIRequestContext adminRequests() {
        if (adminRequests == null) {
            adminRequests = context.playwright.request().newContext(new APIRequest.NewContextOptions()
                    .setBaseURL(Config.baseUrl()).setExtraHTTPHeaders(Map.of("Authorization", "Bearer " + adminToken())));
        }
        return adminRequests;
    }

    private JsonObject data(APIResponse response, int expected, String action) {
        Check.areEqual(expected, response.status(), "Could not " + action);
        JsonObject body = Json.body(response);
        Check.areEqual(true, body.get("success").getAsBoolean(), "Could not " + action);
        return body.getAsJsonObject("data");
    }

    public record Totals(int mainCategories, int subCategories, int plants, int lowStock, int sales,
                         BigDecimal revenue, int activeClients, int inactiveClients) {}
}
