@api @m03 @sales
Feature: Admin sales API

  @M03-API-001
  Scenario: Create a valid admin sale
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    When I submit an admin sale of 2 of "Snake Plant"
    Then the sales API responds with status 201, success true and message "Sale completed successfully"
    And the created sale of "Snake Plant" has quantity 2, unit price "12.50" and total "25.00" for the admin
    And the remaining stock of "Snake Plant" is 18
    And exactly one new sale of "Snake Plant" is listed

  @M03-API-002
  Scenario: Reject a sale without a plant
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    When I submit an admin sale of 2 without a plant
    Then the sales API responds with status 400, success false and message "Validation failed"
    And the sale field "plantId" has the error "Plant is required"
    And the number of sales is unchanged
    And the remaining stock of "Snake Plant" is 20

  @M03-API-003
  Scenario: Reject a zero quantity
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    When I submit an admin sale of 0 of "Snake Plant"
    Then the sales API responds with status 400, success false and message "Validation failed"
    And the sale field "quantity" has the error "Quantity must be greater than 0"
    And the number of sales is unchanged
    And the remaining stock of "Snake Plant" is 20

  @M03-API-004
  Scenario: Reject a fractional quantity
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    When I submit an admin sale with the fractional quantity 1.5 of "Snake Plant"
    Then the sales API responds with status 400, success false and message "Validation failed"
    And the sale field "quantity" has the error "Quantity must be a whole number"
    And the number of sales is unchanged
    And the remaining stock of "Snake Plant" is 20

  @M03-API-005
  Scenario: Reject a quantity above the stock
    Given a sales test plant "Rubber Plant" priced "18.00" with stock 5
    When I submit an admin sale of 6 of "Rubber Plant"
    Then the sale is rejected with status 400 and error text "Only 5 items available in stock"
    And the number of sales is unchanged
    And the remaining stock of "Rubber Plant" is 5

  @M03-API-006
  Scenario: Reject a sale of an out-of-stock plant
    Given a sales test plant "Cactus" priced "5.00" with stock 0
    When I submit an admin sale of 1 of "Cactus"
    Then the sale is rejected with status 409 and error text "This plant is out of stock"
    And the number of sales is unchanged
    And the remaining stock of "Cactus" is 0

  @M03-API-007
  Scenario: Sell exactly the available stock
    Given a sales test plant "Peace Lily" priced "15.00" with stock 1
    When I submit an admin sale of 1 of "Peace Lily"
    Then the sales API responds with status 201, success true and message "Sale completed successfully"
    And the created sale of "Peace Lily" has quantity 1, unit price "15.00" and total "15.00" for the admin
    And the remaining stock of "Peace Lily" is 0
    And "Peace Lily" is not offered among the in-stock plants

  @M03-API-008
  Scenario: Delete an admin sale and restore the stock
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And the admin has sold 2 of "Snake Plant"
    And the remaining stock of "Snake Plant" is 18
    When I delete the recorded sale of "Snake Plant"
    Then the sales API responds with status 200, success true and message "Sale deleted successfully"
    And the deleted sale of "Snake Plant" is no longer listed
    And the remaining stock of "Snake Plant" is 20

  @M03-API-009
  Scenario: Reject deletion of a nonexistent sale
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    When I delete the nonexistent sale 999999
    Then the sales API responds with status 404, success false and message "Sale not found"
    And the number of sales is unchanged
    And the remaining stock of "Snake Plant" is 20

  @M03-API-010
  Scenario: Search sales by partial plant name ignoring case
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the admin has sold 1 of "Snake Plant"
    And the admin has sold 1 of "Aloe Vera"
    When I search the sales for "sNaKe"
    Then the sales API responds with status 200, success true and message "Sales retrieved successfully"
    And all and only the sales matching "sNaKe" by plant or customer are returned
    And the results include the sale of "Snake Plant" but not the sale of "Aloe Vera"

  @M03-API-011
  Scenario: Filter sales by the client customer type
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the admin has sold 1 of "Snake Plant"
    And the client has purchased 1 of "Aloe Vera"
    When I filter the sales by customer type "CLIENT"
    Then the sales API responds with status 200, success true and message "Sales retrieved successfully"
    And every returned sale has customer type "CLIENT" and the count matches the full list
    And the results include the sale of "Aloe Vera" but not the sale of "Snake Plant"

  @M03-API-012
  Scenario: Sort and paginate sales by total price
    Given a sales test plant "Snake Plant" priced "12.50" with stock 50
    And the admin has made 12 sales of "Snake Plant" with repeated totals
    When I request pages 1 and 2 of the "Snake Plant" sales sorted by total price ascending
    Then the pages hold 10 and 2 of 12 sales
    And the sales are ordered by total price and then ID without duplicates

  # Additional regression case: BUG-M3-001 had no API test case of its own.
  @regression @M03-API-016 @BUG-M3-001
  Scenario: Accept leap days in the sold date filters
    When I filter the sales by each date range in "sales-date-ranges.csv"
    Then every date range is accepted with status 200
