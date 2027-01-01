package com.qa_training_app.steps.ui;

import com.qa_training_app.config.Config;
import com.qa_training_app.pages.BuyPlantPage;
import com.qa_training_app.pages.ClientHeader;
import com.qa_training_app.pages.LoginPage;
import com.qa_training_app.pages.MyPurchasesPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import com.qa_training_app.utils.TestPlants;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Opening Client App pages, logging in, and the header. Used by all M6 UI tests. */
public class ClientNavigationSteps {

    private static final String LOGIN_PATH = "/client/login";

    private final TestContext context;
    private final TestPlants plants;

    public ClientNavigationSteps(TestContext context, TestPlants plants) {
        this.context = context;
        this.plants = plants;
    }

    @Given("I am logged in to the Client App")
    public void openLoginPageAndLogIn() {
        new LoginPage(context.page).open();
        logIn();
    }

    @When("I log in on the login page")
    public void logIn() {
        new LoginPage(context.page).logIn(Config.clientUsername(), Config.clientPassword());
    }

    @When("I open the Buy Plant page of {string}")
    public void openBuyPlant(String plant) {
        new BuyPlantPage(context.page).open(plants.idOf(plant));
    }

    @When("I open My Purchases")
    public void openMyPurchases() {
        new MyPurchasesPage(context.page).open();
    }

    @When("I open the plant catalog page")
    public void openPlants() {
        new ClientHeader(context.page).openPlants();
    }

    @Then("I am sent to the login page, which will return me to the Buy Plant page of {string}")
    public void checkLoginBeforeBuyPlant(String plant) {
        checkLoginPage(BuyPlantPage.pathOf(plants.idOf(plant)));
        Check.isTrue(!new BuyPlantPage(context.page).showsPlantData(), "A Guest can see the Buy Plant data");
    }

    @Then("I am sent to the login page, which will return me to My Purchases")
    public void checkLoginBeforeMyPurchases() {
        checkLoginPage(MyPurchasesPage.PATH);
        Check.isTrue(!new MyPurchasesPage(context.page).showsPurchaseTable(), "A Guest can see purchase data");
    }

    private void checkLoginPage(String returnPage) {
        LoginPage loginPage = new LoginPage(context.page);
        Check.areEqual(LOGIN_PATH, loginPage.getCurrentPath(), "Page address");
        Check.areEqual(returnPage, loginPage.getReturnPage(), "Page to return to after the login");
    }

    @Then("the Buy Plant page of {string} is open")
    public void checkBuyPlantOpen(String plant) {
        BuyPlantPage buyPlantPage = new BuyPlantPage(context.page);
        Check.areEqual(BuyPlantPage.pathOf(plants.idOf(plant)), buyPlantPage.getCurrentPath(), "Page address");
        Check.areEqual(plant, buyPlantPage.getPlantName(), "Plant name");
    }

    @Then("My Purchases is open")
    public void checkMyPurchasesOpen() {
        Check.areEqual(MyPurchasesPage.PATH, new MyPurchasesPage(context.page).getCurrentPath(), "Page address");
    }

    @Then("the header shows my username, My Purchases and Logout, but not Login and Register")
    public void checkHeader() {
        ClientHeader header = new ClientHeader(context.page);
        Check.areEqual(Config.clientUsername(), header.getUsername(), "Username in the header");
        Check.isTrue(header.showsMyPurchasesAndLogout(), "My Purchases or Logout is missing in the header");
        Check.isTrue(!header.showsLoginOrRegister(), "Login or Register is shown to a logged-in Client");
    }

    @Then("My Purchases is highlighted in the header")
    public void checkHighlight() {
        Check.isTrue(new ClientHeader(context.page).highlightsMyPurchases(),
                "My Purchases is not highlighted in the header");
    }
}