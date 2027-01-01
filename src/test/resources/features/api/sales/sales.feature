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
