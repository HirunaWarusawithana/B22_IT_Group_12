package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

/** The Admin endpoints for Client accounts. Used to switch the test Client back on. */
public class ClientAccountsApi {

    private static final String PATH = "/api/admin/users";

    private final APIRequestContext request;

    /** @param request requests that already carry the Admin token */
    public ClientAccountsApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse inactiveClients(String search) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("search", search)
                .setQueryParam("status", "INACTIVE")
                .setQueryParam("size", 100));
    }

    public APIResponse activate(long userId) {
        return request.patch(PATH + "/" + userId + "/activate");
    }
}
