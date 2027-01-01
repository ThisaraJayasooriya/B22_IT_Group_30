package com.itqa.steps.ui.buyplant;

import com.itqa.api.AuthApi;
import com.itqa.api.BuyPlantApi;
import com.itqa.config.Config;
import com.itqa.pages.BuyPlantPage;
import com.itqa.pages.MyPurchasesPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.Member6Context;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;

public class BuyPlantUiSteps {
    private final BrowserManager session;
    private final Member6Context ctx;
    private final AuthApi authApi;
    private final BuyPlantApi buyPlantApi;
    private BuyPlantPage buyPlantPage;

    public BuyPlantUiSteps(BrowserManager session, Member6Context ctx) {
        this.session = session;
        this.ctx = ctx;
        RequestSpecification spec = new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
        this.authApi = new AuthApi(spec);
        this.buyPlantApi = new BuyPlantApi(spec);
    }

    private String ensureAdminToken() {
        if (ctx.adminToken() == null) {
            ctx.setAdminToken(authApi.adminToken());
        }
        return ctx.adminToken();
    }

    @When("I open the Buy Plant page for the fixture plant")
    public void openBuyPlantPageForFixture() {
        buyPlantPage = new BuyPlantPage(session.page());
        buyPlantPage.open(ctx.plantId());
    }

    @When("I enter purchase quantity {string} on the Buy Plant page")
    public void enterPurchaseQuantity(String qty) {
        buyPlantPage.setQuantity(qty);
    }

    @When("I clear the purchase quantity on the Buy Plant page")
    public void clearPurchaseQuantity() {
        buyPlantPage.clearQuantity();
    }

    @When("I click Confirm Purchase on the Buy Plant page")
    public void clickConfirmPurchase() {
        buyPlantPage.clickConfirm();
    }

    @When("I confirm the purchase and wait for My Purchases")
    public void confirmAndWaitForPurchases() {
        buyPlantPage.clickConfirmAndWaitForPurchases();
    }

    @When("I click Cancel on the Buy Plant page")
    public void clickCancelPurchase() {
        buyPlantPage.clickCancelAndWaitForDetails(ctx.plantId());
    }

    @When("another session sells {int} units of the fixture plant via Admin API")
    public void anotherSessionSellsUnits(int quantity) {
        var resp = buyPlantApi.createAdminSale(ensureAdminToken(), ctx.plantId(), quantity);
        assertEquals(201, resp.statusCode(), "Failed to simulate concurrent admin sale: " + resp.asString());
    }

    @Then("the Buy Plant page should show the fixture name, unit price {string}, available stock {string}, quantity {string} and total {string}")
    public void verifyBuyPlantInitialDetails(String expectedUnitPrice, String expectedStock,
                                             String expectedQty, String expectedTotal) {
        assertEquals(ctx.plantName(), buyPlantPage.plantName());
        assertEquals(expectedUnitPrice, buyPlantPage.unitPrice());
        assertEquals(expectedStock, buyPlantPage.availableStock());
        assertEquals(expectedQty, buyPlantPage.quantityValue());
        assertEquals(expectedTotal, buyPlantPage.totalPrice());
    }

    @Then("the Buy Plant total price should display {string}")
    public void verifyBuyPlantTotalPrice(String expectedTotal) {
        assertEquals(expectedTotal, buyPlantPage.totalPrice());
    }

    @Then("the My Purchases page should display the success alert {string}")
    public void verifyMyPurchasesSuccessAlert(String expectedMessage) {
        MyPurchasesPage purchasesPage = new MyPurchasesPage(session.page());
        purchasesPage.waitForLoaded();
        assertEquals(expectedMessage, purchasesPage.alertMessage());
    }

    @Then("I should remain on the Buy Plant page and see quantity validation error {string}")
    public void verifyBuyQuantityError(String expectedError) {
        String actualPath = URI.create(session.page().url()).getPath();
        assertEquals("/client/plants/" + ctx.plantId() + "/buy", actualPath);
        assertEquals(expectedError, buyPlantPage.quantityError());
    }

    @Then("I should remain on the Buy Plant page and see error alert {string}")
    public void verifyBuyPageAlertError(String expectedError) {
        String actualPath = URI.create(session.page().url()).getPath();
        assertEquals("/client/plants/" + ctx.plantId() + "/buy", actualPath);
        String actualAlert = buyPlantPage.pageAlert();
        assertTrue(actualAlert.contains(expectedError),
                "Expected alert containing '" + expectedError + "' but got '" + actualAlert + "'");
    }

    @Then("the Buy Plant page should display out-of-stock message {string} with Confirm Purchase disabled")
    public void verifyOutOfStockState(String expectedMessage) {
        assertEquals(expectedMessage, buyPlantPage.outOfStockMessage());
        assertFalse(buyPlantPage.isConfirmEnabled(), "Confirm Purchase button must be disabled when out of stock");
    }

    @Then("I should be redirected to the fixture Plant Details page")
    public void verifyRedirectToPlantDetails() {
        String actualPath = URI.create(session.page().url()).getPath();
        assertEquals("/client/plants/" + ctx.plantId(), actualPath);
    }
}
