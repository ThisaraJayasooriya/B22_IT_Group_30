@ui @m06 @registration
Feature: Client Registration UI (Member 6)

  @UI-M6-001
  Scenario: Register a valid new client account
    Given I open the client registration page as a guest
    When I submit a valid registration form with fullName "Green Garden Client", email "m6ui01<unique>@example.com", username "m6ui01<unique>", password "Green123A", confirmPassword "Green123A"
    Then I should be on "/client/login"
    And the client login page should display the alert "Registration successful. Please log in."

  @UI-M6-002
  Scenario: Reject a one-character full name
    Given I open the client registration page as a guest
    When I submit the registration form with fullName "A", email "m6ui02<unique>@example.com", username "m6ui02<unique>", password "Green123A", confirmPassword "Green123A"
    Then I should remain on the registration page and see error "Full name must be between 2 and 50 characters" for field "fullName"

  @UI-M6-003
  Scenario: Reject empty email
    Given I open the client registration page as a guest
    When I submit the registration form with fullName "Green Garden Client", email "", username "m6ui03<unique>", password "Green123A", confirmPassword "Green123A"
    Then I should remain on the registration page and see error "Email is required" for field "email"

  @UI-M6-004
  Scenario: Reject invalid username characters
    Given I open the client registration page as a guest
    When I submit the registration form with fullName "Green Garden Client", email "m6ui04<unique>@example.com", username "m6-ui04", password "Green123A", confirmPassword "Green123A"
    Then I should remain on the registration page and see error "Username can only contain letters, numbers and underscores" for field "username"

  @UI-M6-005
  Scenario: Reject seven-character password
    Given I open the client registration page as a guest
    When I submit the registration form with fullName "Green Garden Client", email "m6ui05<unique>@example.com", username "m6ui05<unique>", password "Abc1234", confirmPassword "Abc1234"
    Then I should remain on the registration page and see error "Password must be between 8 and 20 characters" for field "password"

  @UI-M6-006
  Scenario: Reject password without uppercase letter
    Given I open the client registration page as a guest
    When I submit the registration form with fullName "Green Garden Client", email "m6ui06<unique>@example.com", username "m6ui06<unique>", password "garden123", confirmPassword "garden123"
    Then I should remain on the registration page and see error "Password must contain at least one uppercase letter, one lowercase letter and one number" for field "password"

  @UI-M6-007
  Scenario: Reject empty confirmation password
    Given I open the client registration page as a guest
    When I submit the registration form with fullName "Green Garden Client", email "m6ui07<unique>@example.com", username "m6ui07<unique>", password "Green123A", confirmPassword ""
    Then I should remain on the registration page and see error "Please confirm your password" for field "confirmPassword"

  @UI-M6-008
  Scenario: Mask password and confirmation input
    Given I open the client registration page as a guest
    When I enter password "GardenSecure9" and confirm password "GardenSecure9" on the registration page
    Then both registration password fields should mask their input
