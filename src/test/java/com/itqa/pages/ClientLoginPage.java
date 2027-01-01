package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public final class ClientLoginPage {
    private final Page page;
    private final Locator title;
    private final Locator username;
    private final Locator password;
    private final Locator submit;
    private final Locator alert;

    public ClientLoginPage(Page page) {
        this.page = page;
        this.title = page.getByTestId("login-title");
        this.username = page.getByTestId("login-username");
        this.password = page.getByTestId("login-password");
        this.submit = page.getByTestId("login-submit");
        this.alert = page.getByTestId("login-alert");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/client/login");
        title.waitFor();
    }

    public void loginAs(String user, String pass) {
        username.fill(user);
        password.fill(pass);
        submit.click();
    }

    public void loginAndWaitForCatalog(String user, String pass) {
        loginAs(user, pass);
        page.waitForURL("**/client/plants**");
        page.waitForLoadState();
    }

    public String heading() { return title.innerText(); }
    public boolean loginAvailable() { return submit.isVisible() && submit.isEnabled(); }
    public String alertMessage() { return alert.innerText().trim(); }
}
