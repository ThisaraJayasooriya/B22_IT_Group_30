package com.itqa.steps.ui.common;

import com.itqa.config.Config;
import com.itqa.pages.AdminLoginPage;
import com.itqa.pages.ClientLoginPage;
import com.itqa.utils.BrowserManager;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AuthSteps {
    private final BrowserManager session;

    public AuthSteps(BrowserManager session) {
        this.session = session;
    }

    @Given("I am logged in as an admin")
    public void loginAsAdmin() {
        AdminLoginPage loginPage = new AdminLoginPage(session.page());
        loginPage.open();
        loginPage.loginAndWaitForDashboard(Config.adminUsername(), Config.adminPassword());
    }

    @Given("I am logged in as a client")
    public void loginAsClient() {
        ClientLoginPage loginPage = new ClientLoginPage(session.page());
        loginPage.open();
        loginPage.loginAndWaitForCatalog(Config.clientUsername(), Config.clientPassword());
    }

    @Then("I should be on {string}")
    public void verifyCurrentPath(String expectedPath) {
        String actualPath = URI.create(session.page().url()).getPath();
        assertEquals(expectedPath, actualPath);
    }
}
