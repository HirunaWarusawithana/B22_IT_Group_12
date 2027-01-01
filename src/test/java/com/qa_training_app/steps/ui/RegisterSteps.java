package com.qa_training_app.steps.ui;

import com.qa_training_app.pages.LoginPage;
import com.qa_training_app.pages.RegisterPage;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/** Step definitions for client registration (SRS 7.2). */
public class RegisterSteps {

    private static final String VALID_NAME = "John Perera";
    private static final String VALID_PASSWORD = "Secret@123";
    private static final String SUCCESS_MESSAGE = "Registration successful. Please log in.";

    // Unique per scenario, because Cucumber creates a new instance for each one
    private final String username = "john_" + System.currentTimeMillis();
    private final String email = username + "@example.com";

    private final TestContext context;
    private RegisterPage registerPage;
    private LoginPage loginPage;

    public RegisterSteps(TestContext context) {
        this.context = context;
    }

    @Given("I am on the register page")
    public void openRegisterPage() {
        registerPage = new RegisterPage(context.page);
        loginPage = new LoginPage(context.page);
        registerPage.open();
    }

    @When("I register with valid details")
    public void registerWithValidDetails() {
        fillValidDetails();
        registerPage.submit();
    }

    @When("I register with valid details, but with {string} as {string}")
    public void registerWithOneChange(String fieldName, String value) {
        fillValidDetails();
        registerPage.fillField(fieldName, value);
        registerPage.submit();
    }

    @Then("all registration fields are shown and both passwords are masked")
    public void checkFields() {
        Check.isTrue(registerPage.showsAllFields(), "A registration field is missing");
        Check.isTrue(registerPage.masksBothPasswords(), "A password field does not hide its text");
    }

    @Then("I am sent to {string}")
    public void checkPath(String expected) {
        Check.areEqual(expected, loginPage.getCurrentPath(), "Page address");
    }

    @Then("I see the message {string}")
    public void checkMessage(String expected) {
        Check.isTrue(loginPage.showsMessage(expected), "Message not shown: " + expected);
    }

    @Then("the header still shows {string} and {string}")
    public void checkHeader(String first, String second) {
        Check.isTrue(loginPage.headerShows(first), "Not in the header: " + first);
        Check.isTrue(loginPage.headerShows(second), "Not in the header: " + second);
    }

    @Then("the error {string} is shown in red below {string}")
    public void checkError(String text, String fieldName) {
        Check.isTrue(registerPage.showsError(text), "Error not shown: " + text);
        Check.isTrue(registerPage.errorIsBelow(text, fieldName), "The error is not below " + fieldName);
        Check.isTrue(registerPage.errorIsRed(text), "The error is not red");
    }

    /** Registers again with the same username and email, which succeeds only if the rejected attempt saved nothing. */
    @Then("no account was created")
    public void checkNoAccount() {
        registerPage.open();
        registerWithValidDetails();
        Check.isTrue(loginPage.showsMessage(SUCCESS_MESSAGE),
                "Could not register afterwards, so an account may have been created: " + username);
    }

    private void fillValidDetails() {
        registerPage.fillForm(VALID_NAME, email, username, VALID_PASSWORD, VALID_PASSWORD);
    }
}
