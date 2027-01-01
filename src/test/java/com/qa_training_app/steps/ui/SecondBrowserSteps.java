package com.qa_training_app.steps.ui;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.qa_training_app.config.Config;
import com.qa_training_app.pages.AdminLoginPage;
import com.qa_training_app.pages.BuyPlantPage;
import com.qa_training_app.pages.EditPlantPage;
import com.qa_training_app.pages.LoginPage;
import com.qa_training_app.pages.MyPurchasesPage;
import com.qa_training_app.pages.UserManagementPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestClients;
import com.qa_training_app.utils.TestContext;
import com.qa_training_app.utils.TestPlants;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;

/** Things that somebody else does in another browser while the Client has a page open. */
public class SecondBrowserSteps {

    private final TestContext context;
    private final TestPlants plants;
    private final TestClients clients;

    public SecondBrowserSteps(TestContext context, TestPlants plants, TestClients clients) {
        this.context = context;
        this.plants = plants;
        this.clients = clients;
    }

    /** A separate session with its own login, like an Incognito window. The hooks close it. */
    private Page openSecondBrowser() {
        Page page = context.page.context().browser()
                .newContext(new Browser.NewContextOptions().setBaseURL(Config.baseUrl())).newPage();
        page.setDefaultTimeout(Config.timeoutSeconds() * 1000);
        return page;
    }

    private Page openSecondBrowserAsAdmin() {
        Page page = openSecondBrowser();
        AdminLoginPage loginPage = new AdminLoginPage(page);
        loginPage.open();
        loginPage.logIn(Config.adminUsername(), Config.adminPassword());
        return page;
    }

    @When("{string} buys {int} of {string} in a second browser")
    public void buyInSecondBrowser(String client, int quantity, String plant) {
        Page page = openSecondBrowser();
        LoginPage loginPage = new LoginPage(page);
        loginPage.open();
        loginPage.logIn(clients.usernameOf(client), Config.clientPassword());

        BuyPlantPage buyPlantPage = new BuyPlantPage(page);
        buyPlantPage.open(plants.idOf(plant));
        buyPlantPage.enterQuantity(String.valueOf(quantity));
        buyPlantPage.confirmPurchase();
        Check.areEqual("Purchase completed successfully.", new MyPurchasesPage(page).getMessage(),
                "Message in the second browser");
    }

    @When("the Admin changes the price of {string} to {string} in a second browser")
    public void changePriceInSecondBrowser(String plant, String price) {
        EditPlantPage editPlantPage = new EditPlantPage(openSecondBrowserAsAdmin());
        editPlantPage.open(plants.idOf(plant));
        editPlantPage.changePrice(price);
        Check.isTrue(new BigDecimal(price).compareTo(plants.priceOf(plant)) == 0,
                "New price: expected <" + price + "> but was <" + plants.priceOf(plant) + ">");
    }

    @When("the Admin deactivates {string} in a second browser")
    public void deactivateInSecondBrowser(String client) {
        UserManagementPage usersPage = new UserManagementPage(openSecondBrowserAsAdmin());
        usersPage.open();
        usersPage.askToDeactivate(clients.usernameOf(client));
        usersPage.confirmDeactivation();
        Check.areEqual("User deactivated successfully.", usersPage.message(), "Message for the Admin");
    }

    @Then("I am logged out and the login page says {string}")
    public void checkLoggedOut(String message) {
        LoginPage loginPage = new LoginPage(context.page);
        Check.areEqual("/client/login", loginPage.getCurrentPath(), "Page address");
        Check.isTrue(loginPage.showsMessage(message), "Message not shown: " + message);
    }
}