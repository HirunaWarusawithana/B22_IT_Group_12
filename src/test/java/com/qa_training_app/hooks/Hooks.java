package com.qa_training_app.hooks;

import com.microsoft.playwright.APIRequest;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.config.Config;
import com.qa_training_app.utils.AppServer;
import com.qa_training_app.utils.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

/** Manages the application, browser and API connection for each test run. */
public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    /** Starts the shared app for scenarios that use it. Dashboard and User Management has its own app. */
    @Before(value = "not @M4", order = 0)
    public void startApplication() throws Exception {
        AppServer.start();
    }

    @AfterAll
    public static void stopApplication() {
        AppServer.stop();
    }

    @Before("@ui")
    public void openBrowser() {
        context.playwright = Playwright.create();
        Browser browser = context.playwright.chromium()
                .launch(new BrowserType.LaunchOptions().setHeadless(Config.headless()));
        context.page = browser.newPage(new Browser.NewPageOptions().setBaseURL(context.baseUrl));
        context.page.setDefaultTimeout(Config.timeoutSeconds() * 1000);
    }

    @Before("@api")
    public void openApiConnection() {
        context.playwright = Playwright.create();
        context.request = context.playwright.request()
                .newContext(new APIRequest.NewContextOptions().setBaseURL(context.baseUrl));
    }

    @After
    public void cleanUp(Scenario scenario) {
        try {
            if (scenario.isFailed() && context.page != null) {
                scenario.attach(context.page.screenshot(), "image/png", "screenshot");
            }
        } finally {
            if (context.playwright != null) {
                context.playwright.close(); // also closes the browser and API connection
            }
        }
    }
}
