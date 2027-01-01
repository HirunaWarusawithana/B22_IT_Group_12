package com.qa_training_app.utils;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.APIResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Reads an API response body as JSON. */
public final class Json {

    private Json() {
    }

    public static JsonObject bodyOf(APIResponse response) {
        return JsonParser.parseString(response.text()).getAsJsonObject();
    }

    public static JsonObject body(APIResponse response) {
        return bodyOf(response);
    }

    /** @return the field as text, or {@code null} if it is missing or JSON null */
    public static String text(JsonObject object, String field) {
        JsonElement value = object.get(field);
        return value == null || value.isJsonNull() ? null : value.getAsString();
    }

    public static boolean hasData(JsonObject body) {
        return body.has("data") && !body.get("data").isJsonNull();
    }

    /** Searches all levels for a non-blank field whose name contains "token". */
    public static boolean hasToken(JsonElement element) {
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                if (hasToken(item)) {
                    return true;
                }
            }
        }
        if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> field : element.getAsJsonObject().entrySet()) {
                boolean isToken = field.getKey().toLowerCase().contains("token")
                        && field.getValue().isJsonPrimitive()
                        && !field.getValue().getAsString().isBlank();
                if (isToken || hasToken(field.getValue())) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Collects all plants in response order, whatever the structure of the list wrapper. */
    public static List<JsonObject> findPlants(JsonElement element) {
        List<JsonObject> plants = new ArrayList<>();
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                plants.addAll(findPlants(item));
            }
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("name") && object.has("price")) {
                plants.add(object);
            } else {
                for (Map.Entry<String, JsonElement> field : object.entrySet()) {
                    plants.addAll(findPlants(field.getValue()));
                }
            }
        }
        return plants;
    }

    /**
     * Searches all levels for an object with the given name.
     *
     * @return the first match, or {@code null} if there is none
     */
    public static JsonObject findByName(JsonElement element, String name) {
        if (element.isJsonArray()) {
            for (JsonElement item : element.getAsJsonArray()) {
                JsonObject found = findByName(item, name);
                if (found != null) {
                    return found;
                }
            }
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("id") && object.has("name") && name.equals(text(object, "name"))) {
                return object;
            }
            for (Map.Entry<String, JsonElement> field : object.entrySet()) {
                JsonObject found = findByName(field.getValue(), name);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
