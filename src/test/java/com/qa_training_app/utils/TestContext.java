package com.qa_training_app.utils;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.config.Config;

/** Shares the open browser between hooks and steps. Each scenario gets a new one. */
public class TestContext {
    public String baseUrl = Config.baseUrl();
    public Playwright playwright;
    public Page page;                 // for @ui scenarios
    public APIRequestContext request; // for @api scenarios
}
