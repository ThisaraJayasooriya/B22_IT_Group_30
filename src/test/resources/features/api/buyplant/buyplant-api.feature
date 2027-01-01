@api @m06 @buyplant
Feature: Buy Plant API (Member 6)

  @API-M6-009
  Scenario: Verify buy-info for a nonexistent plant
    Given I am authenticated as an active client for API requests
    When I request buy-info via API for plant ID 999999
    Then the API response status should be 404
    And the API response success should be false and message should be "Plant not found"
