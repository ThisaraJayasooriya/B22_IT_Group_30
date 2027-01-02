package com.itqa.steps.api.purchases;

import com.itqa.api.ClientPurchasesApi;
import com.itqa.utils.PlantTestData;
import com.itqa.utils.PlantTestData.ControlledClient;
import com.itqa.utils.PlantTestData.PurchaseIsolationData;
import io.cucumber.java.en.*;
import io.restassured.response.Response;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class PurchaseIsolationApiSteps {

    private final ClientPurchasesApi purchasesApi = new ClientPurchasesApi();

    private PurchaseIsolationData isolationData;
    private ControlledClient activeClient;
    private Response response;

    @Given("the controlled test client {string} is authenticated")
    public void authenticateControlledClient(String clientAlias) {
        isolationData = PlantTestData.preparePurchaseIsolationData();
        activeClient = isolationData.client(clientAlias);
        assertNotNull(activeClient.token(), "Expected valid JWT token for " + clientAlias);
    }

    @When("the client requests their purchase history")
    public void requestClientPurchaseHistory() {
        response = purchasesApi.getPurchases(activeClient.token(), Map.of("size", 100));
    }

    @Then("the purchase response status should be {int}")
    public void verifyPurchaseResponseStatus(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode());
        if (expectedStatus == 200) {
            assertTrue(response.jsonPath().getBoolean("success"));
        }
    }

    @Then("the purchase count should be {int}")
    public void verifyPurchaseCount(int expectedCount) {
        List<Long> returnedIds = extractReturnedPurchaseIds();
        Set<Long> expectedIds = isolationData.expectedPurchaseIdsFor(activeClient.alias());
        Set<Long> leakedAdminIds = returnedIds.stream()
                .filter(isolationData.adminSaleIds()::contains)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        assertAll(
                () -> assertEquals(
                        expectedCount,
                        returnedIds.size(),
                        () -> "Purchase content size mismatch for " + activeClient.alias()
                                + " (" + activeClient.username() + "): expected own purchase IDs "
                                + expectedIds + " (count=" + expectedCount + "), but API returned IDs "
                                + returnedIds + " (leaked admin sale IDs=" + leakedAdminIds + ")"
                ),
                () -> assertEquals(
                        expectedCount,
                        response.jsonPath().getInt("data.totalElements"),
                        () -> "totalElements mismatch for " + activeClient.alias()
                                + ": expected " + expectedCount + " but returned IDs were " + returnedIds
                )
        );
    }

    @Then("only purchases belonging to {string} should be returned")
    public void verifyOnlyOwnPurchasesReturned(String clientAlias) {
        Set<Long> expectedOwnIds = isolationData.expectedPurchaseIdsFor(clientAlias);
        Set<Long> actualIds = new LinkedHashSet<>(extractReturnedPurchaseIds());

        assertEquals(
                expectedOwnIds,
                actualIds,
                () -> "Expected only purchase IDs " + expectedOwnIds
                        + " belonging to " + clientAlias + ", but received " + actualIds
        );
    }

    @Then("admin sales should be excluded")
    public void verifyAdminSalesExcluded() {
        Set<Long> adminIds = isolationData.adminSaleIds();
        assertFalse(adminIds.isEmpty(), "Precondition check: expected at least one Admin sale in database");

        List<Long> returnedIds = extractReturnedPurchaseIds();
        assertTrue(
                Collections.disjoint(returnedIds, adminIds),
                () -> "Admin sale IDs " + adminIds + " must be excluded from client purchase history, "
                        + "but returned IDs were " + returnedIds
        );
    }

    private List<Long> extractReturnedPurchaseIds() {
        List<Long> ids = response.jsonPath().getList("data.content.id", Long.class);
        return ids != null ? ids : List.of();
    }
}
