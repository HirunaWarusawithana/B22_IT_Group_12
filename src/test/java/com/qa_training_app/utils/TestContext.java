package com.qa_training_app.utils;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.config.Config;

/**
 * Scenario-scoped state, injected into hooks and step definitions by PicoContainer.
 *
 * <p>{@code page} is set only for {@code @ui} scenarios, and {@code request} only for {@code @api} scenarios.
 */
public class TestContext {
    public String baseUrl = Config.baseUrl();
    public Playwright playwright;
    public Page page;
    public APIRequestContext request;
    public APIResponse response;
}
