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
