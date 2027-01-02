@ui @m02 @plants @regression
Feature: Admin Plant Management pages regression checks
  Extra checks for reported defects that the original manual cases do not cover.

  Background:
    Given I am logged in as an admin

  @BUG-PL-001
  Scenario: Reject a zero price on the Add Plant page
    When I open the Add Plant page
    And I fill the plant form with "QA Zero Price UI", "Herbs", "0" and "7"
    And I save the plant form
    Then the plant form should stay on "/admin/plants/add" with "Price must be greater than 0" below "Price"
    And no admin plant named "QA Zero Price UI" should exist

  @BUG-PL-001
  Scenario: Reject a zero price on the Edit Plant page
    Given an admin plant "QA Zero Edit UI" exists in "Herbs" with price "95.50" and quantity 5
    When I open the Admin plant list
    And I search the Admin plant list for "QA Zero Edit UI"
    And I click Edit for Admin plant "QA Zero Edit UI"
    And I fill the plant form with "QA Zero Edit UI", "Herbs", "0.00" and "5"
    And I save the plant form
    Then the plant form should stay on "/admin/plants/edit/{QA Zero Edit UI}" with "Price must be greater than 0" below "Price"
    And admin plant "QA Zero Edit UI" should be saved as "QA Zero Edit UI" in "Herbs" with price "95.50" and quantity 5

  @BUG-PL-003
  Scenario Outline: Match the Low badge to the API lowStock value - quantity <quantity>
    Given an admin plant "QA Low Stock" exists in "Herbs" with price "10.00" and quantity <quantity>
    When I open the Admin plant list
    And I search the Admin plant list for "QA Low Stock"
    Then the Low badge of Admin plant "QA Low Stock" should be <badge> and the API lowStock value should be <lowStock>

    Examples:
      | quantity | badge  | lowStock |
      | 0        | shown  | true     |
      | 4        | shown  | true     |
      | 5        | hidden | false    |
      | 6        | hidden | false    |
      | 12       | hidden | false    |
