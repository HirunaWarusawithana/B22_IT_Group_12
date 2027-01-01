package com.qa_training_app.steps.api;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.microsoft.playwright.APIRequestContext;
import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.Playwright;
import com.qa_training_app.api.PurchaseApi;
import com.qa_training_app.utils.Check;
import com.qa_training_app.utils.Json;
import com.qa_training_app.utils.TestClients;
import com.qa_training_app.utils.TestPlants;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** Steps for the tests with more than one Client: purchase_list.feature and last_item.feature. */
public class SeveralClientsSteps {

    private final TestClients clients;
    private final TestPlants plants;
    private final Map<String, List<Long>> purchaseIds = new HashMap<>();
    private final List<Answer> answers = new ArrayList<>();
    private APIResponse list;
    private int salesBefore;

    public SeveralClientsSteps(TestClients clients, TestPlants plants) {
        this.clients = clients;
        this.plants = plants;
    }

    @Given("a new Client {string}")
    public void createClient(String client) {
        clients.create(client);
    }

    @Given("a new Client {string} who bought:")
    public void createClientWithPurchases(String client, List<Map<String, String>> purchases) {
        clients.create(client);
        List<Long> ids = new ArrayList<>();
        for (Map<String, String> purchase : purchases) {
            APIResponse bought = new PurchaseApi(clients.requestOf(client))
                    .buy(plants.idOf(purchase.get("plant")), Integer.parseInt(purchase.get("quantity")));
            Check.areEqual(201, bought.status(), "Purchase status of " + client);
            ids.add(0, Json.body(bought).getAsJsonObject("data").get("id").getAsLong()); // newest first
        }
        purchaseIds.put(client, ids);
    }

    @When("{string} requests their purchase list")
    public void requestList(String client) {
        list = new PurchaseApi(clients.requestOf(client)).list();
    }

    @Then("the list shows only the {int} purchases of {string}")
    public void checkOwnPurchases(int count, String client) {
        Check.areEqual(200, list.status(), "Status code");
        JsonObject data = Json.body(list).getAsJsonObject("data");
        List<Long> shown = new ArrayList<>();
        for (JsonElement purchase : data.getAsJsonArray("content")) {
            shown.add(purchase.getAsJsonObject().get("id").getAsLong());
        }
        Check.areEqual(purchaseIds.get(client), shown, "Purchase IDs shown to " + client);
        Check.areEqual(count, data.get("totalElements").getAsInt(), "Total purchases of " + client);
    }

    @When("{string} and {string} buy 1 of {string} at the same time")
    public void buyAtTheSameTime(String first, String second, String plant) throws Exception {
        salesBefore = plants.countSales();
        long plantId = plants.idOf(plant);
        CyclicBarrier startTogether = new CyclicBarrier(2);
        ExecutorService threads = Executors.newFixedThreadPool(2);
        try {
            Future<Answer> firstAnswer = threads.submit(() -> buyOne(first, plantId, startTogether));
            Future<Answer> secondAnswer = threads.submit(() -> buyOne(second, plantId, startTogether));
            answers.add(firstAnswer.get(60, TimeUnit.SECONDS));
            answers.add(secondAnswer.get(60, TimeUnit.SECONDS));
        } finally {
            threads.shutdownNow();
        }
    }

    private Answer buyOne(String client, long plantId, CyclicBarrier startTogether) throws Exception {
        try (Playwright playwright = Playwright.create()) {
            APIRequestContext request = clients.requestOf(client, playwright);
            startTogether.await(30, TimeUnit.SECONDS); // waits until the other Client is ready too
            APIResponse response = new PurchaseApi(request).buy(plantId, 1);
            return new Answer(response.status(), Json.body(response).get("message").getAsString());
        }
    }

    @Then("one purchase succeeds and the other is rejected with status {int} and the message {string}")
    public void checkOneSucceeds(int status, String message) {
        List<Integer> statuses = answers.stream().map(Answer::status).sorted().toList();
        Check.areEqual(List.of(201, status), statuses, "Status codes of the two purchases");
        String rejection = answers.stream().filter(answer -> answer.status() == status)
                .findFirst().orElseThrow().message();
        Check.areEqual(message, rejection, "Message of the rejected purchase");
    }

    @Then("exactly {int} new sale is recorded")
    public void checkNewSales(int count) {
        Check.areEqual(count, plants.countSales() - salesBefore, "Number of new sales");
    }

    private record Answer(int status, String message) {
    }
}