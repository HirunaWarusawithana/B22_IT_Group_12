package com.qa_training_app.steps.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.qa_training_app.config.Config;
import com.qa_training_app.pages.AdminDashboardPage;
import com.qa_training_app.pages.AdminLoginPage;
import com.qa_training_app.pages.AdminSalesPage;
import com.qa_training_app.pages.ClientPurchasesPage;
import com.qa_training_app.pages.UserManagementPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.M4Fixture;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class M4UiSteps {

    private static final DateTimeFormatter SRI_LANKA_TIME = DateTimeFormatter
            .ofPattern("dd MMM uuuu, HH:mm", Locale.ENGLISH).withZone(ZoneId.of("Asia/Colombo"));

    private final TestContext context;
    private final M4Fixture fixture;
    private AdminLoginPage loginPage;
    private AdminDashboardPage dashboardPage;
    private UserManagementPage users;
    private AdminSalesPage.Sale originalSale;
    private ClientPurchasesPage purchases;

    public M4UiSteps(TestContext context, M4Fixture fixture) {
        this.context = context;
        this.fixture = fixture;
    }

    // Admin sign-in and Dashboard
    @Given("I am on the Admin login page")
    public void openLoginPage() {
        loginPage = new AdminLoginPage(context.page);
        loginPage.open();
    }

    @When("I sign in with the configured Admin account")
    public void signIn() {
        loginPage.logIn(Config.requiredEnvironmentVariable("QA_ADMIN_USERNAME"),
                Config.requiredEnvironmentVariable("QA_ADMIN_PASSWORD"));
        dashboardPage = new AdminDashboardPage(context.page);
    }

    @Given("I am signed in to the Admin App for M4")
    public void adminIsSignedIn() {
        openLoginPage();
        signIn();
    }

    @Then("the Admin Dashboard opens at {string}")
    public void checkLandingPath(String expectedPath) {
        Check.areEqual(expectedPath, dashboardPage.currentPath(), "Admin landing page");
    }

    @Then("Dashboard is selected in the Admin navigation")
    public void checkNavigationSelection() {
        Check.isTrue(dashboardPage.isDashboardSelected(), "Dashboard is not selected in the Admin navigation");
    }

    @Then("the Dashboard shows the summary cards")
    public void checkSummaryCards(List<String> titles) {
        for (String title : titles) {
            Check.isTrue(dashboardPage.showsSummaryCard(title), "Dashboard summary card is missing: " + title);
        }
    }

    @Then("the Dashboard displays these summary values")
    public void checkMetrics(Map<String, String> metrics) {
        for (Map.Entry<String, String> metric : metrics.entrySet()) {
            Check.areEqual(metric.getValue(), dashboardPage.metric(metric.getKey()), "Dashboard " + metric.getKey());
        }
    }

    @When("I record an Admin sale of {int} {string} and reload the Dashboard")
    public void sellPlant(int quantity, String plant) throws SQLException {
        new AdminSalesPage(context.page).sellPlant(fixture.plantId(plant), quantity);
        dashboardPage.open();
        dashboardPage.reload();
    }

    @When("the M4 fixture stock of {string} changes to {int} and I reload the Dashboard")
    public void changeStock(String plant, int quantity) throws SQLException {
        fixture.setStock(plant, quantity);
        dashboardPage.reload();
    }

    @Then("each Dashboard View link opens its matching list with the same counts")
    public void checkLinksAndCounts() {
        record Link(String label, String list) {}
        List<Link> links = List.of(new Link("View categories", "categories"), new Link("View plants", "plants"),
                new Link("View sales", "sales"), new Link("View users", "users"));
        int main = metric("main-categories");
        int sub = metric("sub-categories");
        int plants = metric("total-plants");
        int low = metric("low-stock");
        int sales = metric("total-sales");
        int users = metric("total-users");
        int active = metric("active-users");
        int inactive = metric("inactive-users");

        List<String> differences = new ArrayList<>();
        for (Link link : links) {
            dashboardPage.open();
            dashboardPage.openList(link.label());
            String expected = "/admin/" + link.list();
            String actual = dashboardPage.currentPath();
            if (!expected.equals(actual)) {
                differences.add(link.label() + " opened " + actual + " instead of " + expected);
            } else {
                switch (link.list()) {
                    case "categories" -> {
                        int listedMain = dashboardPage.mainCategoriesInList();
                        compare(differences, "Main categories", main, listedMain);
                        compare(differences, "Sub-categories", sub, dashboardPage.listCount("categories") - listedMain);
                    }
                    case "plants" -> {
                        compare(differences, "Plants", plants, dashboardPage.listCount("plants"));
                        compare(differences, "Low-stock plants", low, dashboardPage.lowStockPlantsInList());
                    }
                    case "sales" -> compare(differences, "Sales", sales, dashboardPage.listCount("sales"));
                    case "users" -> {
                        compare(differences, "Clients", users, dashboardPage.listCount("users"));
                        compare(differences, "Active Clients", active, dashboardPage.clientsWithStatusInList("Active"));
                        compare(differences, "Inactive Clients", inactive, dashboardPage.clientsWithStatusInList("Inactive"));
                    }
                }
            }
        }
        Check.isTrue(differences.isEmpty(), String.join("\n", differences));
    }

    private int metric(String key) {
        return Integer.parseInt(dashboardPage.metric(key));
    }

    private void compare(List<String> differences, String label, int expected, int actual) {
        if (expected != actual) {
            differences.add(label + " on Dashboard: " + expected + ", in the list: " + actual);
        }
    }

    // User Management and Client purchase history
    @When("I open User Management")
    public void openUsers() {
        users = new UserManagementPage(context.page);
        users.open();
    }

    @When("I open User Management with out-of-range page {int}")
    public void openOutOfRangePage(int pageNumber) {
        users.open("/admin/users?page=" + pageNumber);
    }

    @Then("User Management shows the required Client columns")
    public void checkColumns() {
        Check.areEqual(List.of("Username", "Full Name", "Email", "Registered Date", "Status", "Action"),
                users.headings(), "User Management column names");
    }

    @Then("User Management lists the Clients {string} in order")
    public void checkUsernames(String usernames) {
        Check.areEqual(List.of(usernames.split(", ")), users.usernames(), "Displayed Clients");
    }

    @When("I select User Management page {int}")
    public void selectPage(int number) {
        users.pageNumber(number);
    }

    @Then("User Management shows page {int} and summary {string}")
    public void checkPage(int number, String summary) {
        Check.areEqual(Integer.toString(number), users.currentPage(), "Selected page");
        Check.areEqual(summary, users.summary(), "List summary");
    }

    @Then("User Management shows {string} as the registration date for {string}")
    public void checkRegistrationDate(String date, String username) {
        Check.areEqual(date, users.registeredDate(username), "Registration date for " + username);
    }

    @Then("Client {string} has the {string} badge and only the {string} action")
    public void checkClientRow(String username, String status, String action) {
        checkClientRowNow(username, status, action);
    }

    @Then("the user search placeholder is {string}")
    public void checkPlaceholder(String placeholder) {
        Check.areEqual(placeholder, users.searchPlaceholder(), "User search placeholder");
    }

    @When("I search for {string} in User Management using {string}")
    public void search(String value, String action) {
        users.search(value, action);
    }

    @When("I choose the {string} user status filter")
    public void selectStatus(String status) {
        users.selectStatus(status);
    }

    @Then("the selected user status filter is {string}")
    public void checkStatusFilter(String status) {
        Check.areEqual(status, users.selectedStatus(), "Selected user status filter");
    }

    @Then("the user search value is {string}")
    public void checkSearchValue(String value) {
        Check.areEqual(value, users.searchValue(), "User search value");
    }

    @When("I reload User Management")
    public void reloadUsers() {
        users.reload();
    }

    @When("I reset the User Management filters")
    public void resetFilters() {
        users.reset();
    }

    @When("I click the {string} user sort header")
    public void sort(String column) {
        users.sort(column);
    }

    @Then("the {string} user sort indicates {string} with a {string} arrow")
    public void checkSort(String column, String direction, String arrow) {
        Check.areEqual(direction, users.sortDirection(column), "Sort direction for " + column);
        Check.isTrue(users.showsSortArrow(column, arrow), "Missing " + arrow + " arrow for " + column);
    }

    @Then("User Management displays {string} with no Client rows or summary")
    public void checkEmptyList(String message) {
        Check.areEqual(message, users.emptyMessage(), "Empty user list message");
        Check.areEqual(List.of(), users.usernames(), "Client rows in an empty result");
        Check.areEqual("", users.summary(), "Empty user list summary");
    }

    @When("I ask to deactivate Client {string}")
    public void askToDeactivate(String username) {
        users.askToDeactivate(username);
    }

    @Then("the deactivation prompt is for Client {string}")
    public void checkPrompt(String username) {
        Check.areEqual("Deactivate user", users.promptTitle(), "Deactivation dialog title");
        Check.areEqual("Are you sure you want to deactivate " + username + "?", users.promptMessage(),
                "Deactivation dialog message");
        Check.isTrue(users.showsPromptButtons(), "Deactivation dialog must offer Cancel and Deactivate");
    }

    @When("I cancel the deactivation")
    public void cancelDeactivation() {
        users.cancelDeactivation();
    }

    @Then("Client {string} remains active after cancelling and reloading")
    public void checkCancelledDeactivation(String username) {
        Check.isTrue(!users.hasVisiblePrompt(), "Deactivation dialog remained visible after Cancel");
        List<Object> before = activeState(username);
        users.reload();
        List<Object> after = activeState(username);
        Check.areEqual(List.of(List.of("Active", true, List.of("Deactivate")),
                List.of("Active", true, List.of("Deactivate"))), List.of(before, after),
                "Client state immediately after Cancel and after reload");
    }

    private List<Object> activeState(String username) {
        return List.of(users.statusBadge(username), users.hasBadgeColor(username, "success"),
                users.rowActions(username));
    }

    @When("I confirm the deactivation")
    public void confirmDeactivation() {
        users.confirmDeactivation();
    }

    @When("I activate Client {string} directly")
    public void activateClient(String username) {
        users.activate(username);
        Check.isTrue(!users.hasVisiblePrompt(), "Activation must not show a confirmation dialog");
        users.waitForRowStatus(username, "Active");
    }

    @Then("User Management shows the message {string}")
    public void checkMessage(String text) {
        Check.areEqual(text, users.message(), "User Management message");
    }

    @When("the reactivated Client signs in to My Purchases in a fresh session")
    public void openPurchases() {
        Page clientPage = context.page.context().browser()
                .newPage(new Browser.NewPageOptions().setBaseURL(Config.baseUrl()));
        context.page = clientPage;
        purchases = new ClientPurchasesPage(clientPage);
        purchases.signInAndOpen("user", Config.requiredEnvironmentVariable("QA_CLIENT_PASSWORD"));
    }

    @Then("the Client sees their retained purchases with the original Aloe Vera quantity and prices")
    public void checkPurchases() {
        Check.areEqual(List.of("Aloe Vera", "Mint"), purchases.plants().stream().sorted().toList(),
                "Purchases retained after reactivation");
        ClientPurchasesPage.Purchase aloe = purchases.purchaseOf("Aloe Vera");
        Check.areEqual("1", aloe.quantity(), "Aloe Vera purchase quantity");
        Check.areEqual("12.50", aloe.unitPrice(), "Aloe Vera unit price");
        Check.areEqual("12.50", aloe.total(), "Aloe Vera purchase total");
    }

    @Then("the Aloe Vera purchase link opens the plant details")
    public void checkPurchaseLink() {
        Check.areEqual("Aloe Vera", purchases.openPlantDetails("Aloe Vera"), "Aloe Vera plant details page");
        purchases.returnToPurchases();
    }

    @Then("My Purchases shows these dates in Sri Lanka time")
    public void checkPurchaseDates(Map<String, String> expectedDates) {
        Map<String, String> actualDates = new LinkedHashMap<>();
        for (String plant : expectedDates.keySet()) {
            actualDates.put(plant, purchases.purchaseOf(plant).date());
        }
        Check.areEqual(expectedDates, actualDates, "My Purchases dates in Sri Lanka time");
    }

    @When("I search Admin Sales for {string} and record the {string} sale")
    public void recordSale(String customer, String plant) {
        AdminSalesPage sales = new AdminSalesPage(context.page);
        sales.searchForCustomer(customer);
        originalSale = sales.saleFor(plant);
        Check.areEqual(List.of(customer, plant, "1", "3.20", sriLankaTime(M4Fixture.MINT_SOLD_AT)),
                List.of(originalSale.customer(), originalSale.plant(), originalSale.quantity(), originalSale.total(),
                        originalSale.date()),
                "Original Client sale");
    }

    @Then("searching Admin Sales for {string} still shows the original {string} sale")
    public void checkRetainedSale(String customer, String plant) {
        AdminSalesPage sales = new AdminSalesPage(context.page);
        sales.searchForCustomer(customer);
        Check.areEqual(originalSale, sales.saleFor(plant), "Sale retained after Client deactivation");
    }

    private void checkClientRowNow(String username, String status, String action) {
        String color = "Active".equals(status) ? "success" : "secondary";
        Check.areEqual(status, users.statusBadge(username), "Client status for " + username);
        Check.isTrue(users.hasBadgeColor(username, color), "Incorrect status badge color for " + username);
        Check.areEqual(List.of(action), users.rowActions(username), "Available actions for " + username);
    }

    private String sriLankaTime(LocalDateTime utc) {
        return SRI_LANKA_TIME.format(utc.toInstant(ZoneOffset.UTC));
    }
}
