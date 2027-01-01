@api @m01 @categories
Feature: Admin Categories API

  @TC-M1-API-01
  Scenario: Create a valid main category
    Given I am authenticated as an admin via API
    When I create a main category via API with unique prefix "Ind"
    Then the category API response status should be 201
    And the category API response should indicate success with message "Category created successfully"
    And the created category data should have the submitted name and null parentId
