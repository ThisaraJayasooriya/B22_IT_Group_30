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
}
