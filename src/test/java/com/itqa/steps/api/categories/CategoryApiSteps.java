package com.itqa.steps.api.categories;

import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryApiSteps {
    private final M01TestDataSupport data;
    private Response response;
    private String lastCategoryName;
    private String mainCategoryName;
    private String subCategoryName;
    private Long mainCategoryId;
    private Long secondMainCategoryId;
    private Long subCategoryId;

    public CategoryApiSteps(M01TestDataSupport data) {
        this.data = data;
    }

    @After("@m01")
    public void cleanupCreatedData() {
        data.cleanup();
    }

    @Given("I am authenticated as an admin via API")
    public void authenticatedAsAdminViaApi() {
        assertNotNull(data.adminToken());
    }

    @When("I create a main category via API with unique prefix {string}")
    public void createMainCategoryWithPrefix(String prefix) {
        lastCategoryName = data.uniqueCategoryName(prefix);
        response = data.categoryApi().create(lastCategoryName, null);
        if (response.statusCode() == 201) {
            mainCategoryId = response.jsonPath().getLong("data.id");
            data.trackCategory(mainCategoryId);
        }
    }

    @Given("an existing main category with unique prefix {string}")
    public void existingMainCategory(String prefix) {
        mainCategoryName = data.uniqueCategoryName(prefix);
        mainCategoryId = data.createMainCategory(mainCategoryName);
    }

    @Given("an existing sub-category with unique prefix {string} under the main category")
    public void existingSubCategoryUnderMain(String prefix) {
        subCategoryName = data.uniqueCategoryName(prefix);
        subCategoryId = data.createSubCategory(subCategoryName, mainCategoryId);
    }

    @Given("a plant exists under the sub-category")
    public void plantExistsUnderSubCategory() {
        data.createPlant("Plt" + System.nanoTime() % 100000, subCategoryId, 12.50, 5);
    }

    @When("I update the sub-category via API setting its parentId to null")
    public void updateSubCategoryParentToNull() {
        response = data.categoryApi().update(subCategoryId, subCategoryName, null);
    }

    @When("I create a category via API with unique prefix {string} under the sub-category")
    public void createCategoryUnderSubCategory(String prefix) {
        lastCategoryName = data.uniqueCategoryName(prefix);
        response = data.categoryApi().create(lastCategoryName, subCategoryId);
        if (response.statusCode() == 201) {
            data.trackCategory(response.jsonPath().getLong("data.id"));
        }
    }

    @When("I update the main category via API setting its parentId to its own ID")
    public void updateMainCategoryOwnParent() {
        response = data.categoryApi().update(mainCategoryId, mainCategoryName, mainCategoryId);
    }

    @Given("a second existing main category with unique prefix {string}")
    public void secondExistingMainCategory(String prefix) {
        String name = data.uniqueCategoryName(prefix);
        secondMainCategoryId = data.createMainCategory(name);
    }

    @When("I update the main category via API setting its parentId to the second main category")
    public void updateMainCategoryUnderSecondMain() {
        response = data.categoryApi().update(mainCategoryId, mainCategoryName, secondMainCategoryId);
    }

    @When("I delete the main category via API")
    public void deleteMainCategory() {
        response = data.categoryApi().delete(mainCategoryId);
        if (response.statusCode() == 200) {
            data.untrackCategory(mainCategoryId);
        }
    }

    @Then("the category API response should omit the data field")
    public void verifyDataFieldOmitted() {
        assertNull(response.jsonPath().get("data"), "Expected data field to be omitted: " + response.asString());
    }

    @When("I list categories via API with page {int}, size {int}, search {string}, sortBy {string}, sortDir {string}")
    public void listCategoriesWithParams(int page, int size, String search, String sortBy, String sortDir) {
        response = data.categoryApi().list(Map.of(
                "page", page,
                "size", size,
                "search", search,
                "sortBy", sortBy,
                "sortDir", sortDir));
    }

    @When("I submit a lowercase duplicate of the existing main category via API")
    public void submitLowercaseDuplicateMainCategory() {
        response = data.categoryApi().create(mainCategoryName.toLowerCase(), null);
        if (response.statusCode() == 201) {
            data.trackCategory(response.jsonPath().getLong("data.id"));
        }
    }

    @When("I create a sub-category via API with unique prefix {string} under the main category")
    public void createSubCategoryUnderMain(String prefix) {
        lastCategoryName = data.uniqueCategoryName(prefix);
        response = data.categoryApi().create(lastCategoryName, mainCategoryId);
        if (response.statusCode() == 201) {
            subCategoryId = response.jsonPath().getLong("data.id");
            data.trackCategory(subCategoryId);
        }
    }

    @When("I create a main category via API with padded 3-char name {string}")
    public void createMainCategoryWithPaddedName(String paddedName) {
        String trimmed = paddedName.trim();
        String toSend = paddedName;
        if (data.findCategoryIdByExactName(trimmed) != null) {
            trimmed = "Z" + (char) ('a' + (System.nanoTime() % 26)) + (char) ('a' + ((System.nanoTime() / 26) % 26));
            toSend = "  " + trimmed + "  ";
        }
        lastCategoryName = trimmed;
        response = data.categoryApi().create(toSend, null);
        if (response.statusCode() == 201) {
            data.trackCategory(response.jsonPath().getLong("data.id"));
        }
    }

    @When("I create a main category via API with exact raw name {string}")
    public void createMainCategoryWithRawName(String rawName) {
        lastCategoryName = rawName.trim();
        response = data.categoryApi().create(rawName, null);
        if (response.statusCode() == 201) {
            data.trackCategory(response.jsonPath().getLong("data.id"));
        }
    }

    @Then("the category API response should indicate failure with message {string}")
    public void verifyFailureMessage(String expectedMessage) {
        assertEquals(false, response.jsonPath().getBoolean("success"));
        assertEquals(expectedMessage, response.jsonPath().getString("message"));
    }

    @Then("the category API field error for {string} should be {string}")
    public void verifyFieldError(String field, String expectedError) {
        assertEquals(expectedError, response.jsonPath().getString("errors." + field));
    }

    @Then("the created category data should have the submitted name and the main category parentId")
    public void verifyCreatedSubCategoryData() {
        assertNotNull(response.jsonPath().get("data.id"));
        assertEquals(lastCategoryName, response.jsonPath().getString("data.name"));
        assertEquals(mainCategoryId, response.jsonPath().getLong("data.parentId"));
    }

    @Then("the category API response status should be {int}")
    public void verifyStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode(), "Response body: " + response.asString());
    }

    @Then("the category API response should indicate success with message {string}")
    public void verifySuccessMessage(String expectedMessage) {
        assertEquals(true, response.jsonPath().getBoolean("success"));
        assertEquals(expectedMessage, response.jsonPath().getString("message"));
    }

    @Then("the created category data should have the submitted name and null parentId")
    public void verifyCreatedMainCategoryData() {
        assertNotNull(response.jsonPath().get("data.id"));
        assertEquals(lastCategoryName, response.jsonPath().getString("data.name"));
        assertNull(response.jsonPath().get("data.parentId"));
    }
}
