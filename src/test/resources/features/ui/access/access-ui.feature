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
