@api @m06 @registration
Feature: Client Registration API (Member 6)

  @API-M6-001
  Scenario: Verify successful client registration
    When I send a registration API request with fullName "QA Test Client", email "qatest<unique>@example.com", username "qatest<unique>", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 201
    And the API response success should be true and message should be "Registration successful. Please log in."
    And the API response should contain the created active CLIENT account without a token
