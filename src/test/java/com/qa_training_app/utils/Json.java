package com.qa_training_app.utils;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;

/** Reads an API response body as JSON. */
public final class Json {

    private Json() {
    }

    public static JsonObject body(APIResponse response) {
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }
}