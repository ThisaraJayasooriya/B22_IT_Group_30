@ui @m01 @dashboard
Feature: Admin Dashboard UI

  @TC-M1-UI-12
  Scenario: Verify Dashboard category and plant counts match list pages
    Given I am logged in as an admin
    When I view the Admin Dashboard after login
    Then the Dashboard navigation item should be active and category and plant counts should match the list data
