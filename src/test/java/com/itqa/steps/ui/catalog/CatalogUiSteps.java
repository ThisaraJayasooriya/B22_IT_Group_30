package com.itqa.steps.ui.catalog;

import com.itqa.pages.PlantCatalogPage;
import com.itqa.utils.BrowserManager;
import io.cucumber.java.en.*;

import java.util.List;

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

    private String requireSelectedPlant() {
        assertNotNull(selectedPlantName, "No target plant selected in current scenario");
        return selectedPlantName;
    }
}
