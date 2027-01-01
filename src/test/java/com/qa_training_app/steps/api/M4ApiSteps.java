package com.qa_training_app.steps.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;
import com.qa_training_app.api.AdminAuthApi;
import com.qa_training_app.api.M4Api;
import com.qa_training_app.config.Config;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.M4Fixture;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class M4ApiSteps {

    private final TestContext context;
    private final M4Fixture fixture;
    private M4Api api;
    private String adminToken;
    private APIResponse summaryResponse;
    private JsonObject summary;
    private APIResponse response;
    private JsonObject result;
    private long targetUserId;
    private String originalClientToken;

    public M4ApiSteps(TestContext context, M4Fixture fixture) {
        this.context = context;
        this.fixture = fixture;
    }

    // Admin sign-in and Dashboard summary
    @Given("I authenticate through the API with the configured Admin account")
    public void authenticateAsAdmin() {
        api = new M4Api(context.request);
        APIResponse response = new AdminAuthApi(context.request).login(
                Config.requiredEnvironmentVariable("QA_ADMIN_USERNAME"),
                Config.requiredEnvironmentVariable("QA_ADMIN_PASSWORD"));
        adminToken = loginToken(response, "Admin");
    }

    @When("I request the Admin Dashboard summary")
    public void requestSummary() {
        summaryResponse = api.dashboardSummary(adminToken);
    }

    @Then("the Dashboard API returns {int} and the success message {string}")
    public void checkDashboardResponse(int statusCode, String message) {
        summary = checkResponse(summaryResponse, statusCode, message).getAsJsonObject("data");
    }

    @When("the default Client buys {int} {string} through the API")
    public void buyPlant(int quantity, String plant) throws SQLException {
        APIResponse response = api.purchase(authenticateClient(), fixture.plantId(plant), quantity);
        Check.areEqual(201, response.status(), "Client purchase HTTP status");
        Check.areEqual(true, Json.body(response).get("success").getAsBoolean(), "Client purchase success flag");
    }

    @Then("the Dashboard API reports {int} main categories and {int} sub-categories")
    public void checkCategories(int main, int sub) {
        checkCount("categories", "mainCategories", main);
        checkCount("categories", "subCategories", sub);
    }

    @Then("the Dashboard API reports {int} plants and {int} low-stock plants")
    public void checkPlants(int total, int lowStock) {
        checkCount("plants", "total", total);
        checkCount("plants", "lowStock", lowStock);
    }

    @Then("the Dashboard API reports {int} sales and revenue of {string}")
    public void checkSales(int total, String expectedRevenue) {
        checkCount("sales", "total", total);
        BigDecimal revenue = summary.getAsJsonObject("sales").get("revenue").getAsBigDecimal();
        Check.areEqual(new BigDecimal(expectedRevenue).stripTrailingZeros(), revenue.stripTrailingZeros(),
                "Dashboard revenue");
    }

    @Then("the Dashboard API reports a Client total of {int}, with {int} active and {int} inactive")
    public void checkClients(int total, int active, int inactive) {
        checkCount("users", "total", total);
        checkCount("users", "active", active);
        checkCount("users", "inactive", inactive);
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
                parameters.put(parts[0], parts[1]);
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
        List<String> expected = usernames.isEmpty() ? List.of() : List.of(usernames.split(", "));
        Check.areEqual(expected, actual, "Client usernames in response order");
        Check.areEqual(total, result.get("totalElements").getAsInt(), "User list total");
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
    public void changeClientStatus(String action, String username) throws SQLException {
        targetUserId = fixture.userId(username);
        response = api.changeUserStatus(adminToken, targetUserId, action);
    }

    @When("I send the Admin {string} request for the Admin account")
    public void changeAdminStatus(String action) throws SQLException {
        long id = fixture.userId(Config.requiredEnvironmentVariable("QA_ADMIN_USERNAME"));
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
        Check.areEqual(username, result.get("username").getAsString(), "Updated Client username");
        Check.areEqual(status, result.get("status").getAsString(), "Updated Client status");
    }

    @When("the default Client signs in through the API")
    public void signInClient() {
        originalClientToken = authenticateClient();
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
        checkActiveAccount(authenticateClient());
    }

    private void checkActiveAccount(String token) {
        JsonObject account = checkResponse(api.clientAccount(token), 200,
                "Account details retrieved successfully").getAsJsonObject("data");
        Check.areEqual("user", account.get("username").getAsString(), "Client username");
        Check.areEqual("ACTIVE", account.get("status").getAsString(), "Client status");
    }

    private JsonArray content() {
        return result.getAsJsonArray("content");
    }

    private String authenticateClient() {
        return loginToken(api.loginClient("user", Config.requiredEnvironmentVariable("QA_CLIENT_PASSWORD")), "Client");
    }

    private String loginToken(APIResponse response, String role) {
        Check.areEqual(200, response.status(), role + " login HTTP status");
        JsonObject body = Json.body(response);
        Check.areEqual(true, body.get("success").getAsBoolean(), role + " login success flag");
        String token = body.getAsJsonObject("data").get("token").getAsString();
        Check.isTrue(!token.isBlank(), role + " login returned an empty token");
        return token;
    }

    private JsonObject checkResponse(APIResponse response, int status, String message) {
        Check.areEqual(status, response.status(), "HTTP status for " + response.url());
        JsonObject body = Json.body(response);
        Check.areEqual(status < 400, body.get("success").getAsBoolean(), "API success flag");
        Check.areEqual(message, body.get("message").getAsString(), "API response message");
        return body;
    }
}
