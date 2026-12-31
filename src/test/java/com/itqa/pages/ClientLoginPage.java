package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ClientLoginPage {

    private final Page page;
    private final Locator usernameInput;
    private final Locator passwordInput;
    private final Locator submitButton;
    private final Locator headerUsername;

    public ClientLoginPage(Page page) {
        this.page = page;
        this.usernameInput = page.getByTestId("login-username");
        this.passwordInput = page.getByTestId("login-password");
        this.submitButton = page.getByTestId("login-submit");
        this.headerUsername = page.getByTestId("header-username");
    }

    public void openLoginPage() {
        page.navigate(Config.baseUrl() + "/client/login");
        usernameInput.waitFor();
    }

    public void login(String username, String password) {
        openLoginPage();
        usernameInput.fill(username);
        passwordInput.fill(password);
        submitButton.click();
        headerUsername.waitFor();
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
