@api @m02 @plants @regression
Feature: Admin Plant Management API regression checks
  Extra checks for reported defects and access rules that the original manual cases do not cover.

  @BUG-PL-001
  Scenario Outline: Reject other forms of a zero price when creating a plant - <price>
    When I submit an admin plant via API named "QA Zero Retest" in "Succulent" with price <price> and quantity 5
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | price | Price must be greater than 0 |
    And the submitted admin plant should not be saved

    Examples:
      | price |
      | 0.00  |
      | "0"   |

  @BUG-PL-001
  Scenario: Reject a zero price when updating a plant
    Given the M2 seed plants exist
    When I update admin plant "M2-Mint" via API to name "M2-Mint", category "Herbs", price 0.00 and quantity 5
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | price | Price must be greater than 0 |
    And admin plant "M2-Mint" should be saved as "M2-Mint" in "Herbs" with price "95.50" and quantity 5

  @BUG-PL-002
  Scenario Outline: List every plant exactly once with page size <size>
    Given 23 controlled paging plants exist
    Then paging through the controlled plants via API with size <size> should list every plant exactly once

    Examples:
      | size    |
      | 1       |
      | 2       |
      | 5       |
      | default |

  @access
  Scenario Outline: Protect every Admin plant endpoint from a <caller>
    Given the M2 seed plants exist
    Then every admin plant endpoint called on "M2-Mint" by a <caller> should respond <status> with "<message>"
    And admin plant "M2-Mint" should be saved as "M2-Mint" in "Herbs" with price "95.50" and quantity 5

    Examples:
      | caller | status | message                                            |
      | guest  | 401    | Authentication required                            |
      | client | 403    | You do not have permission to access this resource |
