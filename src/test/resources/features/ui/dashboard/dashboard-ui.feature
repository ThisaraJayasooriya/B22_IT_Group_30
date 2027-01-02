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

  @TC-M1-UI-14
  Scenario: Verify Dashboard sales count and total revenue across Admin and Client sales
    Given I am logged in as an admin
    And I record the baseline sales count and total revenue on the Admin Dashboard
    When I record 1 Admin sale of 15.50 and 1 Client purchase of 20.00 and reload the Admin Dashboard
    Then the Dashboard total sales should increase by 2 and total revenue should increase by 35.50 with 2 decimal places

  @TC-M1-UI-15
  Scenario: Verify Client User counts exclude Admins and Guest access redirects to login
    When an unauthenticated guest navigates to the Admin Dashboard
    Then the guest should be redirected to "/admin/login"
    When I am logged in as an admin
    Then the Dashboard client user counts should match the client users list and exclude admin accounts

  @regression @TC-M1-UI-16 @BUG-001
  Scenario: Verify Dashboard Client Users "View users" link navigates to /admin/users
    Given I am logged in as an admin
    When I click View users in the Client Users card on the Admin Dashboard
    Then the browser should navigate to "/admin/users"

  @regression @TC-M1-UI-20 @BUG-005
  Scenario: Verify Admin Header brand title is spelled "QA Training App · Admin"
    Given I am logged in as an admin
    When I view the Admin Dashboard after login
    Then the Admin header brand title should be "QA Training App · Admin"
