@api @m01 @dashboard
Feature: Admin Dashboard API

  @TC-M1-API-14
  Scenario: Retrieve and verify Dashboard summary metrics via API
    Given I am authenticated as an admin via API
    And I record the baseline dashboard summary metrics via API
    And I create controlled category and stock boundary plant data via API
    When I request the admin dashboard summary via API as an admin
    Then the dashboard API response status should be 200
    And the dashboard API summary should accurately reflect the created categories, low-stock plants, sales, and client user totals
