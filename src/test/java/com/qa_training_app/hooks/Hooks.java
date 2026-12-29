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
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;

/** Code that runs before and after the tests. */
public class Hooks {

    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    /** Uses the app if it is already running. Otherwise starts the jar in the app folder. */
    @BeforeAll
    public static void startApplication() throws Exception {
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
        context.page = browser.newPage(new Browser.NewPageOptions().setBaseURL(Config.baseUrl()));
        context.page.setDefaultTimeout(Config.timeoutSeconds() * 1000);
    }

    @Before("@api")
    public void openApiConnection() {
        context.playwright = Playwright.create();
        context.request = context.playwright.request()
                .newContext(new APIRequest.NewContextOptions().setBaseURL(Config.baseUrl()));
    }

    @After
    public void cleanUp(Scenario scenario) {
        try {
            if (scenario.isFailed() && context.page != null) {
                scenario.attach(context.page.screenshot(), "image/png", "screenshot");
            }
        } finally {
            if (context.playwright != null) {
                context.playwright.close(); // also closes the browser
            }
        }
    }
}
