@api @m04 @access
Feature: API Role-Based Access Control

  @M4-API-02
  Scenario: List users without a token
    When I list client users without an authentication token
    Then the access control API status should be 401
    And the access control API response should indicate success false with message "Authentication required"
