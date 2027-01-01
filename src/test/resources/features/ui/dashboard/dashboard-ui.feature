@ui @m01 @dashboard
Feature: Admin Dashboard UI

  @TC-M1-UI-12
  Scenario: Verify Dashboard category and plant counts match list pages
    Given I am logged in as an admin
    When I view the Admin Dashboard after login
    Then the Dashboard navigation item should be active and category and plant counts should match the list data

  @TC-M1-UI-13
  Scenario: Verify Dashboard low-stock count boundary (< 5, including 0)
    Given I am logged in as an admin
    And I record the baseline low-stock count on the Admin Dashboard
    When I create plants with stock quantities 0, 4, and 5 and reload the Admin Dashboard
    Then the Dashboard low-stock count should increase by 2
