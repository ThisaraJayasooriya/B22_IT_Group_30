package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class PlantDetailsPage {

    private final Page page;
    private final Locator plantDetails;
    private final Locator plantName;
    private final Locator plantCategory;
    private final Locator plantPrice;
    private final Locator stockBadge;
    private final Locator buyButton;
    private final Locator backToCatalog;
    private final Locator plantNotFound;
    private final Locator notFoundMessage;
    private final Locator headerUsername;

    public PlantDetailsPage(Page page) {
        this.page = page;
        this.plantDetails = page.getByTestId("plant-details");
        this.plantName = page.getByTestId("plant-name");
        this.plantCategory = page.getByTestId("plant-category");
        this.plantPrice = page.getByTestId("plant-price");
        this.stockBadge = page.getByTestId("stock-badge");
        this.buyButton = page.getByTestId("buy-button");
        this.backToCatalog = page.getByTestId("back-to-catalog");
        this.plantNotFound = page.getByTestId("plant-not-found");
        this.notFoundMessage = page.getByTestId("not-found-message");
        this.headerUsername = page.getByTestId("header-username");
    }

    public void openPlantDetails(long plantId) {
        page.navigate(Config.baseUrl() + "/client/plants/" + plantId);
        waitForPageLoaded();
    }

    public void waitForPageLoaded() {
        page.locator("[data-testid='plant-details']:not(.d-none), [data-testid='plant-not-found']:not(.d-none)")
                .first()
                .waitFor();
    }

    public String getPlantName() {
        plantDetails.waitFor();
        return plantName.innerText();
    }

    public String getCategoryPath() {
        plantDetails.waitFor();
        return plantCategory.innerText();
    }

    public String getPlantPrice() {
        plantDetails.waitFor();
        return plantPrice.innerText();
    }

    public String getStockBadgeText() {
        plantDetails.waitFor();
        return stockBadge.innerText();
    }

    public String getStockBadgeColor() {
        plantDetails.waitFor();
        return (String) stockBadge.evaluate("el => getComputedStyle(el).backgroundColor");
    }

    public boolean isBuyEnabled() {
        plantDetails.waitFor();
        return buyButton.isEnabled();
    }

    public void clickBackToCatalog() {
        backToCatalog.waitFor();
        backToCatalog.click();
    }

    public boolean isNotFoundVisible() {
        plantNotFound.waitFor();
        return plantNotFound.isVisible();
    }

    public String getNotFoundMessage() {
        plantNotFound.waitFor();
        return notFoundMessage.innerText();
    }

    public String getCurrentUrl() {
        return page.url();
    }

    public boolean isLoggedInHeaderVisible() {
        headerUsername.waitFor();
        return headerUsername.isVisible();
    }

    public String getLoggedInUsername() {
        headerUsername.waitFor();
        return headerUsername.innerText().trim();
    }
}
