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

    /** Every page is read before anything is checked, so one wrong page does not hide the others. */
    @Then("the controlled Admin plant pages should be:")
    public void verifyPages(DataTable table) {
        List<Executable> checks = new ArrayList<>();
        List<String> reached = new ArrayList<>();
        for (Map<String, String> expected : table.asMaps()) {
            String page = expected.get("page");
            if (!page.equals("1")) list().goTo(page);
            List<String> names = list().plantNames();
            String summary = list().summary();
            reached.addAll(names);
            checks.add(() -> assertEquals(Integer.parseInt(expected.get("count")), names.size(), "Plants on page " + page));
            checks.add(() -> assertEquals(pagingPlant(expected.get("first")), names.get(0), "First on page " + page));
            checks.add(() -> assertEquals(pagingPlant(expected.get("last")), names.get(names.size() - 1), "Last on page " + page));
            checks.add(() -> assertEquals(expected.get("summary"), summary, "Summary of page " + page));
        }
        List<String> all = IntStream.rangeClosed(1, 23).mapToObj(n -> pagingPlant(String.valueOf(n))).toList();
        checks.add(() -> assertEquals(all, reached, "Every plant exactly once"));
        assertAll(checks);
    }

    @Then("going back with {string} should show the same plants as page {int}")
    public void verifyPreviousPage(String control, int page) {
        list().goTo(control);
        List<String> afterPrevious = list().plantNames();
        list().goTo("1");
        list().goTo(String.valueOf(page));
        assertEquals(list().plantNames(), afterPrevious);
    }

    private String pagingPlant(String number) {
        return data.unique("M2-Page %02d".formatted(Integer.parseInt(number)));
    }

    @Then("the Admin plant Low badges should be:")
    public void verifyLowBadges(List<List<String>> plants) {
        assertAll(plants.stream().map(expected -> {
            PlantRow row = list().plant(data.unique(expected.get(0)));
            return () -> assertEquals(expected.subList(1, 3), List.of(row.quantity(), badge(row)),
                    "Quantity and Low badge of " + expected.get(0));
        }));
    }

    @When("I click Add Plant on the Admin plant list")
    public void clickAddPlant() {
        list().clickAddPlant();
        form().waitUntilLoaded();
    }

    @Then("the plant form should show Plant Name, Category, Price and Quantity")
    public void verifyFormFields() {
        assertTrue(form().allFieldsShown());
    }

    @Then("the plant form should offer only sub-categories, including {string} but not {string}")
    public void verifyCategoryOptions(String included, String excluded) {
        List<String> options = form().categoryOptions();
        assertEquals(data.subCategoryNames().stream().sorted().toList(), options.stream().sorted().toList());
        assertTrue(options.containsAll(List.of(included.split(", "))), "Offered: " + options);
        for (String main : excluded.split(", ")) assertFalse(options.contains(main), main + " is a main category");
    }

    @When("I fill the plant form with {string}, {string}, {string} and {string}")
    public void fillForm(String name, String category, String price, String quantity) {
        form().fill(data.unique(name), category, price, quantity);
    }

    @When("I cancel the plant form")
    public void cancelForm() {
        form().cancel();
        list().waitUntilLoaded();
    }

    @When("I open the Edit Plant page for unknown ID {long}")
    public void openUnknownPlant(long id) {
        form().openUnknown(id);
    }

    @Then("the plant form page should display {string}")
    public void verifyNotFound(String message) {
        assertEquals(message, form().notFoundMessage());
    }

    @When("I open the Add Plant page")
    public void openAddPage() {
        form().openAdd();
    }

    /** Values are quoted in the table so that blank and space-only values stay visible. */
    @Then("saving the plant form with these {string} values should show:")
    public void verifyInvalidValues(String field, DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            String value = row.get("value").substring(1, row.get("value").length() - 1);
            if (field.equals("Plant Name")) data.requireAbsent(value);
            switch (field) {
                case "Plant Name" -> form().enterName(value);
                case "Price" -> form().enterPrice(value);
                case "Quantity" -> form().enterQuantity(value);
                default -> throw new IllegalArgumentException(field);
            }
            verifyRejected(row.get("message"), field);
            if (field.equals("Plant Name") && !value.isBlank()) assertFalse(data.wasSaved(value), value + " was saved");
        }
    }

    @Then("saving the plant form should show {string} below {string}")
    public void verifyRejected(String message, String field) {
        String formPath = path();
        form().save();
        assertEquals(formPath, path(), "The form must stay open");
        assertEquals(message, form().error(field), "Message below " + field);
        assertTrue(form().errorIsRed(field), "The message must be red");
    }

    @When("I set the plant form quantity to {string} and clear the category")
    public void setQuantityAndClearCategory(String quantity) {
        form().enterQuantity(quantity);
        form().clearCategory();
    }

    @When("I click Edit for Admin plant {string}")
    public void clickEdit(String name) {
        list().clickEdit(data.unique(name));
        form().waitUntilLoaded();
    }

    @When("I change the plant form name to {string}")
    public void changeName(String name) {
        form().enterName(data.unique(name));
    }

    @When("I save the plant form")
    public void saveForm() {
        form().save();
    }

    @Then("the Admin plant list should display the success message {string}")
    public void verifySuccess(String message) {
        verifyAlert(message, true);
    }

    @Then("a guest should see plant {string} in the Client catalog at {string}")
    public void verifyClientCatalog(String name, String price) {
        PlantCatalogSearchPage catalog = new PlantCatalogSearchPage(session.page());
        catalog.search(data.unique(name));
        assertEquals(price, amount(catalog.priceOf(data.unique(name))));
    }

    private void verifyAlert(String message, boolean success) {
        assertEquals("/admin/plants", path());
        list().waitUntilLoaded();
        assertEquals(message, list().alertMessage());
        assertEquals(success, list().alertIsSuccess(), "Success style");
    }

    @Then("the plant form should contain {string}, {string}, {string} and {string}")
    public void verifyFormValues(String name, String category, String price, String quantity) {
        assertEquals(List.of(data.unique(name), category, price, quantity),
                List.of(form().name(), form().category(), form().price(), form().quantity()));
    }

    @When("I click Delete for Admin plant {string} and cancel")
    public void cancelDelete(String name) {
        list().askToDelete(data.unique(name));
        assertTrue(list().deleteConfirmationShown(), "Confirmation prompt");
        list().cancelDelete();
    }

    @When("I click Delete for Admin plant {string} and confirm")
    public void confirmDelete(String name) {
        list().askToDelete(data.unique(name));
        assertTrue(list().deleteConfirmationShown(), "Confirmation prompt");
        list().confirmDelete();
    }

    @Then("Admin plant {string} should still be listed and no message shown")
    public void verifyStillListed(String name) {
        assertEquals(List.of(data.unique(name)), list().plantNames());
        assertFalse(list().alertShown(), "No message expected");
        assertFalse(json(data.plants().getById(data.plantId(name))).getMap("data").isEmpty());
    }

    @Then("the Admin plant list should display the error message {string}")
    public void verifyError(String message) {
        verifyAlert(message, false);
    }

    /** A "{plant name}" in the path stands for the ID of that plant. */
    @Then("the plant form should stay on {string} with {string} below {string}")
    public void verifyStaysOnForm(String expectedPath, String message, String field) {
        int start = expectedPath.indexOf('{');
        String resolved = start < 0 ? expectedPath : expectedPath.substring(0, start)
                + data.plantId(expectedPath.substring(start + 1, expectedPath.length() - 1));
        assertEquals(resolved, path(), "The form must stay open");
        assertEquals(message, form().error(field), "Message below " + field);
    }

    @Then("the Low badge of Admin plant {string} should be {word} and the API lowStock value should be {word}")
    public void verifyBadgeMatchesApi(String name, String badge, String lowStock) {
        PlantRow row = list().plant(data.unique(name));
        String apiValue = json(data.plants().getById(data.plantId(name))).getString("data.lowStock");
        assertAll(
                () -> assertEquals(lowStock, apiValue, "API lowStock"),
                () -> assertEquals(badge, badge(row), "Low badge at quantity " + row.quantity()));
    }
}
