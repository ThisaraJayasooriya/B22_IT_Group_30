package com.itqa.steps.ui.users;

import com.itqa.config.Config;
import com.itqa.pages.UsersPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.UserTestState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserUiSteps {
    private final BrowserManager session;
    private final UserTestState state;
    private UsersPage usersPage;
    private boolean deactivateRequestSent;

    public UserUiSteps(BrowserManager session, UserTestState state) {
        this.session = session;
        this.state = state;
    }

    private UsersPage usersPage() {
        if (usersPage == null) {
            usersPage = new UsersPage(session.page());
        }
        return usersPage;
    }

    @Given("at least one active and one inactive client exist for UI testing")
    public void ensureActiveAndInactiveExist() {
        Map<String, Object> defaultClient = state.findClientByUsername(Config.clientUsername());
        long defaultId = ((Number) defaultClient.get("id")).longValue();
        state.setClientStatus(defaultId, String.valueOf(defaultClient.get("status")), "ACTIVE");

        Map<String, Object> other = state.findAnyOtherClient(Config.clientUsername());
        long otherId = ((Number) other.get("id")).longValue();
        state.setClientStatus(otherId, String.valueOf(other.get("status")), "INACTIVE");
        state.setTargetUserId(otherId);
        state.setTargetUsername(String.valueOf(other.get("username")));
    }

    @Given("at least {int} client accounts exist in the system")
    public void ensureMinimumClientsExist(int minCount) {
        List<Map<String, Object>> clients = state.fetchAllClients();
        assertTrue(clients.size() >= minCount,
                () -> "Expected at least " + minCount + " client accounts for pagination, found " + clients.size());
    }

    @Given("the default client is active for UI deactivation testing")
    public void ensureDefaultClientActive() {
        Map<String, Object> user = state.findClientByUsername(Config.clientUsername());
        long id = ((Number) user.get("id")).longValue();
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(user.get("username")));
        state.setClientStatus(id, String.valueOf(user.get("status")), "ACTIVE");
    }

    @Given("the default client is inactive for UI activation testing")
    public void ensureDefaultClientInactive() {
        Map<String, Object> user = state.findClientByUsername(Config.clientUsername());
        long id = ((Number) user.get("id")).longValue();
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(user.get("username")));
        state.setClientStatus(id, String.valueOf(user.get("status")), "INACTIVE");
    }

    @When("I open the Admin User Management page")
    public void openUsersPage() {
        usersPage().open();
    }

    @When("I search the user management table for {string}")
    public void searchTable(String query) {
        usersPage().search(query);
    }

    @When("I select the user status filter {string}")
    public void selectStatusFilter(String statusValue) {
        usersPage().selectStatus(statusValue);
    }

    @When("I click the {string} column header to sort users")
    public void clickSortHeader(String header) {
        usersPage().sortByHeader(header);
    }

    @When("I navigate to user list page {string}")
    public void navigateToPage(String pageLabel) {
        usersPage().goToPage(pageLabel);
    }

    @When("I click Deactivate for the default client")
    public void clickDeactivateDefaultClient() {
        usersPage().clickDeactivate(state.targetUsername());
    }

    @When("I confirm deactivation in the dialog")
    public void confirmDeactivation() {
        usersPage().confirmDeactivation();
    }

    @When("I dismiss the deactivation dialog using {string}")
    public void dismissDeactivation(String method) {
        deactivateRequestSent = usersPage().dismissConfirmationAndCheckDeactivateSent(method);
    }

    @When("I click Activate for the default client")
    public void clickActivateDefaultClient() {
        usersPage().clickActivate(state.targetUsername());
    }

    @Then("the user management table should show columns {string}")
    public void verifyColumns(String expectedCsv) {
        List<String> expected = List.of(expectedCsv.split(",")).stream().map(String::trim).toList();
        assertEquals(expected, usersPage().headerTexts());
    }

    @Then("the user management table should show at most {int} client rows excluding admin")
    public void verifyPageSizeAndNoAdmin(int maxRows) {
        int count = usersPage().rowCount();
        assertTrue(count > 0 && count <= maxRows, "Expected 1.." + maxRows + " rows, got " + count);
        String adminUser = Config.adminUsername();
        for (String username : usersPage().usernames()) {
            assertFalse(adminUser.equalsIgnoreCase(username), "Admin account must not be listed in /admin/users");
        }
    }

    @Then("the default user management sort should be {string} {string}")
    public void verifyDefaultSort(String field, String direction) {
        assertEquals(direction, usersPage().sortAttribute(field));
    }

    @Then("the active client should show a green {string} badge with a {string} button")
    public void verifyActiveBadgeAndAction(String badgeLabel, String buttonLabel) {
        String username = Config.clientUsername();
        usersPage().selectStatus("ACTIVE");
        usersPage().search(username);
        assertEquals(badgeLabel, usersPage().statusBadgeText(username));
        assertTrue(usersPage().statusBadgeClasses(username).contains("text-bg-success"),
                () -> "Expected green badge class, got: " + usersPage().statusBadgeClasses(username));
        assertEquals(buttonLabel, usersPage().actionButtonText(username));
    }

    @Then("the inactive client should show a grey {string} badge with an {string} button")
    public void verifyInactiveBadgeAndAction(String badgeLabel, String buttonLabel) {
        String username = state.targetUsername();
        usersPage().selectStatus("INACTIVE");
        usersPage().search(username);
        assertEquals(badgeLabel, usersPage().statusBadgeText(username));
        assertTrue(usersPage().statusBadgeClasses(username).contains("text-bg-secondary"),
                () -> "Expected grey badge class, got: " + usersPage().statusBadgeClasses(username));
        assertEquals(buttonLabel, usersPage().actionButtonText(username));
    }

    @Then("all visible user rows should match {string} in username or email")
    public void verifyVisibleRowsMatch(String term) {
        String needle = term.toLowerCase();
        List<String> usernames = usersPage().usernames();
        List<String> emails = usersPage().emails();
        assertFalse(usernames.isEmpty(), "Expected matching rows for: " + term);
        for (int i = 0; i < usernames.size(); i++) {
            String u = usernames.get(i);
            String e = emails.get(i);
            assertTrue(u.toLowerCase().contains(needle) || e.toLowerCase().contains(needle),
                    () -> "Row did not match '" + term + "': " + u + " / " + e);
        }
    }

    @Then("the user management empty message should be {string}")
    public void verifyEmptyMessage(String expectedMessage) {
        assertEquals(expectedMessage, usersPage().emptyMessage());
    }

    @Then("the default user status filter should be {string}")
    public void verifySelectedStatusFilter(String expectedValue) {
        assertEquals(expectedValue, usersPage().selectedStatusValue());
    }

    @Then("all visible user rows should display status badge {string}")
    public void verifyVisibleStatusBadges(String expectedStatus) {
        List<String> statuses = usersPage().statusTexts();
        assertFalse(statuses.isEmpty(), "Expected visible rows with badge " + expectedStatus);
        for (String status : statuses) {
            assertEquals(expectedStatus, status);
        }
    }

    @Then("the user management table should contain both {string} and {string} rows")
    public void verifyBothStatusesPresent(String first, String second) {
        List<String> statuses = usersPage().statusTexts();
        assertTrue(statuses.contains(first), "Expected status " + first + " in: " + statuses);
        assertTrue(statuses.contains(second), "Expected status " + second + " in: " + statuses);
    }

    @Then("the visible usernames should be sorted {string}")
    public void verifyVisibleUsernameSortOrder(String direction) {
        List<String> actual = usersPage().usernames();
        assertTrue(actual.size() >= 2, "Need at least 2 rows to verify sort order");
        List<String> expected = "asc".equalsIgnoreCase(direction)
                ? actual.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList()
                : actual.stream().sorted(String.CASE_INSENSITIVE_ORDER.reversed()).toList();
        assertEquals(expected, actual);
    }

    @Then("user list page 1 should display {int} rows and pagination should be visible")
    public void verifyPageOneHasTenRowsAndPagination(int expectedRows) {
        assertEquals(expectedRows, usersPage().rowCount());
        assertTrue(usersPage().hasPagination(), "Pagination controls should be visible");
    }

    @Then("user list page 2 should display the remaining client rows")
    public void verifyPageTwoHasRemainingRows() {
        int count = usersPage().rowCount();
        assertTrue(count >= 1 && count <= 10, "Expected 1..10 rows on page 2, got " + count);
        assertTrue(usersPage().summaryText().startsWith("Showing 11"),
                () -> "Expected summary starting with 'Showing 11', got: " + usersPage().summaryText());
    }

    @Then("the deactivation confirmation dialog should ask to deactivate the default client")
    public void verifyDeactivateConfirmPrompt() {
        assertTrue(usersPage().isConfirmDialogVisible(), "Deactivation confirmation dialog should be visible");
        assertEquals("Deactivate user", usersPage().confirmDialogTitle());
        assertEquals("Are you sure you want to deactivate " + state.targetUsername() + "?",
                usersPage().confirmDialogMessage());
    }

    @Then("the user management alert should be {string}")
    public void verifyAlertText(String expected) {
        assertEquals(expected, usersPage().alertMessage());
    }

    @Then("the default client row should show status {string} with a {string} button")
    public void verifyDefaultClientRow(String expectedBadge, String expectedButton) {
        String username = state.targetUsername();
        usersPage().search(username);
        assertEquals(expectedBadge, usersPage().statusBadgeText(username));
        assertEquals(expectedButton, usersPage().actionButtonText(username));
    }

    @Then("no deactivate API call should be sent and the default client should remain Active")
    public void verifyNoDeactivateSentAndRemainsActive() {
        assertFalse(deactivateRequestSent,
                "BUG-001: Dismissing the Deactivate user dialog must NOT send PATCH /api/admin/users/{id}/deactivate");
        Map<String, Object> refreshed = state.findClientByUsername(state.targetUsername());
        assertEquals("ACTIVE", String.valueOf(refreshed.get("status")),
                "BUG-001: Dismissing the Deactivate user dialog must leave client ACTIVE in database");
        usersPage().search(state.targetUsername());
        assertEquals("Active", usersPage().statusBadgeText(state.targetUsername()),
                "BUG-001: Dismissing the Deactivate user dialog must keep the Active badge");
        assertEquals("Deactivate", usersPage().actionButtonText(state.targetUsername()),
                "BUG-001: Dismissing the Deactivate user dialog must keep the Deactivate button");
    }

    @Then("no confirmation dialog should appear during activation")
    public void verifyNoConfirmDialogVisible() {
        assertFalse(usersPage().isConfirmDialogVisible(), "Activation must not display a confirmation dialog");
    }

    @Then("the Admin App top bar brand text should be {string}")
    public void verifyAdminBrandText(String expectedBrand) {
        assertEquals(expectedBrand, usersPage().brandText(),
                "BUG-002: Admin App header brand text must match SRS 2.1 spelling");
    }
}
