@ui @m03 @purchases
Feature: My Purchases page

  # BUG-M5-002 is owned by Member 5; this original case also detects it.
  @regression @M03-UI-012 @BUG-M5-002
  Scenario: Display the client's own purchase details
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And a sales test plant "Jade Plant" priced "10.00" with stock 10
    And the client has purchased 2 of "Snake Plant"
    And the client has purchased 1 of "Aloe Vera"
    And a second client "qa_member3" has purchased 1 of "Jade Plant"
    And I am logged in as a client
    When I open My Purchases
    Then the purchases table has the columns
      | Plant         |
      | Quantity      |
      | Unit Price    |
      | Total Price   |
      | Purchase Date |
    And my purchase of "Snake Plant" shows quantity "2", unit price "12.50" and total "25.00"
    And my purchase of "Snake Plant" shows a purchase date
    And my purchases are shown newest first
    And my purchases offer no edit or cancel action
    And the purchase of "Jade Plant" by the other client is not shown

  # Another client has a purchase, so the result does not depend on existing records (BUG-M5-002, Member 5).
  @regression @M03-UI-013 @BUG-M5-002
  Scenario: Show an empty purchase history
    Given a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the client has purchased 1 of "Aloe Vera"
    And I am logged in as the new client "qa_empty3"
    When I open My Purchases
    Then My Purchases shows "You have not made any purchases yet." and no purchase rows

  @M03-UI-014
  Scenario: Preserve the displayed purchase price after a price update
    Given a sales test plant "Jade Plant" priced "10.00" with stock 10
    And the client has purchased 2 of "Jade Plant"
    And I am logged in as a client
    When I open My Purchases
    Then my purchase of "Jade Plant" shows quantity "2", unit price "10.00" and total "20.00"
    When the admin changes the price of "Jade Plant" to "13.00"
    And I open My Purchases
    Then my purchase of "Jade Plant" shows quantity "2", unit price "10.00" and total "20.00"
    And the current catalog price of "Jade Plant" is "13.00"

  # BUG-M6-001 is owned by Member 6: the purchase never reduces the stock, so the restored stock is too high.
  @regression @M03-UI-015 @BUG-M6-001
  Scenario: Remove a purchase after the admin deletes the sale
    Given a sales test plant "Money Plant" priced "7.50" with stock 3
    And a sales test plant "Aloe Vera" priced "8.50" with stock 15
    And the client has purchased 1 of "Aloe Vera"
    And the client has purchased 1 of "Money Plant"
    And I am logged in as a client
    And I am logged in as an admin
    When I open My Purchases
    Then my purchase of "Money Plant" shows quantity "1", unit price "7.50" and total "7.50"
    When I open the sales list
    And I search the sales list for this scenario's plants
    And I choose to delete the sale of "Money Plant"
    And I confirm the sale deletion
    Then the sales list shows the message "Sale deleted successfully"
    When I open My Purchases
    Then My Purchases lists "Aloe Vera" but not "Money Plant"
    And the remaining stock of "Money Plant" is 3

  # Additional regression case: isolates BUG-M3-002 from the other checks in M03-UI-012.
  @regression @M03-UI-017 @BUG-M3-002
  Scenario: Show the purchase date in Sri Lanka time
    Given a sales test plant "Snake Plant" priced "12.50" with stock 20
    And the client has purchased 1 of "Snake Plant"
    And I am logged in as a client
    When I open My Purchases
    Then the purchase date of "Snake Plant" is shown in Sri Lanka time
