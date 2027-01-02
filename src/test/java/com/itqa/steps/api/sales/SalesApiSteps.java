package com.itqa.steps.api.sales;

import com.itqa.utils.SalesTestData;
import io.cucumber.java.en.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import static org.junit.jupiter.api.Assertions.*;

public class SalesApiSteps {
    private final SalesTestData data;
    private int salesBefore;
    private long deletedSaleId;
    private List<Map<String, Object>> rows;
    private final List<Response> pages = new ArrayList<>();
    private final Map<String, Response> leapDayResponses = new LinkedHashMap<>();

    public SalesApiSteps(SalesTestData data) { this.data = data; }

    private void submit(Map<String, Object> body) {
        salesBefore = data.totalSales();
        data.lastResponse(data.sales().create(body));
    }

    @Then("the sales API responds with status {int}, success {word} and message {string}")
    public void verifyEnvelope(int status, String success, String message) {
        Response response = data.lastResponse();
        assertEquals(status, response.statusCode(), response.asString());
        assertEquals(Boolean.parseBoolean(success), response.jsonPath().getBoolean("success"));
        assertEquals(message, response.jsonPath().getString("message"));
    }

    @When("I submit an admin sale of {int} of {string}")
    public void submitSale(int quantity, String label) {
        submit(Map.of("plantId", data.plant(label).id(), "quantity", quantity));
    }

    @Then("the created sale of {string} has quantity {int}, unit price {string} and total {string} for the admin")
    public void verifyCreatedSale(String label, int quantity, String unitPrice, String total) {
        JsonPath json = data.lastResponse().jsonPath();
        assertTrue(json.getLong("data.id") > 0, "A sale ID must be returned");
        assertEquals(data.plant(label).id(), json.getLong("data.plantId"));
        assertEquals(quantity, json.getInt("data.quantity"));
        assertEquals(0, new BigDecimal(unitPrice).compareTo(new BigDecimal(json.getString("data.unitPrice"))));
        assertEquals(0, new BigDecimal(total).compareTo(new BigDecimal(json.getString("data.totalPrice"))));
        assertEquals("Admin", json.getString("data.customer"));
        assertEquals("ADMIN", json.getString("data.customerType"));
    }

    @Then("exactly one new sale of {string} is listed")
    public void verifyOneNewSale(String label) {
        assertEquals(salesBefore + 1, data.totalSales());
        List<Map<String, Object>> sales = data.salesOf(label);
        assertEquals(1, sales.size());
        assertEquals(data.lastResponse().jsonPath().getLong("data.id"), SalesTestData.id(sales.get(0)));
    }

    @When("I submit an admin sale of {int} without a plant")
    public void submitWithoutPlant(int quantity) { submit(Map.of("quantity", quantity)); }

    @Then("the sale field {string} has the error {string}")
    public void verifyFieldError(String field, String message) {
        assertEquals(message, data.lastResponse().jsonPath().getString("errors." + field),
                data.lastResponse().asString());
    }

    @Then("the number of sales is unchanged")
    public void verifyNoNewSale() { assertEquals(salesBefore, data.totalSales()); }

    @When("I submit an admin sale with the fractional quantity {double} of {string}")
    public void submitFractionalSale(double quantity, String label) {
        submit(Map.of("plantId", data.plant(label).id(), "quantity", quantity));
    }

    /** The manual case accepts the text in either the field errors or the message. */
    @Then("the sale is rejected with status {int} and error text {string}")
    public void verifyRejection(int status, String text) {
        Response response = data.lastResponse();
        assertEquals(status, response.statusCode(), response.asString());
        assertFalse(response.jsonPath().getBoolean("success"));
        String quantityError = response.jsonPath().getString("errors.quantity");
        assertTrue(text.equals(quantityError) || text.equals(response.jsonPath().getString("message")),
                "Expected '" + text + "' but got " + response.asString());
    }

    @Then("{string} is not offered among the in-stock plants")
    public void verifyNotInStock(String label) {
        Response response = data.adminSupport().inStockPlants();
        assertEquals(200, response.statusCode(), response.asString());
        List<Number> ids = response.jsonPath().getList("data.id");
        assertTrue(ids.stream().noneMatch(id -> id.longValue() == data.plant(label).id()));
    }

    @When("I delete the recorded sale of {string}")
    public void deleteRecordedSale(String label) {
        deletedSaleId = SalesTestData.id(data.recorded(label));
        data.lastResponse(data.sales().delete(deletedSaleId));
    }

    @Then("the deleted sale of {string} is no longer listed")
    public void verifySaleAbsent(String label) {
        assertTrue(data.salesOf(label).stream().noneMatch(sale -> SalesTestData.id(sale) == deletedSaleId));
    }

    @When("I delete the nonexistent sale {int}")
    public void deleteNonexistentSale(int id) {
        assertTrue(data.allSales(Map.of()).stream().noneMatch(sale -> SalesTestData.id(sale) == id),
                "Precondition: sale " + id + " must not exist");
        salesBefore = data.totalSales();
        data.lastResponse(data.sales().delete(id));
    }

    private Set<Long> ids(Collection<Map<String, Object>> sales) {
        return sales.stream().map(SalesTestData::id).collect(Collectors.toSet());
    }

