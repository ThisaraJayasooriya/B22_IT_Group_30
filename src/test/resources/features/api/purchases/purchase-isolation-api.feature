@api @m05 @regression @BUG-M5-002
Feature: Client purchase API ownership verification

  @M05_API_016
  Scenario Outline: Verify authenticated client purchase history
    Given the controlled test client "<client>" is authenticated
    When the client requests their purchase history
    Then the purchase response status should be 200
    And the purchase count should be <count>
    And only purchases belonging to "<client>" should be returned
    And admin sales should be excluded

    Examples: Controlled client API purchase history
      | client  | count |
      | ClientA | 1     |
      | ClientB | 1     |
      | ClientC | 0     |
