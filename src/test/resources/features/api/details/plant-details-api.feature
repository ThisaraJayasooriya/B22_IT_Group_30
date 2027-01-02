@api @m05 @details
Feature: Plant Details API

  @M05_API_011
  Scenario: Retrieve details of an in-stock plant with hidden exact quantity
    Given the plant "Boston Fern" exists with quantity 10
    When I request the public details of "Boston Fern"
    Then the plant details response status should be 200
    And the plant name should be "Boston Fern"
    And the category path should be "Indoor > Ferns"
    And the plant price should be 750.00
    And the stock status should be "IN_STOCK"
    And the stock label should be "In Stock"
    And the plant should be purchasable
    And the exact stock quantity should be hidden

  @M05_API_012
  Scenario: Retrieve details of an out-of-stock plant
    Given the plant "Cactus" exists with quantity 0
    When I request the public details of "Cactus"
    Then the plant details response status should be 200
    And the plant name should be "Cactus"
    And the category path should be "Indoor > Succulent"
    And the plant price should be 350.00
    And the stock status should be "OUT_OF_STOCK"
    And the stock label should be "Out of Stock"
    And the plant should not be purchasable
    And the exact stock quantity should be hidden

  @M05_API_013
  Scenario: Retrieve details of a low-stock plant showing exact remaining quantity
    Given the plant "Jasmine" exists with quantity 4
    When I request the public details of "Jasmine"
    Then the plant details response status should be 200
    And the plant name should be "Jasmine"
    And the category path should be "Outdoor > Flowering"
    And the plant price should be 850.00
    And the stock status should be "LOW_STOCK"
    And the stock label should be "Only 4 left"
    And the plant should be purchasable
    And the exact stock quantity should be 4

  @M05_API_014
  Scenario: Retrieve details of a boundary in-stock plant as an authenticated client
    Given the plant "Rose" exists with quantity 5
    And I am authenticated as a client user
    When I request the details of "Rose" as an authenticated client
    Then the plant details response status should be 200
    And the plant name should be "Rose"
    And the category path should be "Outdoor > Flowering"
    And the plant price should be 1200.00
    And the stock status should be "IN_STOCK"
    And the stock label should be "In Stock"
    And the plant should be purchasable
    And the exact stock quantity should be hidden

  @M05_API_015 @negative
  Scenario: Return not found for a non-existent plant ID
    When I request the public details of plant ID 999999
    Then the plant details response status should be 404
    And the plant details request should fail
    And the plant details error message should be "Plant not found"
