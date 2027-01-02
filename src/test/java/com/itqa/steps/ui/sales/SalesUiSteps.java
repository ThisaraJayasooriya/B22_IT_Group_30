package com.itqa.steps.ui.sales;

import com.itqa.pages.SalesPage;
import com.itqa.pages.SellPlantPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.SalesTestData;
import io.cucumber.java.en.*;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class SalesUiSteps {
    private final BrowserManager session;
    private final SalesTestData data;
    private List<Long> firstPageIds;

    public SalesUiSteps(BrowserManager session, SalesTestData data) {
        this.session = session;
        this.data = data;
    }

    private SalesPage sales() { return new SalesPage(session.page()); }

    private SalesPage.Row row(String label) {
        long id = SalesTestData.id(data.recorded(label));
        return sales().rows().stream().filter(row -> row.id() == id).findFirst()
                .orElseThrow(() -> new AssertionError("The sale of " + label + " is not displayed"));
    }

    @When("I open the sales list")
    public void openSales() { sales().open(); }

    @Then("the sales table has the columns")
    public void verifyColumns(List<String> expected) { assertEquals(expected, sales().headings()); }

    @Then("the sales are shown newest first")
    public void verifyNewestFirst() {
        List<java.time.Instant> dates = sales().rows().stream()
                .map(row -> java.time.Instant.parse(row.soldAtUtc())).toList();
        assertEquals(dates.stream().sorted(Comparator.reverseOrder()).toList(), dates);
    }

    @When("I search the sales list for this scenario's plants")
    public void searchScenarioPlants() { sales().searchFor(data.suffix()); }

    @Then("the sale of {string} is listed before the sale of {string}")
    public void verifyRowOrder(String first, String second) {
        List<Long> ids = sales().rows().stream().map(SalesPage.Row::id).toList();
        assertEquals(List.of(SalesTestData.id(data.recorded(first)), SalesTestData.id(data.recorded(second))), ids);
    }

    @Then("the sale of {string} shows quantity {string}, total {string} and the admin as customer")
    public void verifyAdminRow(String label, String quantity, String total) {
        verifyRow(label, quantity, total, "Admin");
    }

    @Then("the sale of {string} shows quantity {string}, total {string} and the client as customer")
    public void verifyClientRow(String label, String quantity, String total) {
        verifyRow(label, quantity, total, data.clientUsername());
    }

    private void verifyRow(String label, String quantity, String total, String customer) {
        SalesPage.Row row = row(label);
        assertEquals(data.plant(label).name(), row.plant());
        assertEquals(quantity, row.quantity());
        assertEquals(total, row.total());
        assertEquals(customer, row.customer());
        assertEquals(SalesTestData.storeDateTime(row.soldAtUtc()), row.soldDate());
    }

    /** Alternates the letter case, e.g. "user" becomes "UsEr". */
    private String mixedCaseUsername() {
        StringBuilder text = new StringBuilder();
        String name = data.clientUsername();
        for (int i = 0; i < name.length(); i++) {
            text.append(i % 2 == 0 ? Character.toUpperCase(name.charAt(i)) : Character.toLowerCase(name.charAt(i)));
        }
        return text.toString();
    }

    @When("I search the sales list for the client username in mixed case")
    public void searchByCustomer() { sales().searchFor(mixedCaseUsername()); }

    @Then("only sales matching the client username are shown")
    public void verifyCustomerSearch() {
        String needle = data.clientUsername().toLowerCase(Locale.ROOT);
        List<SalesPage.Row> rows = sales().rows();
        assertFalse(rows.isEmpty());
        assertTrue(rows.stream().allMatch(row -> row.customer().toLowerCase(Locale.ROOT).contains(needle)
                || row.plant().toLowerCase(Locale.ROOT).contains(needle)), rows.toString());
    }

    @Then("the sales list shows {string} but not {string}")
    public void verifyShownAndHidden(String shown, String hidden) {
        List<String> plants = sales().rows().stream().map(SalesPage.Row::plant).toList();
        assertTrue(plants.contains(data.plant(shown).name()), plants.toString());
        assertFalse(plants.contains(data.plant(hidden).name()), plants.toString());
    }

    private LocalDate soldDay(String label) {
        return SalesTestData.storeTime(String.valueOf(data.recorded(label).get("soldDate"))).toLocalDate();
    }

    @When("I filter the sales list from {int} to {int} days after the sale of {string}")
    public void filterRelativeToSale(int from, int to, String label) {
        LocalDate day = soldDay(label);
        sales().filterBySoldDate(day.plusDays(from).toString(), day.plusDays(to).toString());
    }

    @Then("the sale of {string} is shown and every sale is from the same day")
    public void verifySameDay(String label) {
        row(label);
        assertTrue(sales().rows().stream().allMatch(
                row -> SalesTestData.storeTime(row.soldAtUtc()).toLocalDate().equals(soldDay(label))));
    }

    @Then("the sale of {string} is not shown")
    public void verifyNotShown(String label) {
        long id = SalesTestData.id(data.recorded(label));
        assertTrue(sales().rows().stream().noneMatch(row -> row.id() == id));
        assertFalse(sales().hasAlert(), sales().alertText());
    }

    @Then("the first sales page shows {int} rows")
    public void verifyFirstPage(int count) {
        firstPageIds = sales().rows().stream().map(SalesPage.Row::id).toList();
        assertEquals(count, firstPageIds.size());
    }

    @When("I go to sales page {int}")
    public void goToPage(int number) { sales().goToPage(number); }

    @Then("it shows {int} rows that were not on the first page")
    public void verifyNextPage(int count) {
        List<Long> ids = sales().rows().stream().map(SalesPage.Row::id).toList();
        assertEquals(count, ids.size());
        assertTrue(Collections.disjoint(firstPageIds, ids), "A sale appears on both pages");
    }

    @When("I sort the sales list by {string}")
    public void sortBy(String column) { sales().sortBy(column); }

    @Then("the sale totals are listed as")
    public void verifyTotals(List<String> expected) {
        assertEquals(expected, sales().rows().stream().map(SalesPage.Row::total).toList());
    }

    private SellPlantPage sell() { return new SellPlantPage(session.page()); }

    @When("I open the sell plant form")
    public void openSellForm() { sell().open(); }

    @Then("the plant dropdown offers {string} with stock {int}")
    public void verifyOffered(String label, int stock) {
        String expected = data.plant(label).name() + " (Stock: " + stock + ")";
        assertTrue(sell().plantLabels().contains(expected), expected + " not in " + sell().plantLabels());
    }

    @Then("the plant dropdown does not offer {string}")
    public void verifyNotOffered(String label) {
        assertTrue(sell().plantLabels().stream().noneMatch(text -> text.startsWith(data.plant(label).name())));
    }

    @Then("the plant dropdown is sorted by name")
    public void verifyDropdownOrder() {
        List<String> names = sell().plantLabels().stream()
                .map(text -> text.replaceFirst(" \\(Stock: \\d+\\)$", "")).toList();
        assertEquals(names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList(), names);
    }

    @When("I sell {string} of {string}")
    public void sellPlant(String quantity, String label) {
        sell().selectPlant(data.plant(label).id());
        sell().enterQuantity(quantity);
        sell().submit();
    }

    @Then("the sales list opens with the message {string}")
    public void verifyRedirectMessage(String message) {
        sell().waitForSalesList();
        sales().waitUntilLoaded();
        assertEquals(message, sales().alertText());
    }

    @Then("one admin sale of {string} with quantity {string} and total {string} is listed")
    public void verifyNewRow(String label, String quantity, String total) {
        sales().searchFor(data.plant(label).name());
        List<SalesPage.Row> rows = sales().rows();
        assertEquals(1, rows.size());
        assertEquals(quantity, rows.get(0).quantity());
        assertEquals(total, rows.get(0).total());
        assertEquals("Admin", rows.get(0).customer());
    }

    @Then("the sell form stays open with the red quantity error {string}")
    public void verifyQuantityError(String message) {
        assertEquals(message, sell().quantityErrorText());
        assertEquals("/admin/sales/new", sell().path());
        int[] rgb = Arrays.stream(sell().quantityErrorColour().replaceAll("[^0-9,]", "").split(","))
                .limit(3).mapToInt(Integer::parseInt).toArray();
        assertTrue(rgb[0] > 150 && rgb[0] > 2 * rgb[1] && rgb[0] > 2 * rgb[2],
                "Error text is not red: " + Arrays.toString(rgb));
    }

    @Then("no sale of {string} exists")
    public void verifyNoSale(String label) { assertTrue(data.salesOf(label).isEmpty()); }

    @When("I choose to delete the sale of {string}")
    public void chooseDelete(String label) { sales().requestDelete(SalesTestData.id(data.recorded(label))); }

    @Then("a confirmation naming {string} is shown")
    public void verifyConfirmation(String label) {
        String text = sales().confirmationText();
        assertTrue(text.startsWith("Are you sure") && text.contains(data.plant(label).name()), text);
    }

    @When("I confirm the sale deletion")
    public void confirmDelete() { sales().confirmDelete(); }

    @Then("the sales list shows the message {string}")
    public void verifyMessage(String message) { assertEquals(message, sales().alertText()); }

    @Then("the deleted sale of {string} has gone from the list")
    public void verifyDeleted(String label) {
        long id = SalesTestData.id(data.recorded(label));
        assertTrue(sales().rows().stream().noneMatch(row -> row.id() == id));
        assertTrue(data.salesOf(label).isEmpty());
    }

    @When("I cancel the sale deletion")
    public void cancelDelete() { sales().cancelDelete(); }

    @Then("no sales message is shown")
    public void verifyNoMessage() { assertFalse(sales().hasAlert(), sales().alertText()); }

    @Then("the sale of {string} is still listed")
    public void verifyStillListed(String label) { row(label); }

    @When("I filter the sales list from {string} to {string}")
    public void filterByDates(String from, String to) { sales().filterBySoldDate(from, to); }

    @Then("the date filter is accepted and reports no sales found")
    public void verifyNoSalesFound() {
        assertFalse(sales().hasAlert(), "Unexpected alert: " + sales().alertText());
        assertTrue(sales().showsNoSalesFound(), "Table shows: " + sales().tableText());
    }
}
