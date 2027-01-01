package com.itqa.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public final class MyPurchasesPage {
    private final Locator pageTitle;
    private final Locator pageAlert;

    public MyPurchasesPage(Page page) {
        this.pageTitle = page.getByTestId("page-title");
        this.pageAlert = page.getByTestId("page-alert");
    }

    public void waitForLoaded() {
        pageTitle.waitFor();
    }

    public String alertMessage() {
        pageAlert.waitFor();
        return pageAlert.innerText().trim();
    }
}
