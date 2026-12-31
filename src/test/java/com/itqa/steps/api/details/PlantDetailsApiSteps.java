package com.itqa.steps.api.details;

import com.itqa.api.PlantDetailsApi;
import com.itqa.utils.PlantTestData;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PlantDetailsApiSteps {

    private final PlantDetailsApi plantDetailsApi = new PlantDetailsApi();
    private final Map<String, Long> resolvedPlantIds = new HashMap<>();

    private String clientToken;
    private Response response;

    @Given("the plant {string} exists with quantity {int}")
    public void ensurePlantWithQuantity(String plantName, int quantity) {
        long plantId = PlantTestData.ensurePlantExistsWithQuantity(plantName, quantity);
        resolvedPlantIds.put(plantName, plantId);
    }

    @Given("I am authenticated as a client user")
    public void authenticateAsClient() {
        clientToken = PlantTestData.loginAsClient();
    }

    @When("I request the public details of {string}")
    public void requestPublicDetailsByName(String plantName) {
        long plantId = resolvedPlantIds.computeIfAbsent(
                plantName,
                PlantTestData::findPublicPlantIdByName
        );
        response = plantDetailsApi.getPlantById(plantId);
    }

    @When("I request the details of {string} as an authenticated client")
    public void requestDetailsAsAuthenticatedClient(String plantName) {
        assertNotNull(clientToken, "Client must be authenticated before requesting as client");
        long plantId = resolvedPlantIds.computeIfAbsent(
                plantName,
                PlantTestData::findPublicPlantIdByName
        );
        response = plantDetailsApi.getPlantByIdAsClient(plantId, clientToken);
    }

    @When("I request the public details of plant ID {long}")
    public void requestPublicDetailsById(long plantId) {
        response = plantDetailsApi.getPlantById(plantId);
    }

    @Then("the plant details response status should be {int}")
    public void verifyStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
    }

    @Then("the plant name should be {string}")
    public void verifyPlantName(String expectedName) {
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals("Plant retrieved successfully", response.jsonPath().getString("message"));
        assertEquals(expectedName, response.jsonPath().getString("data.name"));
    }

    @Then("the category path should be {string}")
    public void verifyCategoryPath(String expectedCategoryPath) {
        assertEquals(expectedCategoryPath, response.jsonPath().getString("data.categoryPath"));
    }

    @Then("the plant price should be {bigdecimal}")
    public void verifyPlantPrice(BigDecimal expectedPrice) {
        BigDecimal actualPrice = response.jsonPath().getObject("data.price", BigDecimal.class);
        assertNotNull(actualPrice, "Expected non-null plant price");
        assertEquals(
                0,
                expectedPrice.compareTo(actualPrice),
                () -> "Expected price <" + expectedPrice + "> but was <" + actualPrice + ">"
        );
    }

    @Then("the stock status should be {string}")
    public void verifyStockStatus(String expectedStatus) {
        assertEquals(expectedStatus, response.jsonPath().getString("data.stockStatus"));
    }

    @Then("the stock label should be {string}")
    public void verifyStockLabel(String expectedLabel) {
        assertEquals(expectedLabel, response.jsonPath().getString("data.stockLabel"));
    }

    @Then("the plant should be purchasable")
    public void verifyPurchasable() {
        assertTrue(response.jsonPath().getBoolean("data.canBuy"));
    }

    @Then("the plant should not be purchasable")
    public void verifyNotPurchasable() {
        assertFalse(response.jsonPath().getBoolean("data.canBuy"));
    }

    @Then("the exact stock quantity should be hidden")
    public void verifyQuantityHidden() {
        assertNull(
                response.jsonPath().get("data.availableQuantity"),
                "Expected availableQuantity to be null/hidden"
        );
    }

    @Then("the exact stock quantity should be {int}")
    public void verifyExactQuantity(int expectedQuantity) {
        Integer actualQuantity = response.jsonPath().getObject("data.availableQuantity", Integer.class);
        assertNotNull(actualQuantity, "Expected availableQuantity to be present for low-stock plant");
        assertEquals(expectedQuantity, actualQuantity);
    }

    @Then("the plant details request should fail")
    public void verifyRequestFailed() {
        assertFalse(response.jsonPath().getBoolean("success"));
    }

    @Then("the plant details error message should be {string}")
    public void verifyErrorMessage(String expectedMessage) {
        assertEquals(expectedMessage, response.jsonPath().getString("message"));
    }
}
