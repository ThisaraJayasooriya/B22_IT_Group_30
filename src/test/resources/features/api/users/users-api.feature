@api @m04 @users
Feature: Admin User Management API

  @M4-API-01
  Scenario: Admin lists client users with default parameters
    Given I am authenticated for user management as an admin
    When I list client users with default parameters
    Then the user management API status should be 200
    And the user management API response should indicate success true
    And the returned user page should be page 1 with size 10 containing only clients sorted by registeredDate desc

  @M4-API-05
  Scenario: Search users by partial upper-case text
    Given I am authenticated for user management as an admin
    When I search client users by "USER"
    Then the user management API status should be 200
    And every returned client should match "USER" in username or email and include the default client

  @M4-API-06
  Scenario: Filter users by Inactive status
    Given I am authenticated for user management as an admin
    And at least one client account is inactive for user management
    When I filter client users by status "INACTIVE"
    Then the user management API status should be 200
    And every returned client should have status "INACTIVE"

  @M4-API-07
  Scenario: Sort users by username ascending
    Given I am authenticated for user management as an admin
    When I list client users sorted by "username" in direction "asc"
    Then the user management API status should be 200
    And the returned clients should be ordered by username ascending

  @M4-API-08
  Scenario: Reject invalid sortBy value
    Given I am authenticated for user management as an admin
    When I list client users sorted by "password" in direction "asc"
    Then the user management API status should be 400
    And the user management API response should indicate success false
    And the user management API message should start with "Invalid sortBy value. Allowed:"

  @M4-API-09
  Scenario: Reject page number below 1
    Given I am authenticated for user management as an admin
    When I list client users with page 0
    Then the user management API status should be 400
    And the user management API response should indicate success false
    And the user management API message should be "Page must be 1 or greater"

  @M4-API-11
  Scenario: Admin deactivates an Active client
    Given I am authenticated for user management as an admin
    And an active client account is selected for user management
    When I deactivate the selected client user via API
    Then the user management API status should be 200
    And the user management API response should indicate success true
    And the user management API message should be "User deactivated successfully."
    And the selected client should have status "INACTIVE" in the user list

  @M4-API-12
  Scenario: Deactivate an already Inactive client
    Given I am authenticated for user management as an admin
    And an inactive client account is selected for user management
    When I deactivate the selected client user via API
    Then the user management API status should be 409
    And the user management API response should indicate success false
    And the user management API message should be "User is already inactive"

  @M4-API-13
  Scenario: Admin activates an Inactive client
    Given I am authenticated for user management as an admin
    And an inactive client account is selected for user management
    When I activate the selected client user via API
    Then the user management API status should be 200
    And the user management API response should indicate success true
    And the user management API message should be "User activated successfully."
    And the selected client should have status "ACTIVE" in the user list

  @M4-API-14
  Scenario: Admin account cannot be deactivated
    Given I am authenticated for user management as an admin
    When I try to deactivate the admin account via API
    Then the user management API status should be 404
    And the user management API response should indicate success false
    And the user management API message should be "User not found"
    And the admin account should still be able to authenticate
