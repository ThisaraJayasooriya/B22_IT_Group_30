package com.itqa.steps.api.plants;

import com.itqa.api.PlantApi;
import com.itqa.utils.M02TestDataSupport;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.function.Executable;
import static com.itqa.utils.M02TestDataSupport.json;
import static com.itqa.utils.M02TestDataSupport.plantBody;
import static org.junit.jupiter.api.Assertions.*;

public class PlantApiSteps {
    private final M02TestDataSupport data;
    private Scenario scenario;
    private Response response;
    private String submittedName;
    private long saleId;

    public PlantApiSteps(M02TestDataSupport data) {
        this.data = data;
    }

    @Before("@m02")
    public void rememberScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    @After("@m02")
    public void attachEvidenceAndCleanUp() {
        if (scenario.isFailed() && response != null) {
            scenario.attach("HTTP " + response.statusCode() + "\n" + response.asString(),
                    "text/plain", "Last Admin plant API response");
        }
        data.cleanup();
    }

    @When("I submit an admin plant via API named {string} in {string} with price {word} and quantity {word}")
    public void submitPlant(String name, String category, String price, String quantity) {
        submit(data.unique(name), data.categoryId(category), price, quantity);
    }

    @Then("the admin plant API should respond {int} with message {string}")
    public void verifyStatusAndMessage(int status, String message) {
        JsonPath body = json(response);
        assertAll(response.asString(),
                () -> assertEquals(status, response.statusCode(), "HTTP status"),
                () -> assertEquals(status < 400, body.getBoolean("success"), "success"),
                () -> assertEquals(message, body.getString("message"), "message"));
    }

    @Then("the returned admin plant should be:")
    public void verifyReturnedPlant(DataTable table) {
        Map<String, String> expected = table.asMaps().get(0);
        JsonPath body = json(response);
        assertNotNull(body.get("data.id"), "data.id in " + response.asString());
        assertEquals(data.categoryId(expected.get("category")), body.getLong("data.categoryId"), "categoryId");
        assertEquals(
                List.of(data.unique(expected.get("name")), expected.get("category"), expected.get("parentCategory"),
                        expected.get("price"), expected.get("quantity"), expected.get("lowStock")),
                List.of(body.getString("data.name"), body.getString("data.categoryName"),
                        body.getString("data.parentCategoryName"), body.getString("data.price"),
                        body.getString("data.quantity"), body.getString("data.lowStock")));
    }

    @Then("retrieving that admin plant by ID should return the same data")
    public void verifyPersistedPlant() {
        Map<String, Object> returned = json(response).getMap("data");
        Response saved = data.plants().getById(((Number) returned.get("id")).longValue());
        assertEquals(200, saved.statusCode(), saved.asString());
        assertEquals(returned, json(saved).getMap("data"));
    }

    private void submit(String name, Object categoryId, String price, String quantity) {
        submittedName = name;
        Map<String, Object> body = plantBody(name, 0, jsonValue(price), jsonValue(quantity));
        body.put("categoryId", categoryId);
        response = data.plants().create(body);
        data.trackIfCreated(response);
    }

    /** Reads a value as written in JSON: a quoted value is text, anything else keeps its exact digits. */
    private static Object jsonValue(String token) {
        return token.startsWith("\"") ? token.substring(1, token.length() - 1) : new BigDecimal(token);
    }

    @When("I submit an admin plant via API with a {int} character name, price {word} and quantity {word}")
    public void submitPlantWithNameLength(int length, String price, String quantity) {
        submit(data.uniqueNameOfLength(length), data.categoryId("Succulent"), price, quantity);
    }

    @Then("the saved admin plant should keep the submitted name with price {string}, quantity {int} and lowStock {word}")
    public void verifySavedBoundaryPlant(String price, int quantity, String lowStock) {
        Response saved = data.plants().getById(json(response).getLong("data.id"));
        assertEquals(json(response).getMap("data"), json(saved).getMap("data"));
        assertPlant(saved, submittedName, "Succulent", price, quantity);
        assertEquals(lowStock, json(saved).getString("data.lowStock"), "lowStock");
    }

