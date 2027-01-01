package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/**
 * Page Object supporting Member 4 access-control flows across Client App pages
 * (/client/plants, /client/purchases).
 */
public final class ClientAccessPage {
    private final Page page;
    private final Locator pageTitle;

    public ClientAccessPage(Page page) {
        this.page = page;
        this.pageTitle = page.getByTestId("page-title");
    }

    public void openCatalog() {
        page.navigate(Config.baseUrl() + "/client/plants");
        pageTitle.waitFor();
    }

    public void reloadAndWaitForLoginRedirect() {
        page.reload();
        page.waitForURL("**/client/login**");
        page.getByTestId("login-title").waitFor();
        page.getByTestId("login-alert").locator(".alert-text").waitFor();
    }

    public void openPurchasesExpectingLoginRedirect() {
        page.navigate(Config.baseUrl() + "/client/purchases");
        page.waitForURL("**/client/login**");
        page.getByTestId("login-title").waitFor();
    }

    public void waitForPurchasesPage() {
        page.waitForURL("**/client/purchases**");
        pageTitle.waitFor();
    }

    public String waitForLoginAlert() {
        Locator alertText = page.getByTestId("login-alert").locator(".alert-text");
        alertText.waitFor();
        return alertText.innerText().trim();
    }

    public String currentUrl() {
        return page.url();
    }
}
