@ui @m04 @users
Feature: Admin User Management UI

  @M4-UI-01
  Scenario: Admin views the client user list
    Given I am logged in as an admin
    When I open the Admin User Management page
    Then the user management table should show columns "Username, Full Name, Email, Registered Date, Status, Action"
    And the user management table should show at most 10 client rows excluding admin
    And the default user management sort should be "registeredDate" "descending"

  @M4-UI-02
  Scenario: Status badges and available action match user status
    Given at least one active and one inactive client exist for UI testing
    And I am logged in as an admin
    When I open the Admin User Management page
    Then the active client should show a green "Active" badge with a "Deactivate" button
    And the inactive client should show a grey "Inactive" badge with an "Activate" button

  @M4-UI-03
  Scenario: Search by partial username case-insensitive
    Given I am logged in as an admin
    When I open the Admin User Management page
    And I search the user management table for "USE"
    Then all visible user rows should match "USE" in username or email

  @M4-UI-04
  Scenario: Search by partial email
    Given I am logged in as an admin
    When I open the Admin User Management page
    And I search the user management table for "QATRAINING"
    Then all visible user rows should match "QATRAINING" in username or email

  @M4-UI-05
  Scenario: Search with no matching user
    Given I am logged in as an admin
    When I open the Admin User Management page
    And I search the user management table for "zzzzzz"
    Then the user management empty message should be "No users found"

  @M4-UI-06
  Scenario: Filter users by status
    Given at least one active and one inactive client exist for UI testing
    And I am logged in as an admin
    When I open the Admin User Management page
    Then the default user status filter should be "ALL"
    When I select the user status filter "INACTIVE"
    Then all visible user rows should display status badge "Inactive"
    When I select the user status filter "ACTIVE"
    Then all visible user rows should display status badge "Active"
    When I select the user status filter "ALL"
    Then the user management table should contain both "Active" and "Inactive" rows

  @M4-UI-07
  Scenario: Sort by Username ascending then descending
    Given I am logged in as an admin
    When I open the Admin User Management page
    Then the default user management sort should be "registeredDate" "descending"
    When I click the "Username" column header to sort users
    Then the visible usernames should be sorted "asc"
    When I click the "Username" column header to sort users
    Then the visible usernames should be sorted "desc"

  @M4-UI-08
  Scenario: Paginate more than 10 client accounts
    Given at least 11 client accounts exist in the system
    And I am logged in as an admin
    When I open the Admin User Management page
    Then user list page 1 should display 10 rows and pagination should be visible
    When I navigate to user list page "2"
    Then user list page 2 should display the remaining client rows

  @M4-UI-09
  Scenario: Deactivate a client and confirm
    Given the default client is active for UI deactivation testing
    And I am logged in as an admin
    When I open the Admin User Management page
    And I search the user management table for "user"
    And I click Deactivate for the default client
    Then the deactivation confirmation dialog should ask to deactivate the default client
    When I confirm deactivation in the dialog
    Then the user management alert should be "User deactivated successfully."
    And the default client row should show status "Inactive" with a "Activate" button

  @M4-UI-10 @regression @BUG-001
  Scenario Outline: Dismissing deactivate user dialog must not deactivate the client
    Given the default client is active for UI deactivation testing
    And I am logged in as an admin
    When I open the Admin User Management page
    And I search the user management table for "user"
    And I click Deactivate for the default client
    And I dismiss the deactivation dialog using "<dismissMethod>"
    Then no deactivate API call should be sent and the default client should remain Active

    Examples:
      | dismissMethod |
      | Cancel        |
      | Close         |
      | Escape        |

  @M4-UI-11
  Scenario: Activate a client without a confirmation prompt
    Given the default client is inactive for UI activation testing
    And I am logged in as an admin
    When I open the Admin User Management page
    And I search the user management table for "user"
    And I click Activate for the default client
    Then no confirmation dialog should appear during activation
    And the user management alert should be "User activated successfully."
    And the default client row should show status "Active" with a "Deactivate" button

  @M4-UI-16 @regression @BUG-002
  Scenario: Admin App header displays correct product name spelling
    Given I am logged in as an admin
    When I open the Admin User Management page
    Then the Admin App top bar brand text should be "QA Training App · Admin"
