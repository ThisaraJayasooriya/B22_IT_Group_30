@ui @m04 @access
Feature: UI Access Control and Session Enforcement

  @M4-UI-12
  Scenario Outline: Inactive client login behavior hides account status on wrong password
    Given the default client has been deactivated by the admin
    When a guest opens the client login page and submits the default client username with "<passwordType>" password
    Then the client login alert message should be "<expectedMessage>"

    Examples:
      | passwordType | expectedMessage                                |
      | correct      | Your account is inactive. Please contact support. |
      | wrong        | Invalid username or password.                  |

  @M4-UI-13
  Scenario: Logged-in client is logged out when deactivated
    Given the default client is active and logged into the Client App
    When the admin deactivates that client and the client reloads the catalog page
    Then the client should be redirected to "/client/login"
    And the client login alert message should be "Your account is inactive. Please contact support."

  @M4-UI-14
  Scenario: Unauthenticated visitor opening Admin User Management is redirected to login
    When a guest navigates directly to the Admin User Management page
    Then the client should be redirected to "/admin/login"
    And no admin user management data should be visible

  @M4-UI-15
  Scenario: Guest opens protected My Purchases page and returns after login
    When a guest opens the protected My Purchases page
    Then the client should be redirected to "/client/login"
    And the client login redirect URL should preserve returnTo "/client/purchases"
    When the guest logs in with valid client credentials on the redirected login page
    Then the client should be redirected to "/client/purchases"
