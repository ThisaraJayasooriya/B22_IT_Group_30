package com.itqa.pages;

import com.itqa.config.Config;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public final class ClientRegisterPage {
    private final Page page;
    private final Locator title;
    private final Locator fullName;
    private final Locator email;
    private final Locator username;
    private final Locator password;
    private final Locator confirmPassword;
    private final Locator submit;
    private final Locator fullNameError;
    private final Locator emailError;
    private final Locator usernameError;
    private final Locator passwordError;
    private final Locator confirmPasswordError;

    public ClientRegisterPage(Page page) {
        this.page = page;
        this.title = page.getByTestId("register-title");
        this.fullName = page.getByTestId("register-full-name");
        this.email = page.getByTestId("register-email");
        this.username = page.getByTestId("register-username");
        this.password = page.getByTestId("register-password");
        this.confirmPassword = page.getByTestId("register-confirm-password");
        this.submit = page.getByTestId("register-submit");
        this.fullNameError = page.getByTestId("register-full-name-error");
        this.emailError = page.getByTestId("register-email-error");
        this.usernameError = page.getByTestId("register-username-error");
        this.passwordError = page.getByTestId("register-password-error");
        this.confirmPasswordError = page.getByTestId("register-confirm-password-error");
    }

    public void open() {
        page.navigate(Config.baseUrl() + "/client/register");
        title.waitFor();
    }

    public void fillForm(String fullNameVal, String emailVal, String usernameVal,
                         String passwordVal, String confirmPasswordVal) {
        fullName.fill(fullNameVal);
        email.fill(emailVal);
        username.fill(usernameVal);
        password.fill(passwordVal);
        confirmPassword.fill(confirmPasswordVal);
    }

    public void fillPasswords(String passwordVal, String confirmPasswordVal) {
        password.fill(passwordVal);
        confirmPassword.fill(confirmPasswordVal);
    }

    public void submit() {
        submit.click();
    }

    public void submitAndWaitForLogin() {
        submit.click();
        page.waitForURL("**/client/login**");
        page.getByTestId("login-title").waitFor();
    }

    public String fieldError(String field) {
        Locator target = switch (field) {
            case "fullName" -> fullNameError;
            case "email" -> emailError;
            case "username" -> usernameError;
            case "password" -> passwordError;
            case "confirmPassword" -> confirmPasswordError;
            default -> throw new IllegalArgumentException("Unknown registration field: " + field);
        };
        target.waitFor();
        return target.innerText().trim();
    }

    public String passwordInputType() {
        return password.getAttribute("type");
    }

    public String confirmPasswordInputType() {
        return confirmPassword.getAttribute("type");
    }
}
