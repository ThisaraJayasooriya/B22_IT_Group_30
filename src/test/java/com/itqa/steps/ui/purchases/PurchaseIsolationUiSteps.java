package com.itqa.steps.ui.purchases;

import com.itqa.pages.ClientLoginPage;
import com.itqa.pages.MyPurchasesPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.PlantTestData;
import com.itqa.utils.PlantTestData.ControlledClient;
import com.itqa.utils.PlantTestData.PurchaseIsolationData;
import io.cucumber.java.en.*;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PurchaseIsolationUiSteps {

    private static final String EXPECTED_EMPTY_MESSAGE = "You have not made any purchases yet.";

    private final BrowserManager session;
    private PurchaseIsolationData isolationData;
    private ControlledClient activeClient;
    private MyPurchasesPage purchasesPage;

    public PurchaseIsolationUiSteps(BrowserManager session) {
        this.session = session;
    }

    @Given("I sign in as the controlled client {string}")
    public void signInAsControlledClient(String clientAlias) {
        isolationData = PlantTestData.preparePurchaseIsolationData();
        activeClient = isolationData.client(clientAlias);

        ClientLoginPage loginPage = new ClientLoginPage(session.page());
        loginPage.open();
        loginPage.loginAndWaitForCatalog(activeClient.username(), activeClient.password());
    }

    @When("I open the My Purchases page")
    public void openMyPurchasesPage() {
        purchasesPage = new MyPurchasesPage(session.page());
        purchasesPage.openMyPurchases();
    }

    @Then("I should see {int} purchase records")
    public void verifyDisplayedPurchaseRecordCount(int expectedCount) {
        List<Long> displayedIds = purchasesPage.getDisplayedPurchaseIds();
        List<String> displayedPlants = purchasesPage.getDisplayedPlantNames();
        Set<Long> expectedIds = isolationData.expectedPurchaseIdsFor(activeClient.alias());

        assertEquals(
                expectedCount,
                displayedIds.size(),
                () -> "My Purchases record count mismatch for " + activeClient.alias()
                        + " (" + activeClient.username() + "): expected own purchase IDs "
                        + expectedIds + " (count=" + expectedCount + "), but UI displayed IDs "
                        + displayedIds + " (plants=" + displayedPlants + ")"
        );
    }

    @Then("all displayed purchases should belong to {string}")
    public void verifyAllDisplayedPurchasesBelongToClient(String clientAlias) {
        Set<Long> expectedOwnIds = isolationData.expectedPurchaseIdsFor(clientAlias);
        Set<Long> displayedIds = new LinkedHashSet<>(purchasesPage.getDisplayedPurchaseIds());

        assertEquals(
                expectedOwnIds,
                displayedIds,
                () -> "Expected My Purchases UI to show only IDs " + expectedOwnIds
                        + " for " + clientAlias + ", but displayed IDs were " + displayedIds
        );
    }

    @Then("no admin sales should be displayed")
    public void verifyNoAdminSalesDisplayed() {
        Set<Long> adminIds = isolationData.adminSaleIds();
        assertFalse(adminIds.isEmpty(), "Precondition check: expected at least one Admin sale in database");

        List<Long> displayedIds = purchasesPage.getDisplayedPurchaseIds();
        assertTrue(
                Collections.disjoint(displayedIds, adminIds),
                () -> "Admin sale IDs " + adminIds + " should not appear in My Purchases UI, "
                        + "but displayed IDs were " + displayedIds
        );
    }

    @Then("the empty purchase message should be displayed")
    public void verifyEmptyPurchaseMessageDisplayed() {
        List<Long> displayedIds = purchasesPage.getDisplayedPurchaseIds();
        assertTrue(
                purchasesPage.isEmptyMessageDisplayed(),
                () -> "Expected empty-state message <" + EXPECTED_EMPTY_MESSAGE
                        + "> for " + activeClient.alias() + " (" + activeClient.username()
                        + "), but My Purchases UI displayed " + displayedIds.size()
                        + " leaked purchase record(s) with IDs " + displayedIds
        );
        assertEquals(EXPECTED_EMPTY_MESSAGE, purchasesPage.getEmptyMessageText());
    }

    @Then("no purchase records should be displayed")
    public void verifyNoPurchaseRecordsDisplayed() {
        List<Long> displayedIds = purchasesPage.getDisplayedPurchaseIds();
        assertEquals(
                0,
                displayedIds.size(),
                () -> "Expected 0 purchase rows for " + activeClient.alias()
                        + ", but displayed IDs were " + displayedIds
        );
    }
}