    private static void assertPlant(Response actual, String name, String category, String price, int quantity) {
        JsonPath body = json(actual);
        assertEquals(200, actual.statusCode(), actual.asString());
        assertEquals(List.of(name, category, price, quantity),
                List.of(body.getString("data.name"), body.getString("data.categoryName"),
                        body.getString("data.price"), body.getInt("data.quantity")));
    }

    @Given("an admin plant {string} exists in {string} with price {string} and quantity {int}")
    public void plantExists(String name, String category, String price, int quantity) {
        data.createPlant(name, category, price, quantity);
    }

    @When("I update admin plant {string} via API to name {string}, category {string}, price {word} and quantity {word}")
    public void updatePlant(String plant, String name, String category, String price, String quantity) {
        response = data.plants().update(data.plantId(plant),
                plantBody(data.unique(name), data.categoryId(category), jsonValue(price), jsonValue(quantity)));
    }

    @When("I delete admin plant {string} via API")
    public void deletePlant(String name) {
        response = data.plants().delete(data.plantId(name));
    }

    @When("I retrieve admin plant {string} via API")
    public void retrievePlant(String name) {
        response = data.plants().getById(data.plantId(name));
    }

    @Then("the admin plant API response should have no data")
    public void verifyNoData() {
        assertFalse(json(response).getMap("").containsKey("data"), response.asString());
    }

    /** "search" values are made unique to the scenario; "category" is a category name. */
    @When("I list admin plants via API with:")
    public void listPlants(Map<String, String> parameters) {
        Map<String, Object> query = new HashMap<>(parameters);
        query.computeIfPresent("search", (key, value) -> data.unique((String) value));
        if (query.containsKey("category")) query.put("categoryId", data.categoryId((String) query.remove("category")));
        response = data.plants().list(query);
    }

    @Then("the admin plant API list should be empty")
    public void verifyEmptyList() {
        verifyStatusAndMessage(200, "Plants retrieved successfully");
        assertEquals(List.of(), json(response).getList("data.content"));
        assertEquals(0, json(response).getInt("data.totalElements"));
    }

    @When("I sell {int} unit of admin plant {string} via API")
    public void sellPlant(int quantity, String name) {
        Response sale = data.sell(data.plantId(name), quantity);
        assertEquals(201, sale.statusCode(), sale.asString());
        saleId = json(sale).getLong("data.id");
    }

    @When("I delete that plant sale via API")
    public void deleteSale() {
        Response deleted = data.deleteSale(saleId);
        assertEquals(200, deleted.statusCode(), deleted.asString());
    }

    @Then("admin plant {string} should still exist with quantity {int}")
    public void verifyStock(String name, int quantity) {
        Response saved = data.plants().getById(data.plantId(name));
        assertEquals(200, saved.statusCode(), saved.asString());
        assertEquals(quantity, json(saved).getInt("data.quantity"));
    }

    @Given("admin plant ID {long} does not exist")
    public void plantIdIsMissing(long id) {
        assertEquals(404, data.plants().getById(id).statusCode(), "Precondition: plant " + id + " must not exist");
    }

    @Then("GET, PUT and DELETE for admin plant ID {long} should each respond {int} with {string} and no data")
    public void verifyMissingPlant(long id, int status, String message) {
        PlantApi plants = data.plants();
        var body = plantBody(data.unique("QA Ghost Plant"), data.categoryId("Herbs"), new BigDecimal("20.00"), 3);
        for (Response result : List.of(plants.getById(id), plants.update(id, body), plants.delete(id))) {
            response = result;
            verifyStatusAndMessage(status, message);
            verifyNoData();
        }
    }

    @Then("no admin plant named {string} should exist")
    public void verifyPlantMissing(String name) {
        assertFalse(data.wasSaved(data.unique(name)), name + " was created");
    }

