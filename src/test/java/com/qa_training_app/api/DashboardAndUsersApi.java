package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.util.Map;

/** Requests used by the M4 Dashboard and User Management tests. */
public class DashboardAndUsersApi {

    private static final String USERS = "/api/admin/users";
    private final APIRequestContext request;

    public DashboardAndUsersApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse dashboardSummary(String adminToken) {
        return request.get("/api/admin/dashboard/summary", authorized(adminToken));
    }

    public APIResponse listUsers(String adminToken, Map<String, String> query) {
        RequestOptions options = authorized(adminToken);
        query.forEach(options::setQueryParam);
        return request.get(USERS, options);
    }

    public APIResponse changeUserStatus(String adminToken, long userId, String action) {
        return request.patch(USERS + "/" + userId + "/" + action, authorized(adminToken));
    }

    public APIResponse loginClient(String username, String password) {
        return request.post("/api/client/public/auth/login",
                RequestOptions.create().setData(Map.of("username", username, "password", password)));
    }

    public APIResponse registerClient(String fullName, String email, String username, String password) {
        return request.post("/api/client/public/auth/register", RequestOptions.create().setData(Map.of(
                "fullName", fullName, "email", email, "username", username,
                "password", password, "confirmPassword", password)));
    }

    public APIResponse clientAccount(String clientToken) {
        return request.get("/api/client/me", authorized(clientToken));
    }

    public APIResponse purchase(String clientToken, long plantId, int quantity) {
        return request.post("/api/client/purchases",
                authorized(clientToken).setData(Map.of("plantId", plantId, "quantity", quantity)));
    }

    private RequestOptions authorized(String token) {
        return RequestOptions.create().setHeader("Authorization", "Bearer " + token);
    }
}
