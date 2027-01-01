package com.itqa.steps.api.purchases;

import com.itqa.utils.SalesTestData;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class PurchasesApiSteps {
    private static final Map<String, Object> FIRST_PAGE = Map.of("page", 1, "size", 100);
    private final SalesTestData data;
    private Response clientHistory;
    private Response secondClientHistory;

    public PurchasesApiSteps(SalesTestData data) { this.data = data; }

    private List<Map<String, Object>> verifiedRows(Response response) {
        assertEquals(200, response.statusCode(), response.asString());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals("Purchases retrieved successfully", response.jsonPath().getString("message"));
        return response.jsonPath().getList("data.content");
    }

    private Optional<Map<String, Object>> find(List<Map<String, Object>> rows, String label) {
        long id = SalesTestData.id(data.recorded(label));
        return rows.stream().filter(row -> SalesTestData.id(row) == id).findFirst();
    }

    @When("the client and {string} each request their purchase history")
    public void requestBothHistories(String prefix) {
        clientHistory = data.purchases().list(FIRST_PAGE);
        secondClientHistory = data.purchasesOf(data.client(prefix)).list(FIRST_PAGE);
    }

    @Then("the client sees the purchase of {string} but not of {string} or {string}")
    public void verifyClientHistory(String own, String other, String adminSale) {
        List<Map<String, Object>> rows = verifiedRows(clientHistory);
        assertTrue(find(rows, own).isPresent());
        assertTrue(rows.stream().noneMatch(row -> data.plant(other).name().equals(row.get("plantName"))),
                "The history contains another client's purchase of " + data.plant(other).name());
        assertTrue(rows.stream().noneMatch(row -> data.plant(adminSale).name().equals(row.get("plantName"))),
                "The history contains the admin sale of " + data.plant(adminSale).name());
    }

    @Then("the second client sees only the purchase of {string}")
    public void verifySecondClientHistory(String own) {
        List<Map<String, Object>> rows = verifiedRows(secondClientHistory);
        assertEquals(1, rows.size(), "Only the second client's single purchase may be listed");
        assertTrue(find(rows, own).isPresent());
    }

    @When("the admin changes the price of {string} to {string}")
    public void changePrice(String label, String price) { data.changePrice(label, price); }

    @Then("the client history lists the purchase of {string} with unit price {string} and total {string}")
    public void verifyHistoricalPrice(String label, String unitPrice, String total) {
        Map<String, Object> purchase = find(verifiedRows(data.purchases().list(FIRST_PAGE)), label).orElseThrow();
        assertEquals(0, new BigDecimal(unitPrice).compareTo(SalesTestData.amount(purchase.get("unitPrice"))));
        assertEquals(0, new BigDecimal(total).compareTo(SalesTestData.amount(purchase.get("totalPrice"))));
    }

    @Then("the current catalog price of {string} is {string}")
    public void verifyCurrentPrice(String label, String price) {
        Response response = data.publicSupport().catalogPlant(data.plant(label).id());
        assertEquals(200, response.statusCode(), response.asString());
        assertEquals(0, new BigDecimal(price).compareTo(new BigDecimal(response.jsonPath().getString("data.price"))));
    }

    @When("the admin deletes the client sale of {string}")
    public void deleteClientSale(String label) {
        List<Map<String, Object>> sales = data.salesOf(label);
        assertEquals(1, sales.size());
        assertEquals("CLIENT", sales.get(0).get("customerType"));
        data.lastResponse(data.sales().delete(SalesTestData.id(sales.get(0))));
    }

    @Then("the client history no longer lists {string}")
    public void verifyPurchaseRemoved(String label) {
        String name = data.plant(label).name();
        assertTrue(verifiedRows(data.purchases().list(FIRST_PAGE)).stream()
                .noneMatch(row -> name.equals(row.get("plantName"))));
    }
}
