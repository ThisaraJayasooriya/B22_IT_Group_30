package com.itqa.steps.ui.dashboard;

import com.itqa.pages.DashboardPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class DashboardUiSteps {
    private final BrowserManager session;
    private final M01TestDataSupport data;
    private DashboardPage dashboardPage;

    public DashboardUiSteps(BrowserManager session, M01TestDataSupport data) {
        this.session = session;
        this.data = data;
    }

    private DashboardPage dashboard() {
        if (dashboardPage == null) {
            dashboardPage = new DashboardPage(session.page());
        }
        return dashboardPage;
    }

    @When("I view the Admin Dashboard after login")
    public void viewDashboardAfterLogin() {
        dashboard().waitUntilLoaded();
    }

    @Then("the Dashboard navigation item should be active and category and plant counts should match the list data")
    public void verifyDashboardActiveAndCountsMatchLists() {
        assertEquals("/admin/dashboard", dashboard().currentPath());
        assertTrue(dashboard().isDashboardMenuActive(), "Expected Dashboard menu item to be active");

        List<?> mainCats = data.categoryApi().listMain().jsonPath().getList("data");
        List<?> subCats = given().spec(data.adminSpec()).when().get("/api/admin/categories/sub").jsonPath().getList("data");
        int totalPlants = given().spec(data.adminSpec())
                .queryParams(Map.of("page", 1, "size", 1))
                .when().get("/api/admin/plants")
                .jsonPath().getInt("data.totalElements");

        assertEquals(mainCats.size(), dashboard().mainCategoriesCount());
        assertEquals(subCats.size(), dashboard().subCategoriesCount());
        assertEquals(totalPlants, dashboard().totalPlantsCount());
    }
}
