package com.qa_training_app.api;

import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.options.RequestOptions;

import java.math.BigDecimal;
import java.util.Map;

/** The Admin sales endpoints ({@code /api/admin/sales}): one method per request. */
public class SaleApi {

    private static final String PATH = "/api/admin/sales";

    /** The largest page the API allows (SRS 4.8). */
    private static final int LARGEST_PAGE = 100;

    private final APIRequestContext request;

    /** @param request requests that already carry the Admin token, for example from ApiSessions.asAdmin */
    public SaleApi(APIRequestContext request) {
        this.request = request;
    }

    public APIResponse create(long plantId, int quantity) {
        return request.post(PATH, RequestOptions.create()
                .setData(Map.of("plantId", plantId, "quantity", quantity)));
    }

    /** The quantity can have decimals, so that a test can send an invalid value such as 1.5. */
    public APIResponse create(long plantId, BigDecimal quantity) {
        return request.post(PATH, RequestOptions.create()
                .setData(Map.of("plantId", plantId, "quantity", quantity)));
    }

    /** Sales whose plant or customer contains the text. */
    public APIResponse search(String text) {
        return request.get(PATH, RequestOptions.create().setQueryParam("search", text));
    }

    /** @param soldFrom first day, yyyy-MM-dd; @param soldTo last day, yyyy-MM-dd (Sri Lanka days) */
    public APIResponse between(String soldFrom, String soldTo) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("soldFrom", soldFrom)
                .setQueryParam("soldTo", soldTo));
    }

    /** The newest sales first. {@code newest(1)} is also the way to read {@code totalElements}. */
    public APIResponse newest(int howMany) {
        return request.get(PATH, RequestOptions.create().setQueryParam("size", howMany));
    }

    /** One page of the sales list, with the largest page size. */
    public APIResponse list(int page) {
        return request.get(PATH, RequestOptions.create()
                .setQueryParam("page", page)
                .setQueryParam("size", LARGEST_PAGE));
    }

    public APIResponse delete(long saleId) {
        return request.delete(PATH + "/" + saleId);
    }
}