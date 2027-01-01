package com.qa_training_app.api;

import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;
import com.qa_training_app.utils.Json;

/** Client for the public plant endpoints. */
public class PublicPlantApi {

    private static final String PATH = "/api/client/public/plants";

    private final APIRequestContext request;

    public PublicPlantApi(APIRequestContext request) {
        this.request = request;
    }

    /** Accepts strings so that invalid values, such as decimals, can be sent. */
    public APIResponse getPlants(String page, String size) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", size));
    }

    public APIResponse searchPlants(String text) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("search", text)
                .setQueryParam("size", "100"));
    }

    /** Requests the maximum page size (100, SRS 4.8) to get the list in one response. */
    public APIResponse getSortedPlants(String sortBy, String sortDir) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("sortBy", sortBy)
                .setQueryParam("sortDir", sortDir)
                .setQueryParam("size", "100"));
    }

    public APIResponse getPlant(String id) {
        return request.get(PATH + "/" + id);
    }

    /**
     * Looks up the id by name, because ids differ between databases.
     *
     * @return the plant id, or {@code null} if no plant has this name
     */
    public String findPlantId(String name) {
        JsonObject plant = Json.findByName(Json.bodyOf(searchPlants(name)), name);
        return plant == null ? null : Json.text(plant, "id");
    }
}
