package com.itqa.steps.api.catalog;

import com.itqa.api.PlantCatalogApi;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogApiSteps {

    private final PlantCatalogApi catalogApi = new PlantCatalogApi();

    private Response response;
    private Integer selectedCategoryId;

    @When("I request the default public plant catalog")
    public void requestDefaultCatalog() {
        response = catalogApi.getPlants(Map.of());
    }

    @When("I request the public plant catalog with search {string}")
    public void requestCatalogWithSearch(String search) {
        response = catalogApi.getPlants(Map.of("search", search));
    }

    @When("I request the public plant catalog for category {string}")
    public void requestCatalogForCategory(String categoryName) {
        selectedCategoryId = resolveCategoryId(categoryName);
        response = catalogApi.getPlants(Map.of("categoryId", selectedCategoryId));
    }

    @When("I request the public plant catalog sorted by {string} in {string} order")
    public void requestCatalogSorted(String sortBy, String sortDir) {
        response = catalogApi.getPlants(Map.of(
                "sortBy", sortBy,
                "sortDir", sortDir
        ));
    }

    @When("I request the public plant catalog with page {int} and size {int}")
    public void requestCatalogWithPageAndSize(int page, int size) {
        response = catalogApi.getPlants(Map.of(
                "page", page,
                "size", size
        ));
    }

    @When("I request the public plant catalog with page {int}")
    public void requestCatalogWithPage(int page) {
        response = catalogApi.getPlants(Map.of("page", page));
    }

    @When("I request the public plant catalog with size {int}")
    public void requestCatalogWithSize(int size) {
        response = catalogApi.getPlants(Map.of("size", size));
    }

    @When("I request the public plant categories")
    public void requestCategories() {
        response = catalogApi.getCategories();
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

    @Then("the categories request should be successful")
    public void verifyCategoriesSuccess() {
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals(
                "Categories retrieved successfully",
                response.jsonPath().getString("message")
        );
    }

    @Then("the catalog request should fail")
    public void verifyFailure() {
        assertFalse(response.jsonPath().getBoolean("success"));
    }

    @Then("the catalog validation message should contain {string}")
    public void verifyValidationMessage(String expectedMessage) {
        String actualMessage = response.jsonPath().getString("message");
        assertNotNull(actualMessage, "Expected validation message in response");
        assertTrue(
                actualMessage.contains(expectedMessage),
                () -> "Expected message containing <" + expectedMessage + "> but was <" + actualMessage + ">"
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

    @Then("the catalog should contain exactly {int} plants")
    public void verifyPlantCount(int expectedCount) {
        List<Object> content = response.jsonPath().getList("data.content");
        assertNotNull(content);
        assertEquals(expectedCount, content.size());
    }

    @Then("the catalog content should be empty")
    public void verifyCatalogEmpty() {
        var json = response.jsonPath();
        List<Object> content = json.getList("data.content");
        assertAll(
                () -> assertNotNull(content),
                () -> assertTrue(content.isEmpty(), "Expected empty data.content list"),
                () -> assertEquals(0, json.getInt("data.totalElements"))
        );
    }

    @Then("the catalog should contain the following plants in order")
    public void verifyExactPlantsInOrder(DataTable expectedTable) {
        List<String> expected = expectedTable.asList(String.class);
        List<String> actual = response.jsonPath()
                .getList("data.content.name", String.class);

        assertEquals(expected, actual);
    }

    @Then("all returned plants should belong to main category {string}")
    public void verifyParentCategory(String expectedMainCategory) {
        List<String> parentCategories = response.jsonPath()
                .getList("data.content.parentCategoryName", String.class);

        assertFalse(parentCategories.isEmpty(), "Expected non-empty plant list");
        for (String parentCategory : parentCategories) {
            assertEquals(expectedMainCategory, parentCategory);
        }
    }

    @Then("all returned plants should belong to sub-category {string} with matching category ID")
    public void verifySubCategoryAndId(String expectedSubCategory) {
        List<Integer> categoryIds = response.jsonPath()
                .getList("data.content.categoryId", Integer.class);
        List<String> categoryNames = response.jsonPath()
                .getList("data.content.categoryName", String.class);

        assertFalse(categoryIds.isEmpty(), "Expected non-empty plant list");
        for (int i = 0; i < categoryIds.size(); i++) {
            assertEquals(selectedCategoryId, categoryIds.get(i),
                    "Mismatch on categoryId at index " + i);
            assertEquals(expectedSubCategory, categoryNames.get(i),
                    "Mismatch on categoryName at index " + i);
        }
    }

    @Then("the catalog plants should appear in descending price order")
    public void verifyDescendingPriceOrder() {
        List<BigDecimal> prices = response.jsonPath()
                .getList("data.content.price", BigDecimal.class);

        assertNotNull(prices);
        assertFalse(prices.isEmpty(), "Expected non-empty plant list to verify price sorting");

        for (int i = 0; i < prices.size() - 1; i++) {
            int index = i;
            BigDecimal current = prices.get(i);
            BigDecimal next = prices.get(i + 1);
            assertTrue(
                    current.compareTo(next) >= 0,
                    () -> "Prices are not in descending order at index " + index + ": " + current + " < " + next
            );
        }
    }

    @Then("the category hierarchy should match")
    @SuppressWarnings("unchecked")
    public void verifyCategoryHierarchy(DataTable expectedHierarchy) {
        List<List<String>> expectedRows = expectedHierarchy.asLists(String.class);
        List<Map<String, Object>> actualMainCategories = response.jsonPath().getList("data");

        assertNotNull(actualMainCategories);
        assertEquals(expectedRows.size(), actualMainCategories.size(),
                "Unexpected number of main categories");

        for (int i = 0; i < expectedRows.size(); i++) {
            String expectedMainName = expectedRows.get(i).get(0).trim();
            List<String> expectedSubNames = Arrays.stream(expectedRows.get(i).get(1).split(","))
                    .map(String::trim)
                    .toList();

            Map<String, Object> mainCat = actualMainCategories.get(i);
            assertNotNull(mainCat.get("id"), "Main category id should not be null");
            assertEquals(expectedMainName, mainCat.get("name"));

            List<Map<String, Object>> subCats = (List<Map<String, Object>>) mainCat.get("subCategories");
            assertNotNull(subCats, "subCategories should not be null for " + expectedMainName);

            List<String> actualSubNames = subCats.stream()
                    .peek(sub -> assertNotNull(sub.get("id"), "Sub-category id should not be null"))
                    .map(sub -> String.valueOf(sub.get("name")))
                    .toList();

            assertEquals(expectedSubNames, actualSubNames,
                    "Sub-categories mismatch under main category " + expectedMainName);
        }
    }

    @SuppressWarnings("unchecked")
    private int resolveCategoryId(String targetName) {
        Response categoriesResponse = catalogApi.getCategories();
        assertEquals(200, categoriesResponse.statusCode(),
                "Failed to fetch categories to resolve ID for: " + targetName);

        List<Map<String, Object>> mainCategories = categoriesResponse.jsonPath().getList("data");
        for (Map<String, Object> main : mainCategories) {
            if (targetName.equalsIgnoreCase(String.valueOf(main.get("name")))) {
                return ((Number) main.get("id")).intValue();
            }
            List<Map<String, Object>> subCategories = (List<Map<String, Object>>) main.get("subCategories");
            if (subCategories != null) {
                for (Map<String, Object> sub : subCategories) {
                    if (targetName.equalsIgnoreCase(String.valueOf(sub.get("name")))) {
                        return ((Number) sub.get("id")).intValue();
                    }
                }
            }
        }
        return fail("Category not found in /api/client/public/categories: " + targetName);
    }
}