    @When("I search the sales for {string}")
    public void searchSales(String text) {
        data.lastResponse(data.sales().list(Map.of("search", text, "page", 1, "size", 100)));
        rows = data.allSales(Map.of("search", text));
    }

    @Then("all and only the sales matching {string} by plant or customer are returned")
    public void verifySearch(String text) {
        String needle = text.toLowerCase(Locale.ROOT);
        Set<Long> expected = ids(data.allSales(Map.of()).stream()
                .filter(sale -> String.valueOf(sale.get("plantName")).toLowerCase(Locale.ROOT).contains(needle)
                        || String.valueOf(sale.get("customer")).toLowerCase(Locale.ROOT).contains(needle))
                .toList());
        assertEquals(expected, ids(rows));
    }

    @Then("the results include the sale of {string} but not the sale of {string}")
    public void verifyIncludedAndExcluded(String included, String excluded) {
        assertTrue(ids(rows).contains(SalesTestData.id(data.recorded(included))));
        assertFalse(ids(rows).contains(SalesTestData.id(data.recorded(excluded))));
    }

    @When("I filter the sales by customer type {string}")
    public void filterByCustomerType(String type) {
        data.lastResponse(data.sales().list(Map.of("customerType", type, "size", 100)));
        rows = data.allSales(Map.of("customerType", type));
    }

    @Then("every returned sale has customer type {string} and the count matches the full list")
    public void verifyCustomerType(String type) {
        assertTrue(rows.stream().allMatch(sale -> type.equals(sale.get("customerType"))));
        Set<Long> expected = ids(data.allSales(Map.of()).stream()
                .filter(sale -> type.equals(sale.get("customerType"))).toList());
        assertEquals(expected, ids(rows));
        assertEquals(expected.size(), data.lastResponse().jsonPath().getInt("data.totalElements"));
    }

    /** Quantities 1 to 6 are repeated, so several sales share the same total price. */
    @Given("the admin has made {int} sales of {string} with repeated totals")
    public void createManySales(int count, String label) {
        for (int i = 0; i < count; i++) data.sellAsAdmin(label, i % 6 + 1);
    }

    @When("I request pages 1 and 2 of the {string} sales sorted by total price ascending")
    public void requestSortedPages(String label) {
        for (int page = 1; page <= 2; page++) {
            pages.add(data.sales().list(Map.of("search", data.plant(label).name(), "size", 10,
                    "sortBy", "totalPrice", "sortDir", "asc", "page", page)));
        }
    }

    @Then("the pages hold {int} and {int} of {int} sales")
    public void verifyPageSizes(int first, int second, int total) {
        int[] sizes = {first, second};
        for (int i = 0; i < 2; i++) {
            Response response = pages.get(i);
            assertEquals(200, response.statusCode(), response.asString());
            assertTrue(response.jsonPath().getBoolean("success"));
            assertEquals("Sales retrieved successfully", response.jsonPath().getString("message"));
            assertEquals(total, response.jsonPath().getInt("data.totalElements"));
            assertEquals(2, response.jsonPath().getInt("data.totalPages"));
            assertEquals(sizes[i], response.jsonPath().getList("data.content").size());
        }
    }

    @Then("the sales are ordered by total price and then ID without duplicates")
    public void verifyOrder() {
        List<Map<String, Object>> actual = new ArrayList<>();
        pages.forEach(page -> actual.addAll(page.jsonPath().getList("data.content")));
        List<Map<String, Object>> expected = new ArrayList<>(actual);
        expected.sort(Comparator.comparing((Map<String, Object> sale) -> SalesTestData.amount(sale.get("totalPrice")))
                .thenComparing(SalesTestData::id));
        assertEquals(expected.stream().map(SalesTestData::id).toList(),
                actual.stream().map(SalesTestData::id).toList());
        assertEquals(actual.size(), ids(actual).size(), "Duplicate sale IDs across pages");
    }

    @When("I filter the sales by each date range in {string}")
    public void filterByDateRanges(String resource) throws java.io.IOException {
        try (var stream = getClass().getResourceAsStream("/data/" + resource)) {
            assertNotNull(stream, "Missing test data " + resource);
            String csv = new String(stream.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            csv.lines().skip(1).filter(line -> !line.isBlank()).forEach(line -> {
                String[] range = line.split(",", -1);
                Map<String, Object> query = new LinkedHashMap<>();
                if (!range[0].isBlank()) query.put("soldFrom", range[0].trim());
                if (!range[1].isBlank()) query.put("soldTo", range[1].trim());
                leapDayResponses.put(query.toString(), data.sales().list(query));
            });
        }
    }

    @Then("every date range is accepted with status 200")
    public void verifyDateRangesAccepted() {
        assertFalse(leapDayResponses.isEmpty());
        assertAll(leapDayResponses.entrySet().stream().map(entry -> () -> {
            Response response = entry.getValue();
            assertEquals(200, response.statusCode(), entry.getKey() + " -> " + response.asString());
            assertTrue(response.jsonPath().getBoolean("success"));
            assertEquals("Sales retrieved successfully", response.jsonPath().getString("message"));
        }));
    }
}
