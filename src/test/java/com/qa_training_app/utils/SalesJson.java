package com.qa_training_app.utils;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIResponse;

/** Reads the parts of an API response. Every response has the same shape (SRS v2.2, section 4.5). */
public final class SalesJson {

    private SalesJson() {
    }

    public static String message(APIResponse response) {
        return Json.body(response).get("message").getAsString();
    }

    /** The "data" part when it is one record, for example one sale. */
    public static JsonObject data(APIResponse response) {
        return Json.body(response).getAsJsonObject("data");
    }

    /** The records of one page of a list, for example the sales list. */
    public static JsonArray content(APIResponse response) {
        return data(response).getAsJsonArray("content");
    }
}
