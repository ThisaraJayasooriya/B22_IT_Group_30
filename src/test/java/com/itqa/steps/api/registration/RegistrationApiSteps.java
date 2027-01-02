package com.itqa.steps.api.registration;

import com.itqa.api.AuthApi;
import com.itqa.api.RegistrationApi;
import com.itqa.config.Config;
import com.itqa.utils.Member6Context;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RegistrationApiSteps {
    private final Member6Context ctx;
    private final RegistrationApi registrationApi;
    private final AuthApi authApi;

    public RegistrationApiSteps(Member6Context ctx) {
        this.ctx = ctx;
        RequestSpecification spec = new RequestSpecBuilder().setBaseUri(Config.baseUrl()).build();
        this.registrationApi = new RegistrationApi(spec);
        this.authApi = new AuthApi(spec);
    }

    private String resolveToken(String value) {
        if (value == null) return "";
        String suffix = ctx.uniqueToken();
        return value.replace("<unique>", suffix);
    }

    private Map<String, Object> buildPayload(String fullName, String email, String username,
                                             String password, String confirmPassword) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", fullName);
        body.put("email", email);
        body.put("username", username);
        body.put("password", password);
        body.put("confirmPassword", confirmPassword);
        return body;
    }

    @Given("a client account is already registered via API for duplicate checks")
    public void registerExistingAccount() {
        String suffix = ctx.uniqueToken();
        String username = "m6dup" + suffix;
        String email = "m6dup" + suffix + "@example.com";
        String password = "TestPass@123";
        Response resp = registrationApi.register(buildPayload("QA Seed Client", email, username, password, password));
        assertEquals(201, resp.statusCode(), "Precondition registration failed: " + resp.asString());
        ctx.setRegisteredUsername(username);
        ctx.setRegisteredEmail(email);
        ctx.setRegisteredPassword(password);
    }

    @When("I send a registration API request with fullName {string}, email {string}, username {string}, password {string}, confirmPassword {string}")
    public void sendRegistrationRequest(String fullName, String email, String username,
                                        String password, String confirmPassword) {
        String resolvedEmail = resolveToken(email);
        String resolvedUsername = resolveToken(username);
        ctx.setRegisteredFullName(fullName);
        ctx.setRegisteredEmail(resolvedEmail);
        ctx.setRegisteredUsername(resolvedUsername);
        ctx.setRegisteredPassword(password);
        Response resp = registrationApi.register(
                buildPayload(fullName, resolvedEmail, resolvedUsername, password, confirmPassword));
        ctx.setLastResponse(resp);
    }

    @When("I send a registration API request reusing the existing username with a new email")
    public void registerDuplicateUsername() {
        String suffix = ctx.uniqueToken();
        String newEmail = "m6new" + suffix + "@example.com";
        Response resp = registrationApi.register(
                buildPayload("QA Duplicate User", newEmail, ctx.registeredUsername(), "TestPass@123", "TestPass@123"));
        ctx.setLastResponse(resp);
    }

    @When("I send a registration API request reusing the existing email with a new username")
    public void registerDuplicateEmail() {
        String suffix = ctx.uniqueToken();
        String newUsername = "m6new" + suffix;
        Response resp = registrationApi.register(
                buildPayload("QA Duplicate Email", ctx.registeredEmail(), newUsername, "TestPass@123", "TestPass@123"));
        ctx.setLastResponse(resp);
    }

    @When("I log in via the client login API using the newly registered credentials")
    public void loginWithNewlyRegisteredCredentials() {
        Response loginResp = authApi.loginClient(ctx.registeredUsername(), ctx.registeredPassword());
        ctx.setLastResponse(loginResp);
    }

    @Then("the API response status should be {int}")
    public void verifyStatus(int expectedStatus) {
        assertEquals(expectedStatus, ctx.lastResponse().statusCode(),
                "Unexpected HTTP status. Body: " + ctx.lastResponse().asString());
    }

    @Then("the API response success should be {word} and message should be {string}")
    public void verifySuccessAndMessage(String expectedSuccess, String expectedMessage) {
        Response resp = ctx.lastResponse();
        assertEquals(Boolean.parseBoolean(expectedSuccess), resp.jsonPath().getBoolean("success"),
                "Unexpected success flag. Body: " + resp.asString());
        assertEquals(expectedMessage, resp.jsonPath().getString("message"),
                "Unexpected message. Body: " + resp.asString());
    }

    @Then("the API response should contain the created active CLIENT account without a token")
    public void verifyCreatedClientAccount() {
        Response resp = ctx.lastResponse();
        assertNotNull(resp.jsonPath().get("data.id"), "Expected created user id");
        assertEquals(ctx.registeredUsername(), resp.jsonPath().getString("data.username"));
        assertEquals(ctx.registeredFullName(), resp.jsonPath().getString("data.fullName"));
        assertEquals(ctx.registeredEmail(), resp.jsonPath().getString("data.email"));
        assertEquals("CLIENT", resp.jsonPath().getString("data.role"));
        assertEquals("ACTIVE", resp.jsonPath().getString("data.status"));
        assertNull(resp.jsonPath().get("data.token"), "Registration must not return an auth token");
    }

    @Then("the API validation error for field {string} should be {string}")
    public void verifyFieldError(String field, String expectedError) {
        Response resp = ctx.lastResponse();
        assertEquals(expectedError, resp.jsonPath().getString("errors." + field),
                "Unexpected field error for " + field + ". Body: " + resp.asString());
    }

    @Then("the API response should contain a non-empty auth token")
    public void verifyAuthTokenPresent() {
        String token = ctx.lastResponse().jsonPath().getString("data.token");
        assertNotNull(token, "Expected auth token in login response: " + ctx.lastResponse().asString());
        assertFalse(token.isBlank(), "Auth token must not be blank");
    }
}
