package com.itqa.steps.api.users;

import com.itqa.utils.UserTestState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserApiSteps {
    private final UserTestState state;

    public UserApiSteps(UserTestState state) {
        this.state = state;
    }

    @Given("I am authenticated for user management as an admin")
    public void authenticateAsAdmin() {
        state.ensureAdminSession();
    }

    @When("I list client users with default parameters")
    public void listDefaultUsers() {
        state.setLastResponse(state.adminUsersApi().listUsers());
    }

    @Then("the user management API status should be {int}")
    public void verifyStatusCode(int expectedStatus) {
        assertEquals(expectedStatus, state.lastResponse().statusCode(),
                () -> "Unexpected status. Body: " + state.lastResponse().asString());
    }

    @Then("the user management API response should indicate success {word}")
    public void verifySuccessFlag(String expected) {
        boolean expectedSuccess = Boolean.parseBoolean(expected);
        assertEquals(expectedSuccess, state.lastResponse().jsonPath().getBoolean("success"),
                () -> "Unexpected success flag. Body: " + state.lastResponse().asString());
    }

    @Then("the returned user page should be page {int} with size {int} containing only clients sorted by registeredDate desc")
    public void verifyDefaultUserPage(int expectedPage, int expectedSize) {
        var jp = state.lastResponse().jsonPath();
        assertEquals(expectedPage, jp.getInt("data.page"));
        assertEquals(expectedSize, jp.getInt("data.size"));
        List<Map<String, Object>> content = jp.getList("data.content");
        assertTrue(content.size() <= expectedSize, "Page size exceeded limit");
        assertFalse(content.isEmpty(), "Expected at least one client account");

        String adminUsername = com.itqa.config.Config.adminUsername();
        Instant previous = null;
        for (Map<String, Object> user : content) {
            String username = String.valueOf(user.get("username"));
            assertFalse(adminUsername.equalsIgnoreCase(username),
                    "Admin account must not appear in client user list");
            if (user.get("role") != null) {
                assertEquals("CLIENT", String.valueOf(user.get("role")));
            }
            Instant registeredAt = Instant.parse(String.valueOf(user.get("registeredAt")));
            if (previous != null) {
                assertTrue(!registeredAt.isAfter(previous),
                        "Expected registeredDate descending order: " + previous + " -> " + registeredAt);
            }
            previous = registeredAt;
        }
    }
}
