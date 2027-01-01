@api @m02 @plants
Feature: Admin Plant Management API
  SRS 6.4 (plant rules) and 4.5 to 4.8 (response format, validation and lists).
  Documented names such as "M2-Mint" receive a unique tag per scenario, see M02TestDataSupport.

  @PL-API-001
  Scenario: Create a plant with valid data
    When I submit an admin plant via API named "  QA Snake Plant  " in "Succulent" with price 12.5 and quantity 10
    Then the admin plant API should respond 201 with message "Plant created successfully"
    And the returned admin plant should be:
      | name           | category  | parentCategory | price | quantity | lowStock |
      | QA Snake Plant | Succulent | Indoor         | 12.50 | 10       | false    |
    And retrieving that admin plant by ID should return the same data
