@ui @smoke @common
Feature: Admin application readiness
  Scenario: A guest can reach the admin login form
    Given I open the admin entry page
    Then the admin heading is "Admin Login" and login is available
