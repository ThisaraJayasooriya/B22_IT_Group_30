package com.itqa.steps.ui.dashboard;

import com.itqa.pages.DashboardPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.M01TestDataSupport;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class DashboardUiSteps {
    private final BrowserManager session;
    private final M01TestDataSupport data;
    private DashboardPage dashboardPage;
    private int baselineLowStock;
    private int baselineSalesCount;
    private BigDecimal baselineRevenue;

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

    @Given("I record the baseline low-stock count on the Admin Dashboard")
    public void recordBaselineLowStockUi() {
        dashboard().open();
        baselineLowStock = dashboard().lowStockCount();
    }

    @When("I create plants with stock quantities 0, 4, and 5 and reload the Admin Dashboard")
    public void createStockBoundaryPlantsAndReload() {
        Long mainId = data.createMainCategory(data.uniqueCategoryName("Lm"));
        Long subId = data.createSubCategory(data.uniqueCategoryName("Ls"), mainId);
        long tag = System.nanoTime() % 100000;
        data.createPlant("Stock0_" + tag, subId, 10.00, 0);
        data.createPlant("Stock4_" + tag, subId, 10.00, 4);
        data.createPlant("Stock5_" + tag, subId, 10.00, 5);
        dashboard().open();
    }

    @Then("the Dashboard low-stock count should increase by 2")
    public void verifyLowStockIncreasedByTwo() {
        assertEquals(baselineLowStock + 2, dashboard().lowStockCount(),
                "Expected low-stock count (<5, including 0) to increase by 2");
    }

    @Given("I record the baseline sales count and total revenue on the Admin Dashboard")
    public void recordBaselineSalesAndRevenue() {
        dashboard().open();
        baselineSalesCount = dashboard().totalSalesCount();
        baselineRevenue = dashboard().totalRevenueAmount();
    }

    @When("I record 1 Admin sale of 15.50 and 1 Client purchase of 20.00 and reload the Admin Dashboard")
    public void recordAdminSaleAndClientPurchase() {
        Long mainId = data.createMainCategory(data.uniqueCategoryName("Sm"));
        Long subId = data.createSubCategory(data.uniqueCategoryName("Ss"), mainId);
        long tag = System.nanoTime() % 100000;
        Long adminPlantId = data.createPlant("ASale" + tag, subId, 15.50, 5);
        Long clientPlantId = data.createPlant("CSale" + tag, subId, 20.00, 5);
        data.recordAdminSale(adminPlantId, 1);
        data.recordClientPurchase(clientPlantId, 1);
        dashboard().open();
    }

    @Then("the Dashboard total sales should increase by 2 and total revenue should increase by 35.50 with 2 decimal places")
    public void verifySalesAndRevenueIncrease() {
        assertEquals(baselineSalesCount + 2, dashboard().totalSalesCount());
        BigDecimal expectedRevenue = baselineRevenue.add(new BigDecimal("35.50"));
        assertEquals(0, expectedRevenue.compareTo(dashboard().totalRevenueAmount()),
                "Expected revenue " + expectedRevenue + " but got " + dashboard().totalRevenueText());
        assertTrue(dashboard().totalRevenueText().matches(".*\\.\\d{2}$"),
                "Expected 2 decimal places in revenue: " + dashboard().totalRevenueText());
    }

    @When("an unauthenticated guest navigates to the Admin Dashboard")
    public void guestNavigatesToDashboard() {
        dashboard().openAsGuest();
    }

    @Then("the guest should be redirected to {string}")
    public void verifyGuestRedirectedTo(String expectedPath) {
        assertEquals(expectedPath, dashboard().currentPath());
    }

    @Then("the Dashboard client user counts should match the client users list and exclude admin accounts")
    public void verifyDashboardClientUserCountsExcludeAdmins() {
        dashboard().waitUntilLoaded();
        List<Map<String, Object>> users = given()
                .spec(data.adminSpec())
                .queryParams(Map.of("page", 1, "size", 100))
                .when()
                .get("/api/admin/users")
                .jsonPath()
                .getList("data.content");
        assertNotNull(users);

        long expectedTotal = users.size();
        long expectedActive = users.stream()
                .filter(u -> "ACTIVE".equalsIgnoreCase(String.valueOf(u.get("status"))))
                .count();
        long expectedInactive = expectedTotal - expectedActive;
        boolean containsAdmin = users.stream().anyMatch(u -> "ADMIN".equalsIgnoreCase(String.valueOf(u.get("role"))));

        assertFalse(containsAdmin, "Expected /api/admin/users client list to exclude Admin accounts");
        assertEquals(expectedTotal, dashboard().totalUsersCount());
        assertEquals(expectedActive, dashboard().activeUsersCount());
        assertEquals(expectedInactive, dashboard().inactiveUsersCount());
    }

    @When("I click View users in the Client Users card on the Admin Dashboard")
    public void clickViewUsersInClientUsersCard() {
        dashboard().waitUntilLoaded();
        dashboard().clickViewUsers();
    }

    @Then("the browser should navigate to {string}")
    public void verifyBrowserPath(String expectedPath) {
        assertEquals(expectedPath, dashboard().currentPath(),
                "Expected navigation to " + expectedPath + " but landed on " + dashboard().currentPath());
    }

    @Then("the Admin header brand title should be {string}")
    public void verifyAdminHeaderBrandTitle(String expectedTitle) {
        dashboard().waitUntilLoaded();
        assertEquals(expectedTitle, dashboard().headerBrandText(),
                "Expected Admin header brand title '" + expectedTitle + "' but got: " + dashboard().headerBrandText());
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
