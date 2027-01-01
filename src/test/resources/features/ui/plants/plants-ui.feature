@ui @m02 @plants
Feature: Admin Plant Management pages
  SRS 6.4.1 (Plant List) and 6.4.2 (Add / Edit Plant).
  Documented names such as "M2-Mint" receive a unique tag per scenario, see M02TestDataSupport.

  Background:
    Given I am logged in as an admin

  @PL-UI-001
  Scenario: Display the Plant Management list page
    Given the M2 seed plants exist
    When I open the Admin plant list
    Then the Admin plant list should show its columns, the Add Plant button and the highlighted "Plants" menu item
    And every Admin plant row should have Edit and Delete actions
    When I search the Admin plant list for "M2-"
    Then these Admin plant rows should be shown:
      | name           | category  | price   | quantity |
      | M2-Mint        | Herbs     | 95.50   | 5        |
      | M2-Orchid      | Flowering | 1500.00 | 0        |
      | M2-Cactus Mini | Succulent | 60.00   | 1        |
