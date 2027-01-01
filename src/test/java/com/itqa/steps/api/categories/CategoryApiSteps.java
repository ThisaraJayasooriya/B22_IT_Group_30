package com.itqa.steps.api.categories;

import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.After;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import static org.junit.jupiter.api.Assertions.*;

public class CategoryApiSteps {
    private final M01TestDataSupport data;
    private Response response;
    private String lastCategoryName;
    private Long mainCategoryId;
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
        String name = data.uniqueCategoryName(prefix);
        mainCategoryId = data.createMainCategory(name);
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
