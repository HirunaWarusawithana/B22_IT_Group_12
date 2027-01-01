package com.qa_training_app.steps.api;

import com.qa_training_app.config.Config;
import com.qa_training_app.utils.ApiSessions;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.en.Given;

/** Logs in as a Client before the Client API tests. */
public class ClientLoginSteps {

    private final TestContext context;

    public ClientLoginSteps(TestContext context) {
        this.context = context;
    }

    @Given("the client is logged in through the API")
    public void logInAsClient() {
        // From now on, every request in this scenario sends the Client token
        context.request = ApiSessions.asClient(context.playwright,
                Config.clientUsername(), Config.clientPassword());
    }
}