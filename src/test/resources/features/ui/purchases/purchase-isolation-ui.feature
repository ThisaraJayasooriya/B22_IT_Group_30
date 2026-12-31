@ui @m05 @regression @BUG-M5-002
Feature: Client purchase history UI verification

  @M05_UI_016
  Scenario Outline: Verify personal purchase history
    Given I sign in as the controlled client "<client>"
    When I open the My Purchases page
    Then I should see <count> purchase records
    And all displayed purchases should belong to "<client>"
    And no admin sales should be displayed

    Examples: Controlled client UI purchase history
      | client  | count |
      | ClientA | 1     |
      | ClientB | 1     |
      | ClientC | 0     |

  @M05_UI_016
  Scenario: Verify empty purchase history
    Given I sign in as the controlled client "ClientC"
    When I open the My Purchases page
    Then the empty purchase message should be displayed
    And no purchase records should be displayed
