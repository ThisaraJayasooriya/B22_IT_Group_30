package com.itqa.steps.api.dashboard;

import com.itqa.api.DashboardApi;
import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import static org.junit.jupiter.api.Assertions.*;

public class DashboardApiSteps {
    private final M01TestDataSupport data;
    private Response response;
    private int baseMainCategories;
    private int baseSubCategories;
    private int baseTotalPlants;
    private int baseLowStockPlants;

    public DashboardApiSteps(M01TestDataSupport data) {
        this.data = data;
    }

    @Given("I record the baseline dashboard summary metrics via API")
    public void recordBaselineDashboardMetrics() {
        Response baseline = new DashboardApi(data.adminSpec()).summary();
        assertEquals(200, baseline.statusCode(), "Baseline dashboard call failed: " + baseline.asString());
        baseMainCategories = baseline.jsonPath().getInt("data.categories.mainCategories");
        baseSubCategories = baseline.jsonPath().getInt("data.categories.subCategories");
        baseTotalPlants = baseline.jsonPath().getInt("data.plants.total");
        baseLowStockPlants = baseline.jsonPath().getInt("data.plants.lowStock");
    }

    @Given("I create controlled category and stock boundary plant data via API")
    public void createControlledDashboardData() {
        Long mainId = data.createMainCategory(data.uniqueCategoryName("Dm"));
        Long subId = data.createSubCategory(data.uniqueCategoryName("Ds"), mainId);
        long tag = System.nanoTime() % 100000;
        data.createPlant("LowZero" + tag, subId, 10.00, 0);
        data.createPlant("LowFour" + tag, subId, 15.50, 4);
        data.createPlant("OkFive" + tag, subId, 20.00, 5);
    }

    @When("I request the admin dashboard summary via API as an admin")
    public void requestDashboardSummaryAsAdmin() {
        response = new DashboardApi(data.adminSpec()).summary();
    }

    @When("I request the admin dashboard summary via API as a client")
    public void requestDashboardSummaryAsClient() {
        response = new DashboardApi(data.clientSpec()).summary();
    }

    @Then("the dashboard API response status should be {int}")
    public void verifyDashboardStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode(), "Response body: " + response.asString());
    }

    @Then("the dashboard API summary should accurately reflect the created categories, low-stock plants, sales, and client user totals")
    public void verifyDashboardSummaryMetrics() {
        assertEquals(true, response.jsonPath().getBoolean("success"));
        assertEquals(baseMainCategories + 1, response.jsonPath().getInt("data.categories.mainCategories"));
        assertEquals(baseSubCategories + 1, response.jsonPath().getInt("data.categories.subCategories"));
        assertEquals(baseTotalPlants + 3, response.jsonPath().getInt("data.plants.total"));
        assertEquals(baseLowStockPlants + 2, response.jsonPath().getInt("data.plants.lowStock"));
        assertNotNull(response.jsonPath().get("data.sales.total"));
        assertNotNull(response.jsonPath().get("data.sales.revenue"));
        int totalUsers = response.jsonPath().getInt("data.users.total");
        int activeUsers = response.jsonPath().getInt("data.users.active");
        int inactiveUsers = response.jsonPath().getInt("data.users.inactive");
        assertEquals(totalUsers, activeUsers + inactiveUsers);
    }

    @Then("the dashboard API response should indicate failure with message {string}")
    public void verifyDashboardFailureMessage(String expectedMessage) {
        assertEquals(false, response.jsonPath().getBoolean("success"));
        assertEquals(expectedMessage, response.jsonPath().getString("message"));
    }
}
