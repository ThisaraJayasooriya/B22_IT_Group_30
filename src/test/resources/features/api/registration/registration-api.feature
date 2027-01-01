@api @m06 @registration
Feature: Client Registration API (Member 6)

  @API-M6-001
  Scenario: Verify successful client registration
    When I send a registration API request with fullName "QA Test Client", email "qatest<unique>@example.com", username "qatest<unique>", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 201
    And the API response success should be true and message should be "Registration successful. Please log in."
    And the API response should contain the created active CLIENT account without a token

  @API-M6-002
  Scenario: Verify registration with empty Full Name
    When I send a registration API request with fullName "", email "emptyname<unique>@example.com", username "emptyname<unique>", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "fullName" should be "Full name is required"

  @API-M6-003
  Scenario: Verify registration with invalid email format
    When I send a registration API request with fullName "QA Test Client", email "invalid-email", username "invalidemail<unique>", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "email" should be "Please enter a valid email address"

  @API-M6-004
  Scenario: Verify registration with username shorter than minimum length
    When I send a registration API request with fullName "QA Test Client", email "shortuser<unique>@example.com", username "abc", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "username" should be "Username must be between 4 and 20 characters"

  @API-M6-005
  Scenario: Verify registration with username longer than maximum length
    When I send a registration API request with fullName "QA Test Client", email "longuser<unique>@example.com", username "abcdefghijklmnopqrstu", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "username" should be "Username must be between 4 and 20 characters"

  @API-M6-006
  Scenario: Verify registration with a duplicate username
    Given a client account is already registered via API for duplicate checks
    When I send a registration API request reusing the existing username with a new email
    Then the API response status should be 409
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "username" should be "Username is already taken"

  @API-M6-007
  Scenario: Verify registration with a duplicate email
    Given a client account is already registered via API for duplicate checks
    When I send a registration API request reusing the existing email with a new username
    Then the API response status should be 409
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "email" should be "Email is already registered"

  @API-M6-008
  Scenario: Verify registration with mismatched passwords
    When I send a registration API request with fullName "QA Password Test", email "pwdtest<unique>@example.com", username "pwdtest<unique>", password "TestPass@123", confirmPassword "TestPass@124"
    Then the API response status should be 400
    And the API response success should be false and message should be "Validation failed"
    And the API validation error for field "confirmPassword" should be "Passwords do not match"

  @regression @API-M6-016 @BUG-M6-002
  Scenario: Verify newly API-registered client account can log in via API
    When I send a registration API request with fullName "QA Reg Login Client", email "reglogin<unique>@example.com", username "reglogin<unique>", password "TestPass@123", confirmPassword "TestPass@123"
    Then the API response status should be 201
    When I log in via the client login API using the newly registered credentials
    Then the API response status should be 200
    And the API response success should be true and message should be "Login successful"
    And the API response should contain a non-empty auth token
