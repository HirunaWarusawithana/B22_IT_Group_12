package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.DashboardAndUsersApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.DashboardAndUsersFixture;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardAndUsersApiSteps {

    private final TestContext context;
    private final DashboardAndUsersFixture fixture;
    private DashboardAndUsersApi api;
    private String adminToken;
    private APIResponse summaryResponse;
    private JsonObject summary;
    private APIResponse response;
    private JsonObject result;
    private long targetUserId;
    private String originalClientToken;

    public DashboardAndUsersApiSteps(TestContext context, DashboardAndUsersFixture fixture) {
        this.context = context;
        this.fixture = fixture;
    }

    // Admin sign-in and Dashboard summary
    @Given("I authenticate through the API with the configured Admin account")
    public void authenticateAsAdmin() {
        api = new DashboardAndUsersApi(context.request);
        adminToken = fixture.adminToken();
    }

    @When("I request the Admin Dashboard summary")
    public void requestSummary() {
        summaryResponse = api.dashboardSummary(adminToken);
    }

    @Then("the Dashboard API returns {int} and the success message {string}")
    public void checkDashboardResponse(int statusCode, String message) {
        summary = checkResponse(summaryResponse, statusCode, message).getAsJsonObject("data");
    }

    @When("the M4 shopper buys {int} {string} through the API")
    public void buyPlant(int quantity, String plant) {
        fixture.buyPlant(plant, quantity);
    }

    @Then("the Dashboard API reports {int} additional main categories and {int} additional sub-categories")
    public void checkCategories(int main, int sub) {
        checkIncrease("categories", "mainCategories", main);
        checkIncrease("categories", "subCategories", sub);
    }

    @Then("the Dashboard API reports {int} additional plants and {int} additional low-stock plants")
    public void checkPlants(int total, int lowStock) {
        checkIncrease("plants", "total", total);
        checkIncrease("plants", "lowStock", lowStock);
    }

    @Then("the Dashboard API reports {int} additional sales and a revenue increase of {string}")
    public void checkSales(int total, String expectedRevenue) {
        checkIncrease("sales", "total", total);
        checkRevenue(revenue(fixture.baseline()).add(new BigDecimal(expectedRevenue)));
    }

    @Then("the Dashboard API reports {int} additional Clients, with {int} active and {int} inactive")
    public void checkClients(int total, int active, int inactive) {
        checkIncrease("users", "total", total);
        checkIncrease("users", "active", active);
        checkIncrease("users", "inactive", inactive);
    }

    @Then("the Dashboard API totals match the current category, plant, sales and Client lists")
    public void checkExistingTotals() {
        DashboardAndUsersFixture.Totals lists = fixture.totalsFromLists();
        checkCount("categories", "mainCategories", lists.mainCategories());
        checkCount("categories", "subCategories", lists.subCategories());
        checkCount("plants", "total", lists.plants());
        checkCount("plants", "lowStock", lists.lowStock());
        checkCount("sales", "total", lists.sales());
        checkRevenue(lists.revenue());
        checkCount("users", "total", lists.activeClients() + lists.inactiveClients());
        checkCount("users", "active", lists.activeClients());
        checkCount("users", "inactive", lists.inactiveClients());
    }

    private BigDecimal revenue(JsonObject values) {
        return values.getAsJsonObject("sales").get("revenue").getAsBigDecimal();
    }

    private void checkRevenue(BigDecimal expected) {
        Check.areEqual(expected.stripTrailingZeros(), revenue(summary).stripTrailingZeros(), "Dashboard revenue");
    }

    private void checkIncrease(String section, String field, int increase) {
        int previous = fixture.baseline().getAsJsonObject(section).get(field).getAsInt();
        checkCount(section, field, previous + increase);
    }

    private void checkCount(String section, String field, int expected) {
        int actual = summary.getAsJsonObject(section).get(field).getAsBigDecimal().intValueExact();
        Check.areEqual(expected, actual, section + "." + field);
    }

    // User Management and Client sessions
    @When("I request the Admin user list with query {string}")
    public void requestUsers(String query) {
        Map<String, String> parameters = new LinkedHashMap<>();
        if (!query.isEmpty()) {
            for (String parameter : query.split("&")) {
                String[] parts = parameter.split("=", 2);
                parameters.put(parts[0], parts[1].replace("{key}", fixture.searchKey().toUpperCase(Locale.ROOT)));
            }
        }
        response = api.listUsers(adminToken, parameters);
    }

    @Then("the user list succeeds and contains {string} with a total of {int}")
    public void checkUsers(String usernames, int total) {
        result = checkResponse(response, 200, "Users retrieved successfully").getAsJsonObject("data");
        List<String> actual = new ArrayList<>();
        for (JsonElement item : content()) {
            actual.add(item.getAsJsonObject().get("username").getAsString());
        }
        List<String> expected = usernames.isEmpty() ? List.of() : List.of(usernames.split(", ")).stream().map(fixture::username).toList();
        Check.areEqual(expected, actual, "Client usernames in response order");
        Check.areEqual(total, result.get("totalElements").getAsInt(), "User list total");
    }

    @Then("the default user list begins with the fixture Clients {string}")
    public void checkDefaultOrder(String names) {
        result = checkResponse(response, 200, "Users retrieved successfully").getAsJsonObject("data");
        List<String> actual = new ArrayList<>();
        for (JsonElement item : content()) {
            actual.add(item.getAsJsonObject().get("username").getAsString());
        }
        List<String> expected = List.of(names.split(", ")).stream().map(fixture::username).toList();
        Check.areEqual(expected, actual.stream().limit(expected.size()).toList(), "Newest Clients in the default list");
    }

    @Then("the user list reports page {int} and size {int}")
    public void checkPage(int page, int size) {
        Check.areEqual(page, result.get("page").getAsInt(), "Page number");
        Check.areEqual(size, result.get("size").getAsInt(), "Page size");
    }

    @Then("the user list reports {int} total pages")
    public void checkTotalPages(int pages) {
        Check.areEqual(pages, result.get("totalPages").getAsInt(), "Total pages");
    }

    @Then("every returned record is a Client with all user details")
    public void checkClientRecords() {
        for (JsonElement item : content()) {
            JsonObject record = item.getAsJsonObject();
            Check.areEqual("CLIENT", record.get("role").getAsString(), "User role");
            for (String field : List.of("id", "username", "fullName", "email", "registeredAt", "status")) {
                Check.isTrue(record.has(field) && !record.get(field).isJsonNull(), "Missing user field " + field);
            }
        }
    }

    @Then("every returned Client has status {string}")
    public void checkListedStatus(String status) {
        for (JsonElement item : content()) {
            Check.areEqual(status, item.getAsJsonObject().get("status").getAsString(), "Listed Client status");
        }
    }

    @When("I send the Admin {string} request for Client {string}")
    public void changeClientStatus(String action, String username) {
        targetUserId = fixture.userId(username);
        response = api.changeUserStatus(adminToken, targetUserId, action);
    }

    @When("I send the Admin {string} request for the Admin account")
    public void changeAdminStatus(String action) {
        long id = fixture.adminId();
        response = api.changeUserStatus(adminToken, id, action);
    }

    @When("I send the Admin {string} request for missing user ID {long}")
    public void changeMissingStatus(String action, long id) {
        response = api.changeUserStatus(adminToken, id, action);
    }

    @Then("the Admin user operation returns {int} with message {string}")
    public void checkOperation(int status, String message) {
        JsonObject body = checkResponse(response, status, message);
        result = status < 400 ? body.getAsJsonObject("data") : null;
    }

    @Then("the change response identifies Client {string} as {string}")
    public void checkChange(String username, String status) {
        Check.areEqual(targetUserId, result.get("id").getAsLong(), "Updated Client ID");
        Check.areEqual(fixture.username(username), result.get("username").getAsString(), "Updated Client username");
        Check.areEqual(status, result.get("status").getAsString(), "Updated Client status");
    }

    @When("the M4 shopper signs in through the API")
    public void signInClient() {
        originalClientToken = fixture.clientToken();
    }

    @Then("the original Client session can read the active account")
    public void checkOriginalSession() {
        checkActiveAccount(originalClientToken);
    }

    @Then("the original Client session is rejected")
    public void checkOldToken() {
        checkResponse(api.clientAccount(originalClientToken), 401, "Invalid or expired token");
    }

    @Then("a new Client session can read the active account")
    public void checkNewToken() {
        checkActiveAccount(fixture.clientToken());
    }

    private void checkActiveAccount(String token) {
        JsonObject account = checkResponse(api.clientAccount(token), 200,
                "Account details retrieved successfully").getAsJsonObject("data");
        Check.areEqual(fixture.username("shopper"), account.get("username").getAsString(), "Client username");
        Check.areEqual("ACTIVE", account.get("status").getAsString(), "Client status");
    }

    private JsonArray content() {
        return result.getAsJsonArray("content");
    }

    private JsonObject checkResponse(APIResponse response, int status, String message) {
        Check.areEqual(status, response.status(), "HTTP status for " + response.url());
        JsonObject body = Json.body(response);
        Check.areEqual(status < 400, body.get("success").getAsBoolean(), "API success flag");
        Check.areEqual(message, body.get("message").getAsString(), "API response message");
        return body;
    }
}
