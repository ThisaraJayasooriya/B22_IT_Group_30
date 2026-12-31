package com.itqa.steps.ui.details;

import com.itqa.pages.ClientLoginPage;
import com.itqa.pages.PlantCatalogPage;
import com.itqa.pages.PlantDetailsPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.PlantTestData;
import io.cucumber.java.en.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PlantDetailsUiSteps {

    private final BrowserManager session;
    private PlantDetailsPage detailsPage;
    private PlantCatalogPage catalogPage;
    private ClientLoginPage loginPage;
    private String loggedInUsername;

    public PlantDetailsUiSteps(BrowserManager session) {
        this.session = session;
    }

    @Given("I log in to the client application")
    public void loginToClientApp() {
        String username = PlantTestData.resolveCredential("client.username", "CLIENT_USERNAME");
        String password = PlantTestData.resolveCredential("client.password", "CLIENT_PASSWORD");
        assertNotNull(username, "Missing client.username / CLIENT_USERNAME");
        assertNotNull(password, "Missing client.password / CLIENT_PASSWORD");

        loggedInUsername = username;
        loginPage = new ClientLoginPage(session.page());
        loginPage.login(username, password);
    }

    @When("I open the plant details from the catalog for {string}")
    public void openDetailsFromCatalog(String plantName) {
        catalog().openPlantDetails(plantName);
        details().waitForPageLoaded();
    }

    @When("I open the plant details page for {string}")
    public void openDetailsByPlantName(String plantName) {
        long plantId = PlantTestData.findPublicPlantIdByName(plantName);
        details().openPlantDetails(plantId);
    }

    @When("I open the plant details page for ID {long}")
    public void openDetailsByPlantId(long plantId) {
        details().openPlantDetails(plantId);
    }

    @When("I apply catalog search {string}, category {string} and sort {string}")
    public void applyCatalogFiltersAndSort(String search, String category, String sortOption) {
        PlantCatalogPage cat = catalog();
        cat.filterByCategory(category);
        cat.sortBy(sortOption);
        cat.searchPlant(search);
    }

    @When("I reset catalog filters, sort by {string} and go to page {int}")
    public void resetSortAndGoToPage(String sortOption, int pageNumber) {
        PlantCatalogPage cat = catalog();
        cat.resetFilters();
        cat.sortBy(sortOption);
        cat.goToPage(pageNumber);
    }

    @When("I click Back to Catalog on the plant details page")
    public void clickBackToCatalog() {
        details().clickBackToCatalog();
        catalog().waitForLoaded();
    }

    @Then("the browser URL should end with the plant details path for {string}")
    public void verifyDetailsUrlForPlant(String plantName) {
        long expectedId = PlantTestData.findPublicPlantIdByName(plantName);
        String currentUrl = details().getCurrentUrl();
        String expectedSuffix = "/client/plants/" + expectedId;
        assertTrue(
                currentUrl.endsWith(expectedSuffix),
                () -> "Expected URL ending with <" + expectedSuffix + "> but was <" + currentUrl + ">"
        );
    }

    @Then("the client header should show the logged-in username")
    public void verifyClientLoggedInHeader() {
        ClientLoginPage header = loginPage != null ? loginPage : new ClientLoginPage(session.page());
        assertTrue(header.isLoggedInHeaderVisible(), "Expected client header username to be visible");
        assertEquals(loggedInUsername, header.getLoggedInUsername());
    }

    @Then("the details page plant name should be {string}")
    public void verifyDetailsPlantName(String expectedName) {
        assertEquals(expectedName, details().getPlantName());
    }

    @Then("the details page category path should be {string}")
    public void verifyDetailsCategoryPath(String expectedCategoryPath) {
        assertEquals(expectedCategoryPath, details().getCategoryPath());
    }

    @Then("the details page price should be {string}")
    public void verifyDetailsPrice(String expectedPrice) {
        assertEquals(expectedPrice, details().getPlantPrice());
    }

    @Then("the details page stock badge should display {string}")
    public void verifyDetailsStockBadgeText(String expectedLabel) {
        assertEquals(expectedLabel, details().getStockBadgeText());
    }

    @Then("the details page stock badge should be {word}")
    public void verifyDetailsStockBadgeColor(String expectedColorName) {
        String expectedRgb = switch (expectedColorName.toLowerCase()) {
            case "orange" -> "rgb(253, 126, 20)";
            case "red" -> "rgb(220, 53, 69)";
            case "green" -> "rgb(25, 135, 84)";
            default -> fail("Unsupported badge color expectation: " + expectedColorName);
        };
        assertEquals(expectedRgb, details().getStockBadgeColor());
    }

    @Then("the details page Buy button should be enabled")
    public void verifyDetailsBuyEnabled() {
        assertTrue(details().isBuyEnabled());
    }

    @Then("the details page Buy button should be disabled")
    public void verifyDetailsBuyDisabled() {
        assertFalse(details().isBuyEnabled());
    }

    @Then("the catalog should restore search {string}, category {string} and sort {string}")
    public void verifyRestoredFilterAndSortState(
            String expectedSearch,
            String expectedCategoryLabel,
            String expectedSortValue
    ) {
        PlantCatalogPage cat = catalog();
        String url = session.page().url();
        assertAll(
                () -> assertTrue(url.contains("/client/plants"), "Expected catalog URL, got: " + url),
                () -> assertEquals(expectedSearch, cat.getSearchInputValue(), "Restored search input mismatch"),
                () -> assertEquals(expectedCategoryLabel, cat.getSelectedCategoryLabel(), "Restored category mismatch"),
                () -> assertEquals(expectedSortValue, cat.getSelectedSortValue(), "Restored sort mismatch"),
                () -> assertEquals(
                        List.of("Bird Nest Fern", "Maidenhair Fern", "Boston Fern"),
                        cat.getPlantNames(),
                        "Restored filtered & price-sorted cards mismatch"
                )
        );
    }

    @Then("the catalog should restore page {int} and sort {string} with {int} plant cards")
    public void verifyRestoredPageAndSortState(
            int expectedPage,
            String expectedSortValue,
            int expectedCardCount
    ) {
        PlantCatalogPage cat = catalog();
        String url = session.page().url();
        assertAll(
                () -> assertTrue(url.contains("page=" + expectedPage), "Expected page=" + expectedPage + " in URL: " + url),
                () -> assertEquals(expectedPage, cat.getActivePageNumber(), "Restored pagination page mismatch"),
                () -> assertEquals(expectedSortValue, cat.getSelectedSortValue(), "Restored sort mismatch"),
                () -> assertEquals(expectedCardCount, cat.getPlantCount(), "Restored page card count mismatch")
        );
    }

    @Then("the plant not found error message {string} should be displayed")
    public void verifyNotFoundMessage(String expectedMessage) {
        assertTrue(details().isNotFoundVisible(), "Expected plant-not-found container to be visible");
        assertEquals(expectedMessage, details().getNotFoundMessage());
    }

    private PlantDetailsPage details() {
        if (detailsPage == null) {
            detailsPage = new PlantDetailsPage(session.page());
        }
        return detailsPage;
    }

    private PlantCatalogPage catalog() {
        if (catalogPage == null) {
            catalogPage = new PlantCatalogPage(session.page());
        }
        return catalogPage;
    }
}