    @When("I submit an empty admin plant via API")
    public void submitEmptyPlant() {
        response = data.plants().create(Map.of());
        data.trackIfCreated(response);
    }

    /** For names that must be sent exactly as documented because they are invalid. */
    @When("I submit an admin plant via API with the exact name {string}")
    public void submitExactName(String name) {
        submitExactName(name, "10", "1");
    }

    @Then("the admin plant API errors should be exactly:")
    public void verifyErrors(Map<String, String> expected) {
        assertEquals(expected, json(response).getMap("errors"), response.asString());
    }

    @Then("the submitted admin plant should not be saved")
    public void verifyNotSaved() {
        assertFalse(data.wasSaved(submittedName.strip()), "'" + submittedName + "' was saved");
    }

    private void submitExactName(String name, String price, String quantity) {
        data.requireAbsent(name);
        submit(name, data.categoryId("Succulent"), price, quantity);
    }

    @When("I submit an admin plant via API with the exact name {string}, price {word} and quantity {word}")
    public void submitSeveralInvalidFields(String name, String price, String quantity) {
        submitExactName(name, price, quantity);
    }

    /** The category is a main category name, a number or a quoted text value. */
    @When("I submit an admin plant via API named {string} with category ID {word}, price {word} and quantity {word}")
    public void submitPlantWithCategory(String name, String category, String price, String quantity) {
        Object categoryId = Character.isLetter(category.charAt(0)) ? data.categoryId(category) : jsonValue(category);
        submit(data.unique(name), categoryId, price, quantity);
    }

    @Given("the M2 seed plants exist")
    public void seedPlantsExist() {
        data.createSeedPlants();
    }

    @Then("admin plant {string} should be saved as {string} in {string} with price {string} and quantity {int}")
    public void verifySavedPlant(String plant, String name, String category, String price, int quantity) {
        assertPlant(data.plants().getById(data.plantId(plant)), data.unique(name), category, price, quantity);
    }

    @Then("there should be exactly {int} M2 seed plants")
    public void verifySeedCount(int count) {
        Response seeds = data.plants().list(Map.of("search", data.unique("M2-")));
        assertEquals(count, json(seeds).getInt("data.totalElements"), seeds.asString());
    }

    @Then("the admin plant API should list in order:")
    public void verifyNamesInOrder(List<String> names) {
        verifyStatusAndMessage(200, "Plants retrieved successfully");
        assertEquals(names.stream().map(data::unique).toList(), json(response).getList("data.content.name"));
        assertEquals(names.size(), json(response).getInt("data.totalElements"), "totalElements");
    }

    /** Other plants may contain the character too, so check every match and then only this scenario's seeds. */
    @Then("searching admin plants via API for the character {string} should match it literally and include only {string}")
    public void verifyLiteralSearch(String character, String seedName) {
        response = data.plants().list(Map.of("search", character, "size", 100));
        verifyStatusAndMessage(200, "Plants retrieved successfully");
        List<String> names = json(response).getList("data.content.name");
        assertTrue(names.stream().allMatch(name -> name.contains(character)), "Not a literal match: " + names);
        assertEquals(seedName.isEmpty() ? List.of() : List.of(data.unique(seedName)),
                names.stream().filter(name -> name.startsWith(data.unique("M2-"))).toList());
    }

    @Then("the admin plant page details should be:")
    public void verifyPageDetails(DataTable table) {
        Map<String, Object> page = json(response).getMap("data");
        table.asMaps().get(0).forEach((field, expected) -> {
            Object actual = field.equals("returned") ? ((List<?>) page.get("content")).size() : page.get(field);
            assertEquals(expected, String.valueOf(actual), field);
        });
    }

    @Then("the admin plant API should list these prices in order:")
    public void verifyPricesInOrder(List<List<String>> plants) {
        assertColumns(plants, "price");
    }

