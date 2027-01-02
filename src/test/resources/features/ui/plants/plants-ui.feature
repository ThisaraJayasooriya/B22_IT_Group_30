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

  @PL-UI-002
  Scenario: Sort the plant list by name, quantity and price
    Given the M2 seed plants exist
    When I open the Admin plant list
    And I search the Admin plant list for "M2-"
    Then the Admin plant list should show in order:
      | M2-Aloe Gel    |
      | M2-Basil Sweet |
      | M2-Cactus Mini |
      | M2-Fern Sword  |
      | M2-Mint        |
      | M2-Orchid      |
      | M2-Rose_Red    |
      | M2-Roses Pink  |
    When I sort the Admin plant list by "Quantity" "ascending"
    Then the Admin plant list "quantity" values should be "0, 1, 3, 4, 5, 12, 25, 40"
    When I sort the Admin plant list by "Price" "descending"
    Then the Admin plant list "price" values should be "1500.00, 640.00, 400.00, 400.00, 220.00, 120.00, 95.50, 60.00"
    And the Admin plant list should show in order:
      | M2-Orchid      |
      | M2-Fern Sword  |
      | M2-Rose_Red    |
      | M2-Roses Pink  |
      | M2-Aloe Gel    |
      | M2-Basil Sweet |
      | M2-Mint        |
      | M2-Cactus Mini |
    When I sort the Admin plant list by "Name" "descending"
    Then the Admin plant list should show in order:
      | M2-Roses Pink  |
      | M2-Rose_Red    |
      | M2-Orchid      |
      | M2-Mint        |
      | M2-Fern Sword  |
      | M2-Cactus Mini |
      | M2-Basil Sweet |
      | M2-Aloe Gel    |

  @PL-UI-003
  Scenario: Search plants by partial name on the Admin list
    Given the M2 seed plants exist
    When I open the Admin plant list
    And I search the Admin plant list for "m2-rose"
    Then the Admin plant list should show in order:
      | M2-Rose_Red   |
      | M2-Roses Pink |
    When I search the Admin plant list for "M2-%"
    Then the Admin plant list should be empty with "No plants found"
    When I clear the Admin plant list search
    Then the full Admin plant list should be shown

  @PL-UI-004
  Scenario: Filter plants by main and sub-category with search
    Given the M2 seed plants exist
    When I open the Admin plant list
    And I search the Admin plant list for "M2-"
    And I filter the Admin plant list by category "All Outdoor"
    Then the Admin plant list should show in order:
      | M2-Basil Sweet |
      | M2-Mint        |
      | M2-Orchid      |
      | M2-Rose_Red    |
      | M2-Roses Pink  |
    When I filter the Admin plant list by category "Herbs"
    Then the Admin plant list should show in order:
      | M2-Basil Sweet |
      | M2-Mint        |
    When I search the Admin plant list for "M2-Orchid"
    Then the Admin plant list should be empty with "No plants found"
    When I filter the Admin plant list by category "All"
    And I clear the Admin plant list search
    Then the full Admin plant list should be shown

  @PL-UI-005 @regression @BUG-PL-002
  Scenario: Navigate between pages of the plant list without losing a plant
    Given 23 controlled paging plants exist
    When I open the Admin plant list
    And I search the Admin plant list for "M2-Page"
    Then the controlled Admin plant pages should be:
      | page | first | last | count | summary                     |
      | 1    | 1     | 10   | 10    | Showing 1–10 of 23 plants   |
      | 2    | 11    | 20   | 10    | Showing 11–20 of 23 plants  |
      | 3    | 21    | 23   | 3     | Showing 21–23 of 23 plants  |
    And going back with "Previous" should show the same plants as page 2

  @PL-UI-006 @regression @BUG-PL-003
  Scenario: Show the "Low" badge only when quantity is below 5
    Given the M2 seed plants exist
    When I open the Admin plant list
    And I search the Admin plant list for "M2-"
    Then the Admin plant Low badges should be:
      | M2-Orchid      | 0  | shown  |
      | M2-Cactus Mini | 1  | shown  |
      | M2-Roses Pink  | 3  | shown  |
      | M2-Fern Sword  | 4  | shown  |
      | M2-Mint        | 5  | hidden |
      | M2-Rose_Red    | 12 | hidden |
      | M2-Basil Sweet | 25 | hidden |
      | M2-Aloe Gel    | 40 | hidden |

  @PL-UI-007
  Scenario: Check the plant form controls, category dropdown and unknown ID
    Given admin plant ID 999999 does not exist
    When I open the Admin plant list
    And I click Add Plant on the Admin plant list
    Then I should be on "/admin/plants/add"
    And the plant form should show Plant Name, Category, Price and Quantity
    And the plant form should offer only sub-categories, including "Ferns, Succulent, Flowering, Herbs" but not "Indoor, Outdoor"
    When I fill the plant form with "QA Cancelled", "Herbs", "10" and "1"
    And I cancel the plant form
    Then I should be on "/admin/plants"
    And no admin plant named "QA Cancelled" should exist
    When I open the Edit Plant page for unknown ID 999999
    Then the plant form page should display "Plant not found"

  @PL-UI-008
  Scenario: Validate the plant name on the Add Plant page
    When I open the Add Plant page
    And I fill the plant form with "", "Herbs", "10" and "1"
    Then saving the plant form with these "Plant Name" values should show:
      | value                        | message                                        |
      | ""                           | Plant name is required                         |
      | "   "                        | Plant name is required                         |
      | "AB"                         | Plant name must be between 3 and 25 characters |
      | "ABCDEFGHIJKLMNOPQRSTUVWXYZ" | Plant name must be between 3 and 25 characters |

  @PL-UI-009
  Scenario: Validate the price on the Add Plant page
    When I open the Add Plant page
    And I fill the plant form with "QA Price UI", "Herbs", "" and "3"
    Then saving the plant form with these "Price" values should show:
      | value    | message                                 |
      | ""       | Price is required                       |
      | "-1"     | Price must be greater than 0            |
      | "10001"  | Price cannot exceed 10000.00            |
      | "99.999" | Price can have at most 2 decimal places |
    And no admin plant named "QA Price UI" should exist

  @PL-UI-010
  Scenario: Validate quantity and category on the Add Plant page
    When I open the Add Plant page
    And I fill the plant form with "QA Qty UI", "Herbs", "20" and ""
    Then saving the plant form with these "Quantity" values should show:
      | value | message                         |
      | ""    | Quantity is required            |
      | "-5"  | Quantity cannot be negative     |
      | "2.5" | Quantity must be a whole number |
    When I set the plant form quantity to "2" and clear the category
    Then saving the plant form should show "Category is required" below "Category"
    And no admin plant named "QA Qty UI" should exist

  @PL-UI-011
  Scenario: Reject a duplicate plant name on Add and Edit
    Given the M2 seed plants exist
    When I open the Add Plant page
    And I fill the plant form with "M2-CACTUS MINI", "Succulent", "30" and "6"
    Then saving the plant form should show "Plant name already exists" below "Plant Name"
    When I open the Admin plant list
    And I search the Admin plant list for "M2-"
    And I click Edit for Admin plant "M2-Orchid"
    And I change the plant form name to "m2-mint"
    Then saving the plant form should show "Plant name already exists" below "Plant Name"
    When I open the Admin plant list
    And I search the Admin plant list for "M2-"
    Then the Admin plant list should show in order:
      | M2-Aloe Gel    |
      | M2-Basil Sweet |
      | M2-Cactus Mini |
      | M2-Fern Sword  |
      | M2-Mint        |
      | M2-Orchid      |
      | M2-Rose_Red    |
      | M2-Roses Pink  |

  @PL-UI-012
  Scenario: Create a plant with valid values
    When I open the Add Plant page
    And I fill the plant form with "  Peace Lily  ", "Flowering", "45.5" and "8"
    And I save the plant form
    Then the Admin plant list should display the success message "Plant created successfully"
    When I search the Admin plant list for "Peace Lily"
    Then these Admin plant rows should be shown:
      | name       | category  | price | quantity | low    |
      | Peace Lily | Flowering | 45.50 | 8        | hidden |
    And a guest should see plant "Peace Lily" in the Client catalog at "45.50"

  @PL-UI-013
  Scenario: Edit a plant with valid values
    Given an admin plant "Peace Lily" exists in "Flowering" with price "45.50" and quantity 8
    When I open the Admin plant list
    And I search the Admin plant list for "Peace Lily"
    And I click Edit for Admin plant "Peace Lily"
    Then the plant form should contain "Peace Lily", "Flowering", "45.50" and "8"
    When I fill the plant form with "Peace Lily", "Flowering", "52" and "3"
    And I save the plant form
    Then the Admin plant list should display the success message "Plant updated successfully"
    When I search the Admin plant list for "Peace Lily"
    Then these Admin plant rows should be shown:
      | name       | category  | price | quantity | low   |
      | Peace Lily | Flowering | 52.00 | 3        | shown |

  @PL-UI-014
  Scenario: Delete a plant without sales records with confirmation
    Given an admin plant "QA Delete UI" exists in "Herbs" with price "10.00" and quantity 2
    When I open the Admin plant list
    And I search the Admin plant list for "QA Delete UI"
    And I click Delete for Admin plant "QA Delete UI" and cancel
    Then Admin plant "QA Delete UI" should still be listed and no message shown
    When I click Delete for Admin plant "QA Delete UI" and confirm
    Then the Admin plant list should display the success message "Plant deleted successfully"
    When I search the Admin plant list for "QA Delete UI"
    Then the Admin plant list should be empty with "No plants found"

  @PL-UI-015
  Scenario: Block deletion of a plant that has sales records
    Given an admin plant "QA Sold UI" exists in "Succulent" with price "25.00" and quantity 4
    And I sell 1 unit of admin plant "QA Sold UI" via API
    When I open the Admin plant list
    And I search the Admin plant list for "QA Sold UI"
    And I click Delete for Admin plant "QA Sold UI" and confirm
    Then the Admin plant list should display the error message "Plant cannot be deleted because it has sales records."
    And these Admin plant rows should be shown:
      | name       | category  | price | quantity |
      | QA Sold UI | Succulent | 25.00 | 3        |
