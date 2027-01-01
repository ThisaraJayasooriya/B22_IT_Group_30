package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public final class BuyPlantPage {
    private final Page page;
    private final Locator pageTitle;
    private final Locator plantName;
    private final Locator unitPrice;
    private final Locator availableStock;
    private final Locator quantity;
    private final Locator quantityError;
    private final Locator totalPrice;
    private final Locator confirmButton;
    private final Locator cancelButton;
    private final Locator outOfStockMessage;
    private final Locator pageAlert;

    public BuyPlantPage(Page page) {
        this.page = page;
        this.pageTitle = page.getByTestId("page-title");
        this.plantName = page.getByTestId("buy-plant-name");
        this.unitPrice = page.getByTestId("buy-unit-price");
        this.availableStock = page.getByTestId("buy-available-stock");
        this.quantity = page.getByTestId("buy-quantity");
        this.quantityError = page.getByTestId("buy-quantity-error");
        this.totalPrice = page.getByTestId("buy-total-price");
        this.confirmButton = page.getByTestId("confirm-purchase");
        this.cancelButton = page.getByTestId("cancel-purchase");
        this.outOfStockMessage = page.getByTestId("out-of-stock-message");
        this.pageAlert = page.getByTestId("page-alert");
    }

    public void open(long plantId) {
        page.navigate(Config.baseUrl() + "/client/plants/" + plantId + "/buy");
        pageTitle.waitFor();
        plantName.waitFor();
    }

    public String plantName() { return plantName.innerText().trim(); }
    public String unitPrice() { return unitPrice.innerText().trim(); }
    public String availableStock() { return availableStock.innerText().trim(); }
    public String quantityValue() { return quantity.inputValue().trim(); }

    public void setQuantity(String qty) {
        quantity.fill(qty);
    }

    public void clearQuantity() {
        quantity.fill("");
    }

    public String totalPrice() {
        return totalPrice.innerText().trim();
    }

    public void clickConfirm() {
        confirmButton.click();
    }

    public void clickConfirmAndWaitForPurchases() {
        confirmButton.click();
        page.waitForURL("**/client/purchases**");
        page.getByTestId("page-title").waitFor();
    }

    public void clickCancelAndWaitForDetails(long plantId) {
        cancelButton.click();
        page.waitForURL("**/client/plants/" + plantId);
        page.waitForLoadState();
    }

    public String quantityError() {
        quantityError.waitFor();
        return quantityError.innerText().trim();
    }

    public String pageAlert() {
        pageAlert.waitFor();
        return pageAlert.innerText().trim();
    }

    public String outOfStockMessage() {
        outOfStockMessage.waitFor();
        return outOfStockMessage.innerText().trim();
    }

    public boolean isConfirmEnabled() {
        return confirmButton.isEnabled();
    }
}
