package com.itqa.steps.ui.plants;

import com.itqa.pages.PlantCatalogSearchPage;
import com.itqa.pages.PlantFormPage;
import com.itqa.pages.PlantsPage;
import com.itqa.pages.PlantsPage.PlantRow;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.M02TestDataSupport;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.function.Executable;
import static com.itqa.utils.M02TestDataSupport.json;
import static org.junit.jupiter.api.Assertions.*;

public class PlantUiSteps {
    private final BrowserManager session;
    private final M02TestDataSupport data;

    public PlantUiSteps(BrowserManager session, M02TestDataSupport data) {
        this.session = session;
        this.data = data;
    }

    private PlantsPage list() { return new PlantsPage(session.page()); }
    private PlantFormPage form() { return new PlantFormPage(session.page()); }
    private String path() { return URI.create(session.page().url()).getPath(); }

    @When("I open the Admin plant list")
    public void openList() {
        list().open();
    }

    @When("I search the Admin plant list for {string}")
    public void search(String text) {
        list().search(data.unique(text));
    }

    @Then("the Admin plant list should show its columns, the Add Plant button and the highlighted {string} menu item")
    public void verifyListLayout(String menuItem) {
        assertEquals(List.of("Name", "Category", "Price", "Quantity", "Actions"), list().columnNames());
        assertTrue(list().addPlantAvailable(), "Add Plant button");
        assertEquals(menuItem, list().activeMenuItem());
    }

    @Then("every Admin plant row should have Edit and Delete actions")
    public void verifyRowActions() {
        List<PlantRow> plants = list().plants();
        assertFalse(plants.isEmpty(), "No plants listed");
        assertAll(plants.stream().map(plant -> () ->
                assertTrue(plant.editable() && plant.deletable(), "Edit and Delete for " + plant.name())));
    }

    /** Columns: name, category, price, quantity and optionally low (shown or hidden). */
    @Then("these Admin plant rows should be shown:")
    public void verifyRows(DataTable table) {
        List<Executable> checks = new ArrayList<>();
        for (Map<String, String> expected : table.asMaps()) {
            PlantRow row = list().plant(data.unique(expected.get("name")));
            checks.add(() -> assertEquals(
                    List.of(expected.get("category"), expected.get("price"), expected.get("quantity")),
                    List.of(row.category(), amount(row.price()), row.quantity()), expected.get("name")));
            if (expected.containsKey("low")) {
                checks.add(() -> assertEquals(expected.get("low"), badge(row), "Low badge of " + expected.get("name")));
            }
        }
        assertAll(checks);
    }

    /** SRS 6.4.1 fixes two decimal places. The page also groups thousands (1,500.00), which the SRS leaves open. */
    private static String amount(String displayed) {
        assertTrue(displayed.matches("\\d{1,3}(,\\d{3})*\\.\\d{2}|\\d+\\.\\d{2}"), "Two decimals: " + displayed);
        return displayed.replace(",", "");
    }

    private static String badge(PlantRow row) {
        return row.low() ? "shown" : "hidden";
    }

    @When("I sort the Admin plant list by {string} {string}")
    public void sort(String column, String direction) {
        list().sortBy(column, direction);
    }

    @Then("the Admin plant list should show in order:")
    public void verifyOrder(List<String> names) {
        assertEquals(names.stream().map(data::unique).toList(), list().plantNames());
    }

    @Then("the Admin plant list {string} values should be {string}")
    public void verifyColumn(String column, String values) {
        List<String> shown = list().plants().stream()
                .map(plant -> column.equals("price") ? amount(plant.price()) : plant.quantity()).toList();
        assertEquals(List.of(values.split(", ")), shown);
    }

    @Then("the Admin plant list should be empty with {string}")
    public void verifyEmptyList(String message) {
        assertTrue(list().emptyMessageShown(), "Plants are listed: " + list().plantNames());
        assertEquals(message, list().emptyMessage());
    }

    @When("I clear the Admin plant list search")
    public void clearSearch() {
        list().search("");
    }

    @Then("the full Admin plant list should be shown")
    public void verifyFullList() {
        int total = data.totalPlants();
        // Another tester may add or remove plants between the two reads, so read both again a few times.
        for (int retry = 0; retry < 3 && !list().summary().endsWith(" of " + total + " plants"); retry++) {
            list().search("");
            total = data.totalPlants();
        }
        String summary = list().summary();
        assertTrue(summary.endsWith(" of " + total + " plants"), "Expected all " + total + " plants: " + summary);
        assertEquals(Math.min(10, total), list().plantNames().size());
    }

    @When("I filter the Admin plant list by category {string}")
    public void filter(String category) {
        list().filterByCategory(category);
    }
}
