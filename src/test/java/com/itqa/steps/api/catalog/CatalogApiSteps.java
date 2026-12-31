package com.itqa.steps.api.catalog;

import com.itqa.api.PlantCatalogApi;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogApiSteps {

    private final PlantCatalogApi catalogApi =
            new PlantCatalogApi();

    private Response response;

    @When("I request the default public plant catalog")
    public void requestDefaultCatalog() {
        response = catalogApi.getPlants(Map.of());
    }

    @Then("the catalog response status should be {int}")
    public void verifyStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
    }

    @Then("the catalog request should be successful")
    public void verifySuccess() {
        assertTrue(response.jsonPath().getBoolean("success"));

        assertEquals(
                "Plants retrieved successfully",
                response.jsonPath().getString("message")
        );
    }

    @Then("the default catalog pagination should be correct")
    public void verifyPagination() {

        var json = response.jsonPath();

        assertAll(
            () -> assertEquals(1, json.getInt("data.page")),
            () -> assertEquals(12, json.getInt("data.size")),
            () -> assertEquals(15, json.getInt("data.totalElements")),
            () -> assertEquals(2, json.getInt("data.totalPages")),
            () -> assertTrue(json.getBoolean("data.first")),
            () -> assertFalse(json.getBoolean("data.last"))
        );
    }

    @Then("the catalog plants should appear in ascending name order")
    public void verifyPlantOrder() {

        List<String> expected = List.of(
                "Aloe Vera",
                "Basil",
                "Bird Nest Fern",
                "Boston Fern",
                "Cactus",
                "Echeveria",
                "Hibiscus",
                "Jade Plant",
                "Jasmine",
                "Lavender",
                "Maidenhair Fern",
                "Mint"
        );

        List<String> actual = response.jsonPath()
                .getList("data.content.name", String.class);

        assertEquals(expected, actual);
    }
}