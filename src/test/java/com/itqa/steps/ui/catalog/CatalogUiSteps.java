package com.itqa.steps.ui.catalog;

import com.itqa.api.PlantCatalogApi;
import com.itqa.api.PlantDetailsApi;
import com.itqa.pages.PlantCatalogPage;
import com.itqa.pages.PlantDetailsPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.PlantTestData;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogUiSteps {

    private final BrowserManager session;
    private PlantCatalogPage catalogPage;
    private String selectedPlantName;

    public CatalogUiSteps(BrowserManager session) {
        this.session = session;
    }

    @Given("the plant {string} has zero stock")
    public void ensurePlantHasZeroStock(String plantName) {
        PlantTestData.ensurePlantExistsWithQuantity(plantName, 0);
    }

    @Given("I open the public plant catalog")
    public void openCatalog() {
        catalogPage = new PlantCatalogPage(session.page());
        catalogPage.openCatalog();
    }

    @When("I search the catalog for {string}")
    public void searchCatalog(String name) {
        selectedPlantName = name;
        catalogPage.searchPlant(name);
    }

    @When("I navigate to catalog page {int}")
    public void navigateToPage(int pageNumber) {
        catalogPage.goToPage(pageNumber);
    }

    @When("I filter the catalog by category {string}")
    public void filterByCategory(String category) {
        catalogPage.filterByCategory(category);
    }

    @When("I sort the catalog by {string}")
    public void sortCatalogBy(String sortOption) {
        catalogPage.sortBy(sortOption);
    }

    @Then("the catalog plant name should be {string}")
    public void verifyCatalogPlantName(String expectedName) {
        selectedPlantName = expectedName;
        List<String> visibleNames = catalogPage.getPlantNames();
        assertTrue(
                visibleNames.contains(expectedName),
                () -> "Expected plant <" + expectedName + "> in catalog cards, but found: " + visibleNames
        );
    }

    @Then("the displayed category should be {string}")
    public void verifyDisplayedCategory(String expectedCategory) {
        assertEquals(expectedCategory, catalogPage.getPlantCategory(requireSelectedPlant()));
    }

    @Then("the displayed price should be {string}")
    public void verifyDisplayedPrice(String expectedPrice) {
        assertEquals(expectedPrice, catalogPage.getPlantPrice(requireSelectedPlant()));
    }

    @Then("the stock badge should display {string}")
    public void verifyStockBadgeText(String expectedLabel) {
        assertEquals(expectedLabel, catalogPage.getStockBadgeText(requireSelectedPlant()));
    }

    @Then("the stock badge should be {word}")
    public void verifyStockBadgeColor(String expectedColorName) {
        String expectedRgb = switch (expectedColorName.toLowerCase()) {
            case "orange" -> "rgb(253, 126, 20)";
            case "red" -> "rgb(220, 53, 69)";
            case "green" -> "rgb(25, 135, 84)";
            default -> fail("Unsupported badge color expectation: " + expectedColorName);
        };
        assertEquals(expectedRgb, catalogPage.getStockBadgeColor(requireSelectedPlant()));
    }

    @Then("the Buy button should be enabled")
    public void verifyBuyButtonEnabled() {
        assertTrue(catalogPage.isBuyEnabled(requireSelectedPlant()));
    }

    @Then("the Buy button should be disabled")
    public void verifyBuyButtonDisabled() {
        assertFalse(catalogPage.isBuyEnabled(requireSelectedPlant()));
    }

    @Then("Cactus should display the correct out-of-stock information")
    public void verifyCactusStock() {
        final String plantName = "Cactus";

        // 1. Searched catalog card state (?search=Cactus)
        String searchedBadgeText = catalogPage.getStockBadgeText(plantName);
        String searchedBadgeColor = catalogPage.getStockBadgeColor(plantName);
        boolean searchedBuyEnabled = catalogPage.isBuyEnabled(plantName);

        // 2. Default (unfiltered) catalog card state
        catalogPage.resetFilters();
        String defaultBadgeText = catalogPage.getStockBadgeText(plantName);
        String defaultBadgeColor = catalogPage.getStockBadgeColor(plantName);
        boolean defaultBuyEnabled = catalogPage.isBuyEnabled(plantName);

        // 3. Details-page consistency, then return to ?search=Cactus so failure screenshot captures the catalog defect
        catalogPage.searchPlant(plantName);
        catalogPage.openPlantDetails(plantName);
        PlantDetailsPage detailsPage = new PlantDetailsPage(session.page());
        detailsPage.waitForPageLoaded();
        String detailsBadgeText = detailsPage.getStockBadgeText();
        String detailsBadgeColor = detailsPage.getStockBadgeColor();
        boolean detailsBuyEnabled = detailsPage.isBuyEnabled();

        detailsPage.clickBackToCatalog();
        catalogPage.waitForLoaded();

        // 4. Public API (catalog list + plant details) & hidden quantity check
        long cactusId = PlantTestData.findPublicPlantIdByName(plantName);
        Response catalogApiRes = new PlantCatalogApi().getPlants(Map.of("search", plantName));
        Response detailsApiRes = new PlantDetailsApi().getPlantById(cactusId);

        assertAll(
                // Searched catalog UI assertions (fails when BUG-M5-001 is present)
                () -> assertEquals("Out of Stock", searchedBadgeText,
                        "Searched catalog badge text for zero-stock Cactus"),
                () -> assertEquals("rgb(220, 53, 69)", searchedBadgeColor,
                        "Searched catalog badge color (expected red) for zero-stock Cactus"),
                () -> assertFalse(searchedBuyEnabled,
                        "Searched catalog Buy button should be disabled for zero-stock Cactus"),
                () -> assertFalse(searchedBadgeText.matches(".*\\d+.*"),
                        "Searched catalog badge should hide exact numeric quantity when stock is 0"),

                // Default unfiltered catalog UI assertions (fails when BUG-M5-001 is present)
                () -> assertEquals("Out of Stock", defaultBadgeText,
                        "Default catalog badge text for zero-stock Cactus"),
                () -> assertEquals("rgb(220, 53, 69)", defaultBadgeColor,
                        "Default catalog badge color (expected red) for zero-stock Cactus"),
                () -> assertFalse(defaultBuyEnabled,
                        "Default catalog Buy button should be disabled for zero-stock Cactus"),

                // Plant Details UI consistency assertions
                () -> assertEquals("Out of Stock", detailsBadgeText,
                        "Details screen badge text should show Out of Stock"),
                () -> assertEquals("rgb(220, 53, 69)", detailsBadgeColor,
                        "Details screen badge color should be red"),
                () -> assertFalse(detailsBuyEnabled,
                        "Details screen Buy button should be disabled"),
                () -> assertFalse(detailsBadgeText.matches(".*\\d+.*"),
                        "Details screen badge should hide exact numeric quantity when stock is 0"),

                // Public API consistency & hidden quantity assertions
                () -> assertEquals(200, catalogApiRes.statusCode()),
                () -> assertEquals("OUT_OF_STOCK",
                        catalogApiRes.jsonPath().getString("data.content[0].stockStatus"),
                        "Public catalog API stockStatus should be OUT_OF_STOCK"),
                () -> assertEquals("Out of Stock",
                        catalogApiRes.jsonPath().getString("data.content[0].stockLabel"),
                        "Public catalog API stockLabel should be Out of Stock"),
                () -> assertNull(catalogApiRes.jsonPath().get("data.content[0].availableQuantity"),
                        "Public catalog API availableQuantity should be hidden (null) for zero stock"),
                () -> assertFalse(catalogApiRes.jsonPath().getBoolean("data.content[0].canBuy"),
                        "Public catalog API canBuy should be false"),
                () -> assertEquals(200, detailsApiRes.statusCode()),
                () -> assertEquals("OUT_OF_STOCK",
                        detailsApiRes.jsonPath().getString("data.stockStatus"),
                        "Public details API stockStatus should be OUT_OF_STOCK"),
                () -> assertNull(detailsApiRes.jsonPath().get("data.availableQuantity"),
                        "Public details API availableQuantity should be hidden (null) for zero stock")
        );
    }

    @Then("the active catalog page number should be {int}")
    public void verifyActivePageNumber(int expectedPage) {
        assertEquals(expectedPage, catalogPage.getActivePageNumber());
    }

    @Then("the catalog page should display {int} plant cards")
    public void verifyDisplayedPlantCardCount(int expectedCount) {
        assertEquals(expectedCount, catalogPage.getPlantCount());
    }

    @Then("the catalog page should display the following plants in order")
    public void verifyDisplayedPlantsInOrder(DataTable expectedTable) {
        List<String> expectedNames = expectedTable.asList(String.class);
        assertEquals(expectedNames, catalogPage.getPlantNames());
    }

    @Then("the catalog empty state message {string} should be displayed")
    public void verifyEmptyStateMessage(String expectedMessage) {
        assertTrue(catalogPage.isEmptyStateVisible(), "Expected empty catalog message to be visible");
        assertEquals(expectedMessage, catalogPage.getEmptyStateMessage());
        assertEquals(0, catalogPage.getPlantCount());
    }

    @Then("the category filter dropdown should display the following hierarchy")
    public void verifyCategoryDropdownHierarchy(DataTable expectedTable) {
        List<List<String>> expectedRows = expectedTable.asLists(String.class);
        Map<String, List<String>> actualHierarchy = catalogPage.getCategoryDropdownHierarchy();

        assertEquals(expectedRows.size(), actualHierarchy.size(),
                "Unexpected number of parent category groups in dropdown");

        List<String> actualMainCategories = new ArrayList<>(actualHierarchy.keySet());
        for (int i = 0; i < expectedRows.size(); i++) {
            String expectedMain = expectedRows.get(i).get(0).trim();
            List<String> expectedSubs = Arrays.stream(expectedRows.get(i).get(1).split(","))
                    .map(String::trim)
                    .toList();

            assertEquals(expectedMain, actualMainCategories.get(i),
                    "Main category optgroup mismatch at index " + i);
            assertTrue(catalogPage.hasAllOptionForMainCategory(expectedMain),
                    "Expected 'All " + expectedMain + "' option inside optgroup " + expectedMain);
            assertEquals(expectedSubs, actualHierarchy.get(expectedMain),
                    "Child sub-categories mismatch under " + expectedMain);
        }
    }

    @Then("all displayed plant cards should belong to main category {string}")
    public void verifyAllCardsBelongToMainCategory(String expectedMainCategory) {
        List<String> categoryPaths = catalogPage.getDisplayedCategories();
        assertFalse(categoryPaths.isEmpty(), "Expected displayed plant cards");
        String expectedPrefix = expectedMainCategory + " > ";
        for (String path : categoryPaths) {
            assertTrue(
                    path.startsWith(expectedPrefix),
                    () -> "Expected category path starting with <" + expectedPrefix + "> but was <" + path + ">"
            );
        }
    }

    @Then("all displayed plant cards should display category path {string}")
    public void verifyAllCardsDisplayCategoryPath(String expectedCategoryPath) {
        List<String> categoryPaths = catalogPage.getDisplayedCategories();
        assertFalse(categoryPaths.isEmpty(), "Expected displayed plant cards");
        for (String path : categoryPaths) {
            assertEquals(expectedCategoryPath, path);
        }
    }

    @Then("the displayed plant prices across pages 1 and 2 should be in descending order")
    public void verifyDescendingPricesAcrossTwoPages() {
        assertEquals(1, catalogPage.getActivePageNumber());
        List<BigDecimal> page1Prices = parsePrices(catalogPage.getPlantPrices());
        assertEquals(12, page1Prices.size(), "Expected 12 prices on page 1");

        catalogPage.goToPage(2);
        assertEquals(2, catalogPage.getActivePageNumber());
        List<BigDecimal> page2Prices = parsePrices(catalogPage.getPlantPrices());
        assertEquals(3, page2Prices.size(), "Expected 3 prices on page 2");

        List<BigDecimal> allPrices = new ArrayList<>(page1Prices.size() + page2Prices.size());
        allPrices.addAll(page1Prices);
        allPrices.addAll(page2Prices);

        for (int i = 0; i < allPrices.size() - 1; i++) {
            int index = i;
            BigDecimal current = allPrices.get(i);
            BigDecimal next = allPrices.get(i + 1);
            assertTrue(
                    current.compareTo(next) >= 0,
                    () -> "Displayed prices not in descending order at index " + index
                            + ": " + current + " < " + next
            );
        }
    }

    private static List<BigDecimal> parsePrices(List<String> rawPrices) {
        return rawPrices.stream()
                .map(raw -> new BigDecimal(raw.replace(",", "").trim()))
                .toList();
    }

    private String requireSelectedPlant() {
        assertNotNull(selectedPlantName, "No target plant selected in current scenario");
        return selectedPlantName;
    }
}
