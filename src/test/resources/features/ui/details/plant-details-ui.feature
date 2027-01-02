@ui @m05 @details
Feature: Plant Details UI

  @M05_UI_011
  Scenario: Open Boston Fern details from catalog and verify URL, price, category and stock
    Given the plant "Boston Fern" exists with quantity 10
    And I open the public plant catalog
    When I open the plant details from the catalog for "Boston Fern"
    Then the browser URL should end with the plant details path for "Boston Fern"
    And the details page plant name should be "Boston Fern"
    And the details page category path should be "Indoor > Ferns"
    And the details page price should be "750.00"
    And the details page stock badge should display "In Stock"
    And the details page stock badge should be green
    And the details page Buy button should be enabled

  @M05_UI_012
  Scenario: Display orange Only 4 left badge on Jasmine details page
    Given the plant "Jasmine" exists with quantity 4
    When I open the plant details page for "Jasmine"
    Then the details page plant name should be "Jasmine"
    And the details page category path should be "Outdoor > Flowering"
    And the details page price should be "850.00"
    And the details page stock badge should display "Only 4 left"
    And the details page stock badge should be orange
    And the details page Buy button should be enabled

  @M05_UI_013
  Scenario: Display green In Stock badge on Rose details page for an authenticated client
    Given the plant "Rose" exists with quantity 5
    And I log in to the client application
    When I open the plant details page for "Rose"
    Then the client header should show the logged-in username
    And the details page plant name should be "Rose"
    And the details page category path should be "Outdoor > Flowering"
    And the details page price should be "1,200.00"
    And the details page stock badge should display "In Stock"
    And the details page stock badge should be green
    And the details page Buy button should be enabled

  @M05_UI_014
  Scenario: Navigate back to catalog and restore search, category, sort and pagination state
    Given I open the public plant catalog
    When I apply catalog search "Fern", category "Indoor" and sort "Price (high to low)"
    And I open the plant details from the catalog for "Bird Nest Fern"
    And I click Back to Catalog on the plant details page
    Then the catalog should restore search "Fern", category "All Indoor" and sort "price-desc"
    When I reset catalog filters, sort by "Price (high to low)" and go to page 2
    And I open the plant details from the catalog for "Basil"
    And I click Back to Catalog on the plant details page
    Then the catalog should restore page 2 and sort "price-desc" with 3 plant cards

  @M05_UI_015 @negative
  Scenario: Display Plant not found message for a nonexistent plant ID
    When I open the plant details page for ID 999999
    Then the plant not found error message "Plant not found" should be displayed
