@api @m06 @buyplant
Feature: Buy Plant API (Member 6)

  @API-M6-009
  Scenario: Verify buy-info for a nonexistent plant
    Given I am authenticated as an active client for API requests
    When I request buy-info via API for plant ID 999999
    Then the API response status should be 404
    And the API response success should be false and message should be "Plant not found"

  @API-M6-010
  Scenario: Verify Buy Plant data for an available plant
    Given I am authenticated as an active client for API requests
    And a plant fixture exists with price 12.50 and stock 10
    When I request buy-info via API for the fixture plant
    Then the API response status should be 200
    And the API response success should be true and message should be "Purchase details retrieved successfully"
    And the buy-info API response should match the fixture plant details
