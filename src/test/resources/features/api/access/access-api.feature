@api @m04 @access
Feature: API Role-Based Access Control

  @M4-API-02
  Scenario: List users without a token
    When I list client users without an authentication token
    Then the access control API status should be 401
    And the access control API response should indicate success false with message "Authentication required"

  @M4-API-03
  Scenario: List users with a Client token (wrong role)
    Given I am authenticated for access control with a client token
    When I list client users with the client token
    Then the access control API status should be 403
    And the access control API response should indicate success false with message "You do not have permission to access this resource"

  @M4-API-04
  Scenario: List users with an invalid token
    When I list client users with invalid token "abc123"
    Then the access control API status should be 401
    And the access control API response should indicate success false with message "Invalid or expired token"

  @M4-API-10
  Scenario: Client token cannot deactivate a user
    Given I am authenticated for access control with a client token
    When I try to deactivate an active client using the client token
    Then the access control API status should be 403
    And the access control API response should indicate success false with message "You do not have permission to access this resource"
    And the target client status should remain unchanged
