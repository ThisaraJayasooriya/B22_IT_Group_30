@ui @m05 @catalog
Feature: Plant Catalog UI

  @M05_UI_001
  Scenario: Display plant card information
    Given I open the public plant catalog
    When I search the catalog for "Aloe Vera"
    Then the catalog plant name should be "Aloe Vera"
    And the displayed category should be "Indoor > Succulent"
    And the displayed price should be "500.00"
    And the stock badge should display "Only 3 left"
    And the stock badge should be orange
    And the Buy button should be enabled
