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

  @regression @API-M6-011 @BUG-M6-001
  Scenario: Verify successful purchase, total calculation, stock reduction and admin sale linkage
    Given I am authenticated as an active client for API requests
    And a plant fixture exists with price 12.50 and stock 10
    When I send a purchase API request for the fixture plant with quantity 3
    Then the API response status should be 201
    And the API response success should be true and message should be "Purchase completed successfully."
    And the purchase API response should record quantity 3, unitPrice 12.50 and totalPrice 37.50
    And admin sales should include the new purchase for the client
    And the fixture plant available stock via API should be 7

  @API-M6-012
  Scenario: Reject purchase quantity of zero
    Given I am authenticated as an active client for API requests
    And a plant fixture exists with price 12.50 and stock 7
    When I send a purchase API request for the fixture plant with quantity 0
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "quantity" should be "Quantity must be greater than 0"
    And the fixture plant stock and admin sales count should remain unchanged

  @API-M6-013
  Scenario: Reject fractional purchase quantity
    Given I am authenticated as an active client for API requests
    And a plant fixture exists with price 12.50 and stock 7
    When I send a purchase API request for the fixture plant with fractional quantity 1.5
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "quantity" should be "Quantity must be a whole number"
    And the fixture plant stock and admin sales count should remain unchanged

  @API-M6-014
  Scenario: Reject quantity exceeding available stock
    Given I am authenticated as an active client for API requests
    And a plant fixture exists with price 12.50 and stock 7
    When I send a purchase API request for the fixture plant with quantity 8
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "quantity" should be "Only 7 items available in stock"
    And the fixture plant stock and admin sales count should remain unchanged

  @API-M6-015
  Scenario: Reject purchase of an out-of-stock plant
    Given I am authenticated as an active client for API requests
    And a plant fixture exists with price 20.00 and stock 0
    When I send a purchase API request for the fixture plant with quantity 1
    Then the API response status should be 409
    And the API response success should be false and message should be "This plant is out of stock"
    And the fixture plant stock and admin sales count should remain unchanged
