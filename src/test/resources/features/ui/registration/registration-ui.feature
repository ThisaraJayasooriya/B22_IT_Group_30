@ui @m06 @registration
Feature: Client Registration UI (Member 6)

  @UI-M6-001
  Scenario: Register a valid new client account
    Given I open the client registration page as a guest
    When I submit a valid registration form with fullName "Green Garden Client", email "m6ui01<unique>@example.com", username "m6ui01<unique>", password "Green123A", confirmPassword "Green123A"
    Then I should be on "/client/login"
    And the client login page should display the alert "Registration successful. Please log in."
