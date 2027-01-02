package com.itqa.steps.api.buyplant;

import com.itqa.api.AuthApi;
import com.itqa.api.BuyPlantApi;
import com.itqa.config.Config;
import com.itqa.utils.Member6Context;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class BuyPlantApiSteps {
    private final Member6Context ctx;
    private final AuthApi authApi;
    private final BuyPlantApi buyPlantApi;

    public BuyPlantApiSteps(Member6Context ctx) {
        this.ctx = ctx;
        RequestSpecification spec = new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
        this.authApi = new AuthApi(spec);
        this.buyPlantApi = new BuyPlantApi(spec);
    }

    private String ensureClientToken() {
        if (ctx.clientToken() == null) {
            ctx.setClientToken(authApi.clientToken());
        }
        return ctx.clientToken();
    }

    private String ensureAdminToken() {
        if (ctx.adminToken() == null) {
            ctx.setAdminToken(authApi.adminToken());
        }
        return ctx.adminToken();
    }

    private int countAdminSalesForPlant(String plantName) {
        Response salesResp = buyPlantApi.getAdminSales(ensureAdminToken(), plantName);
        assertEquals(200, salesResp.statusCode(), "Failed to query admin sales: " + salesResp.asString());
        List<Map<String, Object>> items = salesResp.jsonPath().getList("data.content");
        if (items == null) {
            items = salesResp.jsonPath().getList("data.items");
        }
        return items == null ? 0 : items.size();
    }

    @Given("I am authenticated as an active client for API requests")
    public void authenticateClient() {
        ensureClientToken();
    }

    @Given("a plant fixture exists with price {double} and stock {int}")
    public void createPlantFixture(double price, int stock) {
        String name = "M6P" + ctx.uniqueToken();
        long plantId = buyPlantApi.createPlantFixture(ensureAdminToken(), name, price, stock);
        ctx.setPlantId(plantId);
        ctx.setPlantName(name);
        ctx.setUnitPrice(price);
        ctx.setInitialStock(stock);
        ctx.setInitialSalesCount(countAdminSalesForPlant(name));
    }

    @When("I request buy-info via API for plant ID {long}")
    public void requestBuyInfoById(long id) {
        Response resp = buyPlantApi.getBuyInfo(ensureClientToken(), id);
        ctx.setLastResponse(resp);
    }

    @When("I request buy-info via API for the fixture plant")
    public void requestBuyInfoForFixture() {
        Response resp = buyPlantApi.getBuyInfo(ensureClientToken(), ctx.plantId());
        ctx.setLastResponse(resp);
    }

    @When("I send a purchase API request for the fixture plant with quantity {int}")
    public void sendIntegerPurchase(int quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("plantId", ctx.plantId());
        body.put("quantity", quantity);
        ctx.setLastResponse(buyPlantApi.createPurchase(ensureClientToken(), body));
    }

    @When("I send a purchase API request for the fixture plant with fractional quantity {double}")
    public void sendFractionalPurchase(double quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("plantId", ctx.plantId());
        body.put("quantity", quantity);
        ctx.setLastResponse(buyPlantApi.createPurchase(ensureClientToken(), body));
    }

    @Then("the buy-info API response should match the fixture plant details")
    public void verifyBuyInfoMatchesFixture() {
        Response resp = ctx.lastResponse();
        assertEquals(ctx.plantId(), resp.jsonPath().getLong("data.plantId"));
        assertEquals(ctx.plantName(), resp.jsonPath().getString("data.plantName"));
        assertEquals(ctx.unitPrice(), resp.jsonPath().getDouble("data.unitPrice"), 0.001);
        assertEquals(ctx.initialStock(), resp.jsonPath().getInt("data.availableStock"));
        assertEquals(ctx.initialStock() == 0, resp.jsonPath().getBoolean("data.outOfStock"));
    }

    @Then("the purchase API response should record quantity {int}, unitPrice {double} and totalPrice {double}")
    public void verifyPurchaseResponseData(int quantity, double unitPrice, double totalPrice) {
        Response resp = ctx.lastResponse();
        assertNotNull(resp.jsonPath().get("data.id"), "Purchase ID must be present");
        assertEquals(ctx.plantId(), resp.jsonPath().getLong("data.plantId"));
        assertEquals(quantity, resp.jsonPath().getInt("data.quantity"));
        assertEquals(unitPrice, resp.jsonPath().getDouble("data.unitPrice"), 0.001);
        assertEquals(totalPrice, resp.jsonPath().getDouble("data.totalPrice"), 0.001);
    }

    @Then("the fixture plant available stock via API should be {int}")
    public void verifyFixtureStockViaApi(int expectedStock) {
        Response buyInfo = buyPlantApi.getBuyInfo(ensureClientToken(), ctx.plantId());
        assertEquals(200, buyInfo.statusCode(), "Failed to re-fetch buy-info: " + buyInfo.asString());
        assertEquals(expectedStock, buyInfo.jsonPath().getInt("data.availableStock"),
                "Expected plant stock to be " + expectedStock + " after purchase. Body: " + buyInfo.asString());
    }

    @Then("admin sales should include the new purchase for the client")
    public void verifyAdminSalesIncludesPurchase() {
        Response salesResp = buyPlantApi.getAdminSales(ensureAdminToken(), ctx.plantName());
        assertEquals(200, salesResp.statusCode());
        String body = salesResp.asString();
        assertTrue(body.contains(ctx.plantName()), "Admin sales did not contain plant: " + body);
        assertTrue(body.contains(Config.clientUsername()), "Admin sales did not contain client username: " + body);
    }

    @Then("the fixture plant stock and admin sales count should remain unchanged")
    public void verifyNoStateChange() {
        verifyFixtureStockViaApi(ctx.initialStock());
        assertEquals(ctx.initialSalesCount(), countAdminSalesForPlant(ctx.plantName()),
                "Admin sales count should not change after a rejected purchase");
    }
}
