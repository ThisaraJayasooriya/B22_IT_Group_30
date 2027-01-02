package com.itqa.steps.api.access;

import com.itqa.api.UsersApi;
import com.itqa.config.Config;
import com.itqa.utils.UserTestState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccessApiSteps {
    private final UserTestState state;

    public AccessApiSteps(UserTestState state) {
        this.state = state;
    }

    @Given("I am authenticated for access control with a client token")
    public void authenticateAsClient() {
        state.ensureDefaultClientToken();
    }

    @Given("I hold a pre-deactivation client token for the default client")
    public void capturePreDeactivationClientToken() {
        String username = Config.clientUsername();
        Map<String, Object> user = state.findClientByUsername(username);
        long id = ((Number) user.get("id")).longValue();
        String status = String.valueOf(user.get("status"));
        state.setTargetUserId(id);
        state.setTargetUsername(username);
        state.setClientStatus(id, status, "ACTIVE");
        state.setClientToken(state.obtainFreshClientToken(username, Config.clientPassword()));
    }

    @When("I list client users without an authentication token")
    public void listUsersNoToken() {
        state.setLastResponse(new UsersApi(state.baseSpec()).listUsers());
    }

    @When("I list client users with the client token")
    public void listUsersWithClientToken() {
        state.setLastResponse(new UsersApi(state.baseSpec()).listUsersWithToken(state.clientToken(), Map.of()));
    }

    @When("I list client users with invalid token {string}")
    public void listUsersWithInvalidToken(String token) {
        state.setLastResponse(new UsersApi(state.baseSpec()).listUsersWithToken(token, Map.of()));
    }

    @When("I try to deactivate an active client using the client token")
    public void deactivateWithClientToken() {
        Map<String, Object> target = state.findClientByUsername(Config.clientUsername());
        long targetId = ((Number) target.get("id")).longValue();
        String status = String.valueOf(target.get("status"));
        state.setTargetUserId(targetId);
        state.rememberOriginalStatus(targetId, status);
        state.setLastResponse(new UsersApi(state.baseSpec()).deactivateWithToken(state.clientToken(), targetId));
    }

    @When("the admin deactivates that client and the old token requests client profile")
    public void deactivateAndCallClientMe() {
        long targetId = state.targetUserId();
        var deactivateRes = state.adminUsersApi().deactivate(targetId);
        assertEquals(200, deactivateRes.statusCode(), () -> "Expected deactivate 200: " + deactivateRes.asString());
        state.setLastResponse(new UsersApi(state.baseSpec()).getClientMeWithToken(state.clientToken()));
    }

    @Then("the access control API status should be {int}")
    public void verifyAccessStatus(int expectedStatus) {
        assertEquals(expectedStatus, state.lastResponse().statusCode(),
                () -> "Unexpected status. Body: " + state.lastResponse().asString());
    }

    @Then("the access control API response should indicate success {word} with message {string}")
    public void verifyAccessMessage(String expectedSuccess, String expectedMessage) {
        var jp = state.lastResponse().jsonPath();
        assertEquals(Boolean.parseBoolean(expectedSuccess), jp.getBoolean("success"));
        assertEquals(expectedMessage, jp.getString("message"));
    }

    @Then("the target client status should remain unchanged")
    public void verifyTargetStatusUnchanged() {
        Map<String, Object> user = state.findClientByUsername(Config.clientUsername());
        assertEquals("ACTIVE", String.valueOf(user.get("status")));
    }
}
