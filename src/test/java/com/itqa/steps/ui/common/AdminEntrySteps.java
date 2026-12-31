package com.itqa.steps.ui.common;

import com.itqa.pages.AdminLoginPage;
import com.itqa.utils.BrowserManager;
import io.cucumber.java.en.*;
import static org.junit.jupiter.api.Assertions.*;

public class AdminEntrySteps {
    private final BrowserManager session;
    private AdminLoginPage login;
    public AdminEntrySteps(BrowserManager session) { this.session = session; }

    @Given("I open the admin entry page")
    public void open() {
        login = new AdminLoginPage(session.page());
        login.open();
    }

    @Then("the admin heading is {string} and login is available")
    public void verify(String title) {
        assertEquals(title, login.heading());
        assertTrue(login.loginAvailable());
    }
}
