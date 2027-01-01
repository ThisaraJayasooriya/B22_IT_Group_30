@ui @m04 @users
Feature: Admin User Management UI

  @M4-UI-01
  Scenario: Admin views the client user list
    Given I am logged in as an admin
    When I open the Admin User Management page
    Then the user management table should show columns "Username, Full Name, Email, Registered Date, Status, Action"
    And the user management table should show at most 10 client rows excluding admin
    And the default user management sort should be "registeredDate" "descending"
