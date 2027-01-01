package com.itqa.steps.api.users;

import com.itqa.config.Config;
import com.itqa.utils.UserTestState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.time.Instant;
import java.util.Comparator;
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

    @Given("at least one client account is inactive for user management")
    public void ensureOneInactiveClient() {
        Map<String, Object> target = state.findAnyOtherClient(Config.clientUsername());
        long id = ((Number) target.get("id")).longValue();
        String currentStatus = String.valueOf(target.get("status"));
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(target.get("username")));
        state.setClientStatus(id, currentStatus, "INACTIVE");
    }

    @Given("an active client account is selected for user management")
    public void selectActiveClient() {
        Map<String, Object> target = state.findClientByUsername(Config.clientUsername());
        long id = ((Number) target.get("id")).longValue();
        String currentStatus = String.valueOf(target.get("status"));
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(target.get("username")));
        state.setClientStatus(id, currentStatus, "ACTIVE");
    }

    @Given("an inactive client account is selected for user management")
    public void selectInactiveClient() {
        Map<String, Object> target = state.findClientByUsername(Config.clientUsername());
        long id = ((Number) target.get("id")).longValue();
        String currentStatus = String.valueOf(target.get("status"));
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(target.get("username")));
        state.setClientStatus(id, currentStatus, "INACTIVE");
    }

    @When("I list client users with default parameters")
    public void listDefaultUsers() {
        state.setLastResponse(state.adminUsersApi().listUsers());
    }

    @When("I search client users by {string}")
    public void searchUsers(String searchTerm) {
        state.setLastResponse(state.adminUsersApi().listUsers(Map.of("search", searchTerm, "size", 100)));
    }

    @When("I filter client users by status {string}")
    public void filterUsersByStatus(String status) {
        state.setLastResponse(state.adminUsersApi().listUsers(Map.of("status", status, "size", 100)));
    }

    @When("I list client users sorted by {string} in direction {string}")
    public void listUsersSorted(String sortBy, String sortDir) {
        state.setLastResponse(state.adminUsersApi().listUsers(Map.of(
                "sortBy", sortBy, "sortDir", sortDir, "size", 100)));
    }

    @When("I list client users with page {int}")
    public void listUsersWithPage(int page) {
        state.setLastResponse(state.adminUsersApi().listUsers(Map.of("page", page)));
    }

    @When("I deactivate the selected client user via API")
    public void deactivateSelectedClient() {
        state.setLastResponse(state.adminUsersApi().deactivate(state.targetUserId()));
    }

    @When("I activate the selected client user via API")
    public void activateSelectedClient() {
        state.setLastResponse(state.adminUsersApi().activate(state.targetUserId()));
    }

    @When("I try to deactivate the admin account via API")
    public void deactivateAdminAccount() {
        state.setLastResponse(state.adminUsersApi().deactivate(state.adminUserId()));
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

    @Then("the user management API message should be {string}")
    public void verifyMessageExact(String expectedMessage) {
        assertEquals(expectedMessage, state.lastResponse().jsonPath().getString("message"),
                () -> "Unexpected message. Body: " + state.lastResponse().asString());
    }

    @Then("the user management API message should start with {string}")
    public void verifyMessagePrefix(String prefix) {
        String actual = state.lastResponse().jsonPath().getString("message");
        assertTrue(actual != null && actual.startsWith(prefix),
                () -> "Expected message starting with '" + prefix + "', got: " + actual);
    }

    @Then("the returned user page should be page {int} with size {int} containing only clients sorted by registeredDate desc")
    public void verifyDefaultUserPage(int expectedPage, int expectedSize) {
        var jp = state.lastResponse().jsonPath();
        assertEquals(expectedPage, jp.getInt("data.page"));
        assertEquals(expectedSize, jp.getInt("data.size"));
        List<Map<String, Object>> content = jp.getList("data.content");
        assertTrue(content.size() <= expectedSize, "Page size exceeded limit");
        assertFalse(content.isEmpty(), "Expected at least one client account");

        String adminUsername = Config.adminUsername();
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

    @Then("every returned client should match {string} in username or email and include the default client")
    public void verifySearchMatches(String term) {
        String needle = term.toLowerCase();
        List<Map<String, Object>> content = state.lastResponse().jsonPath().getList("data.content");
        assertFalse(content.isEmpty(), "Expected matching users for search: " + term);
        boolean foundDefault = false;
        for (Map<String, Object> user : content) {
            String username = String.valueOf(user.get("username"));
            String email = String.valueOf(user.get("email"));
            assertTrue(username.toLowerCase().contains(needle) || email.toLowerCase().contains(needle),
                    () -> "Row did not match '" + term + "': " + username + " / " + email);
            if (Config.clientUsername().equalsIgnoreCase(username)) {
                foundDefault = true;
            }
        }
        assertTrue(foundDefault, "Expected default client '" + Config.clientUsername() + "' in results");
    }

    @Then("every returned client should have status {string}")
    public void verifyAllStatuses(String expectedStatus) {
        List<Map<String, Object>> content = state.lastResponse().jsonPath().getList("data.content");
        assertFalse(content.isEmpty(), "Expected at least one user with status " + expectedStatus);
        for (Map<String, Object> user : content) {
            assertEquals(expectedStatus, String.valueOf(user.get("status")));
        }
    }

    @Then("the returned clients should be ordered by username ascending")
    public void verifyUsernameAscending() {
        List<Map<String, Object>> content = state.lastResponse().jsonPath().getList("data.content");
        assertTrue(content.size() >= 2, "Need at least 2 clients to verify ordering");
        List<String> actual = content.stream().map(u -> String.valueOf(u.get("username"))).toList();
        List<String> expected = actual.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();
        assertEquals(expected, actual, "Users are not ordered by username ascending");
    }

    @Then("the selected client should have status {string} in the user list")
    public void verifySelectedClientStatus(String expectedStatus) {
        Map<String, Object> refreshed = state.findClientByUsername(state.targetUsername());
        assertEquals(expectedStatus, String.valueOf(refreshed.get("status")));
    }

    @Then("the admin account should still be able to authenticate")
    public void verifyAdminRemainsActive() {
        var login = new com.itqa.api.AuthApi(state.baseSpec())
                .loginAdmin(Config.adminUsername(), Config.adminPassword());
        assertEquals(200, login.statusCode(), "Admin account must remain active and able to log in");
        String tempToken = login.jsonPath().getString("data.token");
        new com.itqa.api.AuthApi(state.baseSpec()).logoutAdmin(tempToken);
    }
}
