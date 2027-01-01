package com.itqa.steps.ui.access;

import com.itqa.config.Config;
import com.itqa.pages.ClientAccessPage;
import com.itqa.pages.ClientLoginPage;
import com.itqa.pages.UsersPage;
import com.itqa.utils.BrowserManager;
import com.itqa.utils.UserTestState;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.net.URI;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AccessUiSteps {
    private final BrowserManager session;
    private final UserTestState state;
    private UsersPage usersPage;
    private ClientAccessPage clientAccessPage;
    private ClientLoginPage clientLoginPage;
    private String lastAlert;

    public AccessUiSteps(BrowserManager session, UserTestState state) {
        this.session = session;
        this.state = state;
    }

    private UsersPage usersPage() {
        if (usersPage == null) usersPage = new UsersPage(session.page());
        return usersPage;
    }

    private ClientAccessPage clientAccessPage() {
        if (clientAccessPage == null) clientAccessPage = new ClientAccessPage(session.page());
        return clientAccessPage;
    }

    private ClientLoginPage clientLoginPage() {
        if (clientLoginPage == null) clientLoginPage = new ClientLoginPage(session.page());
        return clientLoginPage;
    }

    @Given("the default client has been deactivated by the admin")
    public void deactivateDefaultClientByAdmin() {
        Map<String, Object> user = state.findClientByUsername(Config.clientUsername());
        long id = ((Number) user.get("id")).longValue();
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(user.get("username")));
        state.setClientStatus(id, String.valueOf(user.get("status")), "INACTIVE");
    }

    @Given("the default client is active and logged into the Client App")
    public void loginActiveDefaultClient() {
        Map<String, Object> user = state.findClientByUsername(Config.clientUsername());
        long id = ((Number) user.get("id")).longValue();
        state.setTargetUserId(id);
        state.setTargetUsername(String.valueOf(user.get("username")));
        state.setClientStatus(id, String.valueOf(user.get("status")), "ACTIVE");
        clientLoginPage().open();
        clientLoginPage().loginAndWaitForCatalog(Config.clientUsername(), Config.clientPassword());
    }

    @When("a guest opens the client login page and submits the default client username with {string} password")
    public void submitInactiveClientCredentials(String passwordType) {
        String password = "correct".equalsIgnoreCase(passwordType)
                ? Config.clientPassword()
                : "Wrong@123";
        clientLoginPage().open();
        clientLoginPage().loginAs(Config.clientUsername(), password);
        lastAlert = clientAccessPage().waitForLoginAlert();
    }

    @When("the admin deactivates that client and the client reloads the catalog page")
    public void deactivateMidSessionAndReload() {
        var res = state.adminUsersApi().deactivate(state.targetUserId());
        assertEquals(200, res.statusCode(), () -> "Expected deactivate 200: " + res.asString());
        clientAccessPage().reloadAndWaitForLoginRedirect();
        lastAlert = clientAccessPage().waitForLoginAlert();
    }

    @When("a guest navigates directly to the Admin User Management page")
    public void openAdminUsersAsGuest() {
        usersPage().navigateDirectlyAsGuest();
    }

    @When("a guest opens the protected My Purchases page")
    public void openPurchasesAsGuest() {
        clientAccessPage().openPurchasesExpectingLoginRedirect();
    }

    @When("the guest logs in with valid client credentials on the redirected login page")
    public void loginOnRedirectedPage() {
        clientLoginPage().loginAs(Config.clientUsername(), Config.clientPassword());
        clientAccessPage().waitForPurchasesPage();
    }

    @Then("the client login alert message should be {string}")
    public void verifyClientLoginAlert(String expected) {
        assertEquals(expected, lastAlert);
    }

    @Then("the client should be redirected to {string}")
    public void verifyRedirectPath(String expectedPath) {
        String actualPath = URI.create(clientAccessPage().currentUrl()).getPath();
        assertEquals(expectedPath, actualPath);
    }

    @Then("no admin user management data should be visible")
    public void verifyNoAdminUsersDataVisible() {
        assertFalse(usersPage().isUsersTableVisible(), "Users table must not be shown to unauthenticated visitors");
    }

    @Then("the client login redirect URL should preserve returnTo {string}")
    public void verifyReturnToPreserved(String expectedReturnTo) {
        String url = clientAccessPage().currentUrl();
        assertTrue(url.contains("returnTo="), () -> "Expected returnTo in URL, got: " + url);
        assertTrue(url.contains("returnTo=%2Fclient%2Fpurchases") || url.contains("returnTo=" + expectedReturnTo),
                () -> "Expected returnTo=" + expectedReturnTo + " in URL, got: " + url);
    }
}
