@ui @m03 @sales
Feature: Admin sales pages

  Background:
    Given I am logged in as an admin

  @M03-UI-001
  Scenario: Display sales columns and default order
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the admin has sold 2 of "Snake Plant"
    And the client has purchased 1 of "Aloe Vera"
    When I open the sales list
    Then the sales table has the columns
      | Plant       |
      | Quantity    |
      | Total price |
      | Sold date   |
      | Customer    |
      | Actions     |
    And the sales are shown newest first
    When I search the sales list for this scenario's plants
    Then the sale of "Aloe Vera" is listed before the sale of "Snake Plant"
    And the sale of "Snake Plant" shows quantity "2", total "25.00" and the admin as customer
    And the sale of "Aloe Vera" shows quantity "1", total "8.50" and the client as customer

  @M03-UI-002
  Scenario: Search sales by customer
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the admin has sold 1 of "Snake Plant"
    And the client has purchased 1 of "Aloe Vera"
    When I open the sales list
    And I search the sales list for the client username in mixed case
    Then only sales matching the client username are shown
    And the sales list shows "Aloe Vera" but not "Snake Plant"

  @M03-UI-003
  Scenario: Filter sales by sold date
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And the admin has sold 1 of "Snake Plant"
    When I open the sales list
    And I filter the sales list from 0 to 0 days after the sale of "Snake Plant"
    Then the sale of "Snake Plant" is shown and every sale is from the same day
    When I filter the sales list from -1 to -1 days after the sale of "Snake Plant"
    Then the sale of "Snake Plant" is not shown
    When I filter the sales list from 1 to 1 days after the sale of "Snake Plant"
    Then the sale of "Snake Plant" is not shown

  @M03-UI-004
  Scenario: Paginate the sales list
    Given a sales test plant "Snake Plant" priced "12.50" with stock 50
    And the admin has made 12 sales of "Snake Plant" with repeated totals
    When I open the sales list
    And I search the sales list for this scenario's plants
    Then the first sales page shows 10 rows
    When I go to sales page 2
    Then it shows 2 rows that were not on the first page

  @M03-UI-005
  Scenario: Sort sales by total price
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Money Plant" priced "7.50" with stock 3
    And the admin has sold 2 of "Snake Plant"
    And the admin has sold 1 of "Money Plant"
    And the admin has sold 4 of "Snake Plant"
    When I open the sales list
    And I search the sales list for this scenario's plants
    And I sort the sales list by "Total price"
    Then the sale totals are listed as
      | 7.50  |
      | 25.00 |
      | 50.00 |
    When I sort the sales list by "Total price"
    Then the sale totals are listed as
      | 50.00 |
      | 25.00 |
      | 7.50  |

  @M03-UI-006
  Scenario: Show only in-stock plants in the dropdown
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Cactus" priced "5.00" with stock 0
    And a sales test plant "Peace Lily" priced "15.00" with stock 1
    When I open the sell plant form
    Then the plant dropdown does not offer "Cactus"
    And the plant dropdown offers "Peace Lily" with stock 1
    And the plant dropdown offers "Snake Plant" with stock 20
    And the plant dropdown is sorted by name

  @M03-UI-007
  Scenario: Complete an admin sale
    Given a sales test plant "Jade Plant" priced "10.00" with stock 10
    When I open the sell plant form
    And I sell "3" of "Jade Plant"
    Then the sales list opens with the message "Sale completed successfully"
    And one admin sale of "Jade Plant" with quantity "3" and total "30.00" is listed
    And the remaining stock of "Jade Plant" is 7

  @M03-UI-008
  Scenario: Validate a missing quantity
    Given a sales test plant "Jade Plant" priced "10.00" with stock 10
    When I open the sell plant form
    And I sell "" of "Jade Plant"
    Then the sell form stays open with the red quantity error "Quantity is required"
    And no sale of "Jade Plant" exists
    And the remaining stock of "Jade Plant" is 10

  @M03-UI-009
  Scenario: Validate a quantity exceeding the stock
    Given a sales test plant "Spider Plant" priced "9.00" with stock 4
    When I open the sell plant form
    And I sell "5" of "Spider Plant"
    Then the sell form stays open with the red quantity error "Only 4 items available in stock"
    And no sale of "Spider Plant" exists
    And the remaining stock of "Spider Plant" is 4

  @M03-UI-010
  Scenario: Confirm a sale deletion and restore the stock
    Given a sales test plant "Rubber Plant" priced "18.00" with stock 5
    And the admin has sold 1 of "Rubber Plant"
    And the remaining stock of "Rubber Plant" is 4
    When I open the sales list
    And I search the sales list for this scenario's plants
    And I choose to delete the sale of "Rubber Plant"
    Then a confirmation naming "Rubber Plant" is shown
    When I confirm the sale deletion
    Then the sales list shows the message "Sale deleted successfully"
    And the deleted sale of "Rubber Plant" has gone from the list
    And the remaining stock of "Rubber Plant" is 5

  @M03-UI-011
  Scenario: Cancel a sale deletion
    Given a sales test plant "Jade Plant" priced "10.00" with stock 10
    And the admin has sold 2 of "Jade Plant"
    When I open the sales list
    And I search the sales list for this scenario's plants
    And I choose to delete the sale of "Jade Plant"
    And I cancel the sale deletion
    Then no sales message is shown
    When I open the sales list
    And I search the sales list for this scenario's plants
    Then the sale of "Jade Plant" is still listed
    And the remaining stock of "Jade Plant" is 8

  # Additional regression case: BUG-M3-001 extends M03-UI-003 to leap days.
  @regression @M03-UI-016 @BUG-M3-001
  Scenario: Accept a leap day in the sold date filters
    When I open the sales list
    And I filter the sales list from "2024-02-29" to "2024-02-29"
    Then the date filter is accepted and reports no sales found
