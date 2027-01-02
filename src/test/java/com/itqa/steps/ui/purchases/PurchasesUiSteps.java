package com.itqa.steps.ui.purchases;

import com.itqa.pages.ClientLoginPage;
import com.itqa.pages.PurchasesPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.SalesTestData;
import io.cucumber.java.en.*;
import java.time.Instant;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class PurchasesUiSteps {
    private final BrowserManager session;
    private final SalesTestData data;

    public PurchasesUiSteps(BrowserManager session, SalesTestData data) {
        this.session = session;
        this.data = data;
    }

    private PurchasesPage purchases() { return new PurchasesPage(session.page()); }

    private PurchasesPage.Row row(String label) {
        long id = SalesTestData.id(data.recorded(label));
        return purchases().rows().stream().filter(row -> row.id() == id).findFirst()
                .orElseThrow(() -> new AssertionError("The purchase of " + label + " is not displayed"));
    }

    @When("I open My Purchases")
    public void openPurchases() { purchases().open(); }

    @Then("the purchases table has the columns")
    public void verifyColumns(List<String> expected) { assertEquals(expected, purchases().headings()); }

    @Then("my purchase of {string} shows quantity {string}, unit price {string} and total {string}")
    public void verifyPurchase(String label, String quantity, String unitPrice, String total) {
        PurchasesPage.Row row = row(label);
        assertEquals(data.plant(label).name(), row.plant());
        assertEquals(quantity, row.quantity());
        assertEquals(unitPrice, row.unitPrice());
        assertEquals(total, row.total());
    }

    @Then("my purchases are shown newest first")
    public void verifyNewestFirst() {
        List<Instant> dates = purchases().rows().stream().map(row -> Instant.parse(row.purchasedAtUtc())).toList();
        assertEquals(dates.stream().sorted(Comparator.reverseOrder()).toList(), dates);
    }

    @Then("the purchase of {string} by the other client is not shown")
    public void verifyOtherClientHidden(String label) {
        assertTrue(purchases().rows().stream().noneMatch(row -> row.plant().equals(data.plant(label).name())),
                "My Purchases shows another client's purchase of " + data.plant(label).name());
    }

    @Then("my purchases offer no edit or cancel action")
    public void verifyReadOnly() { assertEquals(0, purchases().rowControlCount()); }

    @Then("my purchase of {string} shows a purchase date")
    public void verifyPurchaseDatePresent(String label) {
        String date = row(label).purchaseDate();
        assertTrue(date.matches("\\d{2} [A-Z][a-z]{2,3} \\d{4}, \\d{2}:\\d{2}"), date);
    }

    @Given("I am logged in as the new client {string}")
    public void loginAsNewClient(String prefix) {
        SalesTestData.TestClient client = data.registerClient(prefix);
        ClientLoginPage login = new ClientLoginPage(session.page());
        login.open();
        login.loginAndWaitForCatalog(client.username(), client.password());
    }

    @Then("My Purchases shows {string} and no purchase rows")
    public void verifyEmpty(String message) {
        assertEquals(List.of(), purchases().rows(), "A client without purchases must see no rows");
        assertEquals(message, purchases().emptyText());
    }

    @Then("My Purchases lists {string} but not {string}")
    public void verifyRemaining(String kept, String removed) {
        row(kept);
        assertTrue(purchases().rows().stream().noneMatch(row -> row.plant().equals(data.plant(removed).name())));
    }

    @Then("the purchase date of {string} is shown in Sri Lanka time")
    public void verifyPurchaseDate(String label) {
        String purchasedAt = String.valueOf(data.recorded(label).get("purchaseDate"));
        assertEquals(SalesTestData.storeDateTime(purchasedAt), row(label).purchaseDate(),
                "Purchase date for UTC instant " + purchasedAt);
    }
}
