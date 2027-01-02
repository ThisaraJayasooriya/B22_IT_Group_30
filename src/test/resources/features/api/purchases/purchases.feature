@api @m03 @purchases
Feature: My Purchases API

  # BUG-M5-002 is owned by Member 5; this original case also detects it.
  @regression @M03-API-013 @BUG-M5-002
  Scenario: Retrieve only the client's own purchase history
    Given a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And a sales test plant "Jade Plant" priced "10.00" with stock 10
    And a sales test plant "Snake Plant" priced "12.50" with stock 20
    And the client has purchased 1 of "Aloe Vera"
    And a second client "qa_member3" has purchased 1 of "Jade Plant"
    And the admin has sold 1 of "Snake Plant"
    When the client and "qa_member3" each request their purchase history
    Then the client sees the purchase of "Aloe Vera" but not of "Jade Plant" or "Snake Plant"
    And the second client sees only the purchase of "Jade Plant"

  @M03-API-014
  Scenario: Preserve historical purchase prices
    Given a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the client has purchased 3 of "Aloe Vera"
    And the client history lists the purchase of "Aloe Vera" with unit price "8.50" and total "25.50"
    When the admin changes the price of "Aloe Vera" to "10.00"
    Then the client history lists the purchase of "Aloe Vera" with unit price "8.50" and total "25.50"
    And the current catalog price of "Aloe Vera" is "10.00"

  # BUG-M6-001 is owned by Member 6: the purchase never reduces the stock, so the restored stock is too high.
  @regression @M03-API-015 @BUG-M6-001
  Scenario: Remove a deleted client purchase from the history
    Given a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the client has purchased 3 of "Aloe Vera"
    When the admin deletes the client sale of "Aloe Vera"
    Then the sales API responds with status 200, success true and message "Sale deleted successfully"
    And the client history no longer lists "Aloe Vera"
    And the remaining stock of "Aloe Vera" is 15
