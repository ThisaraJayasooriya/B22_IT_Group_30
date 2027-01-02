@api @m01 @categories
Feature: Admin Categories API

  @TC-M1-API-01
  Scenario: Create a valid main category
    Given I am authenticated as an admin via API
    When I create a main category via API with unique prefix "Ind"
    Then the category API response status should be 201
    And the category API response should indicate success with message "Category created successfully"
    And the created category data should have the submitted name and null parentId

  @TC-M1-API-02
  Scenario: Create a valid sub-category under an existing main category
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    When I create a sub-category via API with unique prefix "Frn" under the main category
    Then the category API response status should be 201
    And the category API response should indicate success with message "Category created successfully"
    And the created category data should have the submitted name and the main category parentId

  @TC-M1-API-03
  Scenario: Trim leading/trailing spaces and validate 3-char lower boundary
    Given I am authenticated as an admin via API
    When I create a main category via API with padded 3-char name "  Ivy  "
    Then the category API response status should be 201
    And the category API response should indicate success with message "Category created successfully"
    And the created category data should have the submitted name and null parentId

  @TC-M1-API-04
  Scenario: Reject category name below minimum boundary (2 chars after trim)
    Given I am authenticated as an admin via API
    When I create a main category via API with exact raw name "  Ab  "
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "name" should be "Category name must be between 3 and 10 characters"

  @TC-M1-API-05
  Scenario: Reject category name above maximum boundary (11 chars)
    Given I am authenticated as an admin via API
    When I create a main category via API with exact raw name "TropicalPlt"
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "name" should be "Category name must be between 3 and 10 characters"

  @TC-M1-API-06
  Scenario: Reject duplicate category name (case-insensitive) under same parent
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    When I submit a lowercase duplicate of the existing main category via API
    Then the category API response status should be 409
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "name" should be "Category name already exists"

  @TC-M1-API-07
  Scenario: Enforce 2-level hierarchy (reject sub-category as parent)
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    And an existing sub-category with unique prefix "Frn" under the main category
    When I create a category via API with unique prefix "Bos" under the sub-category
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "parentId" should be "Parent category must be a main category"

  @TC-M1-API-08
  Scenario: Prevent setting a category as its own parent on update
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    When I update the main category via API setting its parentId to its own ID
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "parentId" should be "A category cannot be its own parent"

  @TC-M1-API-09
  Scenario: Prevent moving a main category with sub-categories under another category
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    And an existing sub-category with unique prefix "Frn" under the main category
    And a second existing main category with unique prefix "Out"
    When I update the main category via API setting its parentId to the second main category
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "parentId" should be "A category with sub-categories cannot be moved under another category"

  @TC-M1-API-10
  Scenario: Prevent converting a sub-category with plants into a main category
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    And an existing sub-category with unique prefix "Frn" under the main category
    And a plant exists under the sub-category
    When I update the sub-category via API setting its parentId to null
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Validation failed"
    And the category API field error for "parentId" should be "A category with plants must stay a sub-category"

  @TC-M1-API-11
  Scenario: Reject deletion of category having 1 sub-category (singular message)
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Ind"
    And an existing sub-category with unique prefix "Frn" under the main category
    When I delete the main category via API
    Then the category API response status should be 409
    And the category API response should indicate failure with message "Category cannot be deleted because it has 1 sub-category."

  @TC-M1-API-12
  Scenario: Delete an unused category successfully
    Given I am authenticated as an admin via API
    And an existing main category with unique prefix "Del"
    When I delete the main category via API
    Then the category API response status should be 200
    And the category API response should indicate success with message "Category deleted successfully"
    And the category API response should omit the data field

  @TC-M1-API-13
  Scenario: Validate pagination size upper boundary (>100) on category search
    Given I am authenticated as an admin via API
    When I list categories via API with page 1, size 101, search "ind", sortBy "name", sortDir "desc"
    Then the category API response status should be 400
    And the category API response should indicate failure with message "Size must be between 1 and 100"
