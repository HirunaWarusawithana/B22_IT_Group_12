package com.qa_training_app.steps.ui;

import com.qa_training_app.config.Config;
import com.qa_training_app.pages.ClientHeader;
import com.qa_training_app.pages.LoginPage;
import com.qa_training_app.pages.MyPurchasesPage;
import com.qa_training_app.pages.MyPurchasesPage.Purchase;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestClients;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** The Java code behind my_purchases.feature. */
public class MyPurchasesSteps {

    // For example "26 Nov 2026, 09:42" (SRS 2.5)
    private static final DateTimeFormatter PAGE_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.UK);
    private static final ZoneId SRI_LANKA = ZoneId.of("Asia/Colombo");

    private final TestContext context;
    private final TestClients clients;

    public MyPurchasesSteps(TestContext context, TestClients clients) {
        this.context = context;
        this.clients = clients;
    }

    private MyPurchasesPage page() {
        return new MyPurchasesPage(context.page);
    }

    @Given("{string} logs in to the Client App")
    public void logInAs(String client) {
        LoginPage loginPage = new LoginPage(context.page);
        loginPage.open();
        loginPage.logIn(clients.usernameOf(client), Config.clientPassword());
    }

    @When("I log out from the header")
    public void logOut() {
        new ClientHeader(context.page).logOut();
    }

    @When("I click My Purchases in the header")
    public void clickMyPurchases() {
        new ClientHeader(context.page).clickMyPurchases();
    }

    @Then("My Purchases says {string}")
    public void checkMessage(String message) {
        Check.areEqual(message, page().getMessage(), "Message on My Purchases");
    }

    @Then("the first row shows {int} of {string} at {string} for a total of {string}")
    public void checkFirstRow(int quantity, String plant, String unitPrice, String total) {
        Purchase first = firstRow();
        Check.areEqual(plant, first.plant(), "Plant");
        Check.areEqual(String.valueOf(quantity), first.quantity(), "Quantity");
        Check.areEqual(unitPrice, first.unitPrice(), "Unit price");
        Check.areEqual(total, first.total(), "Total price");
    }

    @Then("the first row shows the current date and time in Sri Lanka")
    public void checkDate() {
        // The purchase was made a moment ago, so the minute can have changed since then
        ZonedDateTime now = ZonedDateTime.now(SRI_LANKA);
        List<String> accepted = List.of(PAGE_DATE.format(now),
                PAGE_DATE.format(now.minusMinutes(1)), PAGE_DATE.format(now.minusMinutes(2)));
        String shown = firstRow().date();
        Check.isTrue(accepted.contains(shown),
                "Purchase date: expected <" + accepted.get(0) + "> but was <" + shown + ">");
    }

    private Purchase firstRow() {
        List<Purchase> purchases = page().getPurchases();
        Check.isTrue(!purchases.isEmpty(), "My Purchases shows no purchases");
        return purchases.get(0);
    }

    @Then("My Purchases lists only these purchases, newest first:")
    public void checkAllRows(List<Map<String, String>> expected) {
        List<String> wanted = new ArrayList<>();
        for (Map<String, String> purchase : expected) {
            wanted.add(purchase.get("plant") + " x " + purchase.get("quantity"));
        }
        List<String> shown = new ArrayList<>();
        for (Purchase purchase : page().getPurchases()) {
            shown.add(purchase.plant() + " x " + purchase.quantity());
        }
        Check.areEqual(wanted, shown, "Purchases on the page");
    }

    @Then("My Purchases is empty, with the message {string} and the button {string}")
    public void checkEmpty(String message, String button) {
        Check.areEqual(0, page().getPurchases().size(), "Number of purchases on the page");
        Check.areEqual(message, page().getEmptyMessage(), "Message for an empty list");
        Check.areEqual(button, page().getBrowseButton(), "Button for an empty list");
    }
}