    private void assertColumns(List<List<String>> expected, String... fields) {
        List<List<String>> actual = new ArrayList<>();
        for (Map<String, Object> plant : json(response).<Map<String, Object>>getList("data.content")) {
            List<String> row = new ArrayList<>(List.of(String.valueOf(plant.get("name"))));
            for (String field : fields) row.add(String.valueOf(plant.get(field)));
            actual.add(row);
        }
        List<List<String>> tagged = expected.stream().map(row -> {
            List<String> copy = new ArrayList<>(row);
            copy.set(0, data.unique(row.get(0)));
            return copy;
        }).toList();
        assertEquals(tagged, actual);
    }

    @Then("the M2 seed plants should be paged via API with size {int} as:")
    public void verifySeedPages(int size, DataTable table) {
        List<Executable> checks = new ArrayList<>();
        for (Map<String, String> expected : table.asMaps()) {
            response = data.plants().list(
                    Map.of("search", data.unique("M2-"), "page", expected.get("page"), "size", size));
            Response pageResponse = response;
            JsonPath page = json(pageResponse);
            String label = "page " + expected.get("page") + " ";
            List<String> names = expected.get("names") == null ? List.of()
                    : Arrays.stream(expected.get("names").split(", ")).map(data::unique).toList();
            checks.add(() -> assertEquals(200, pageResponse.statusCode(), label + "HTTP status"));
            checks.add(() -> assertEquals(names, page.getList("data.content.name"), label + "plants"));
            checks.add(() -> assertEquals(8, page.getInt("data.totalElements"), label + "totalElements"));
            checks.add(() -> assertEquals(size, page.getInt("data.size"), label + "size"));
            for (String field : List.of("page", "totalPages", "first", "last")) {
                if (expected.get(field) != null) {
                    checks.add(() -> assertEquals(expected.get(field), page.getString("data." + field), label + field));
                }
            }
        }
        assertAll(checks);
    }

    @Then("the admin plant API should list this stock in order:")
    public void verifyStockInOrder(List<List<String>> plants) {
        assertColumns(plants, "quantity", "lowStock");
    }

    @Given("{int} controlled paging plants exist")
    public void pagingPlantsExist(int count) {
        IntStream.rangeClosed(1, count).forEach(number ->
                data.createPlant(pagingPlant(number), "Herbs", "10.00", 10));
    }

    private static String pagingPlant(int number) {
        return "M2-Page %02d".formatted(number);
    }

    @Then("paging through the controlled plants via API with size {word} should list every plant exactly once")
    public void verifyEveryPlantListedOnce(String size) {
        Map<String, Object> query = new HashMap<>(Map.of("search", data.unique("M2-Page")));
        if (!size.equals("default")) query.put("size", size);
        List<String> listed = new ArrayList<>();
        int totalPages = 1;
        for (int page = 1; page <= totalPages; page++) {
            query.put("page", page);
            response = data.plants().list(query);
            verifyStatusAndMessage(200, "Plants retrieved successfully");
            totalPages = json(response).getInt("data.totalPages");
            listed.addAll(json(response).getList("data.content.name"));
        }
        int total = json(response).getInt("data.totalElements");
        List<String> expected = IntStream.rangeClosed(1, 23).mapToObj(n -> data.unique(pagingPlant(n))).toList();
        assertEquals(expected.size(), total, "totalElements");
        assertEquals(expected, listed, "Plants reached by paging");
    }

    @Then("every admin plant endpoint called on {string} by a {word} should respond {int} with {string}")
    public void verifyEndpointsProtected(String plant, String caller, int status, String message) {
        PlantApi plants = new PlantApi(caller.equals("guest") ? data.guestSpec() : data.clientSpec());
        long id = data.plantId(plant);
        var body = plantBody(data.unique("QA Not Allowed"), data.categoryId("Herbs"), new BigDecimal("1.00"), 1);
        for (Response result : List.of(plants.list(Map.of()), plants.getById(id), plants.create(body),
                plants.update(id, body), plants.delete(id))) {
            response = result;
            data.trackIfCreated(result);
            verifyStatusAndMessage(status, message);
        }
    }
}
