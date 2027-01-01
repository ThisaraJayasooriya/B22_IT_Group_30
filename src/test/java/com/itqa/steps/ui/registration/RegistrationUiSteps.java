package com.itqa.steps.ui.registration;

import com.itqa.pages.ClientLoginPage;
import com.itqa.pages.ClientRegisterPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.Member6Context;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;

public class RegistrationUiSteps {
    private final BrowserManager session;
    private final Member6Context ctx;
    private ClientRegisterPage registerPage;

    public RegistrationUiSteps(BrowserManager session, Member6Context ctx) {
        this.session = session;
        this.ctx = ctx;
    }

    private String resolveToken(String value) {
        if (value == null) return "";
        return value.replace("<unique>", ctx.uniqueToken());
    }

    @Given("I open the client registration page as a guest")
    public void openRegistrationPage() {
        registerPage = new ClientRegisterPage(session.page());
        registerPage.open();
    }

    @When("I submit the registration form with fullName {string}, email {string}, username {string}, password {string}, confirmPassword {string}")
    public void submitRegistrationForm(String fullName, String email, String username,
                                       String password, String confirmPassword) {
        String resolvedEmail = resolveToken(email);
        String resolvedUsername = resolveToken(username);
        ctx.setRegisteredFullName(fullName);
        ctx.setRegisteredEmail(resolvedEmail);
        ctx.setRegisteredUsername(resolvedUsername);
        ctx.setRegisteredPassword(password);
        registerPage.fillForm(fullName, resolvedEmail, resolvedUsername, password, confirmPassword);
        registerPage.submit();
    }

    @When("I submit a valid registration form with fullName {string}, email {string}, username {string}, password {string}, confirmPassword {string}")
    public void submitValidRegistrationForm(String fullName, String email, String username,
                                            String password, String confirmPassword) {
        String resolvedEmail = resolveToken(email);
        String resolvedUsername = resolveToken(username);
        ctx.setRegisteredFullName(fullName);
        ctx.setRegisteredEmail(resolvedEmail);
        ctx.setRegisteredUsername(resolvedUsername);
        ctx.setRegisteredPassword(password);
        registerPage.fillForm(fullName, resolvedEmail, resolvedUsername, password, confirmPassword);
        registerPage.submitAndWaitForLogin();
    }

    @When("I enter password {string} and confirm password {string} on the registration page")
    public void enterPasswordsOnly(String password, String confirmPassword) {
        registerPage.fillPasswords(password, confirmPassword);
    }

    @Then("the client login page should display the alert {string}")
    public void verifyLoginAlert(String expectedMessage) {
        ClientLoginPage loginPage = new ClientLoginPage(session.page());
        assertEquals(expectedMessage, loginPage.alertMessage());
    }

    @Then("I should remain on the registration page and see error {string} for field {string}")
    public void verifyRegisterFieldError(String expectedError, String field) {
        String actualPath = URI.create(session.page().url()).getPath();
        assertEquals("/client/register", actualPath);
        assertEquals(expectedError, registerPage.fieldError(field));
    }

    @Then("both registration password fields should mask their input")
    public void verifyPasswordFieldsMasked() {
        assertEquals("password", registerPage.passwordInputType());
        assertEquals("password", registerPage.confirmPasswordInputType());
    }
}
