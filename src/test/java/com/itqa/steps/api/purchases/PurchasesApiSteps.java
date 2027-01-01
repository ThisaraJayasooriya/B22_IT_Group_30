package com.itqa.steps.api.purchases;

import com.itqa.utils.SalesTestData;
import io.cucumber.java.en.*;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class PurchasesApiSteps {
    private static final Map<String, Object> FIRST_PAGE = Map.of("page", 1, "size", 100);
    private final SalesTestData data;
    private Response clientHistory;
    private Response secondClientHistory;

    public PurchasesApiSteps(SalesTestData data) { this.data = data; }

    private List<Map<String, Object>> verifiedRows(Response response) {
        assertEquals(200, response.statusCode(), response.asString());
        assertTrue(response.jsonPath().getBoolean("success"));
        assertEquals("Purchases retrieved successfully", response.jsonPath().getString("message"));
        return response.jsonPath().getList("data.content");
    }

    private Optional<Map<String, Object>> find(List<Map<String, Object>> rows, String label) {
        long id = SalesTestData.id(data.recorded(label));
        return rows.stream().filter(row -> SalesTestData.id(row) == id).findFirst();
    }

    @When("the client and {string} each request their purchase history")
    public void requestBothHistories(String prefix) {
        clientHistory = data.purchases().list(FIRST_PAGE);
        secondClientHistory = data.purchasesOf(data.client(prefix)).list(FIRST_PAGE);
    }

    @Then("the client sees the purchase of {string} but not of {string} or {string}")
    public void verifyClientHistory(String own, String other, String adminSale) {
        List<Map<String, Object>> rows = verifiedRows(clientHistory);
        assertTrue(find(rows, own).isPresent());
        assertTrue(rows.stream().noneMatch(row -> data.plant(other).name().equals(row.get("plantName"))),
                "The history contains another client's purchase of " + data.plant(other).name());
        assertTrue(rows.stream().noneMatch(row -> data.plant(adminSale).name().equals(row.get("plantName"))),
                "The history contains the admin sale of " + data.plant(adminSale).name());
    }

    @Then("the second client sees only the purchase of {string}")
    public void verifySecondClientHistory(String own) {
        List<Map<String, Object>> rows = verifiedRows(secondClientHistory);
        assertEquals(1, rows.size(), "Only the second client's single purchase may be listed");
        assertTrue(find(rows, own).isPresent());
    }
}
