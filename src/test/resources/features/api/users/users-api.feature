@api @m04 @users
Feature: Admin User Management API

  @M4-API-01
  Scenario: Admin lists client users with default parameters
    Given I am authenticated for user management as an admin
    When I list client users with default parameters
    Then the user management API status should be 200
    And the user management API response should indicate success true
    And the returned user page should be page 1 with size 10 containing only clients sorted by registeredDate desc
