package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

import java.util.ArrayList;
import java.util.List;

public final class MyPurchasesPage {

    private final Page page;
    private final Locator pageTitle;
    private final Locator pageAlert;
    private final Locator purchasesTable;
    private final Locator purchaseRows;
    private final Locator emptyMessage;

    public MyPurchasesPage(Page page) {
        this.page = page;
        this.pageTitle = page.getByTestId("page-title");
        this.pageAlert = page.getByTestId("page-alert");
        this.purchasesTable = page.getByTestId("purchases-table");
        this.purchaseRows = purchasesTable.locator("tbody tr[data-id]");
        this.emptyMessage = purchasesTable.getByTestId("purchases-empty");
    }

    public void openMyPurchases() {
        page.navigate(Config.baseUrl() + "/client/purchases");
        pageTitle.waitFor();
        waitForTableLoaded();
    }

    public void waitForLoaded() {
        pageTitle.waitFor();
    }

    public String alertMessage() {
        pageAlert.waitFor();
        return pageAlert.innerText().trim();
    }

    public void waitForTableLoaded() {
        purchasesTable.waitFor();
        purchasesTable.locator("tbody tr[data-id], [data-testid='purchases-empty']")
                .first()
                .waitFor();
    }

    public int getPurchaseRowCount() {
        waitForTableLoaded();
        return purchaseRows.count();
    }

    public List<Long> getDisplayedPurchaseIds() {
        waitForTableLoaded();
        int count = purchaseRows.count();
        List<Long> ids = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            String rawId = purchaseRows.nth(i).getAttribute("data-id");
            if (rawId != null && !rawId.isBlank()) {
                ids.add(Long.parseLong(rawId.trim()));
            }
        }
        return ids;
    }

    public List<String> getDisplayedPlantNames() {
        waitForTableLoaded();
        return purchaseRows.locator(".purchase-plant .plant-link").allInnerTexts();
    }

    public boolean isEmptyMessageDisplayed() {
        waitForTableLoaded();
        return emptyMessage.isVisible();
    }

    public String getEmptyMessageText() {
        waitForTableLoaded();
        return emptyMessage.innerText().trim();
    }
}