package com.itqa.steps.ui.catalog;

import com.itqa.pages.PlantCatalogPage;
import com.itqa.utils.BrowserManager;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;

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
