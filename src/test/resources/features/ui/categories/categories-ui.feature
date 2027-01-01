@ui @m01 @categories
Feature: Admin Categories UI

  @TC-M1-UI-01
  Scenario: Create a new main category via Admin UI
    Given I am logged in as an admin
    When I create a new main category via Admin UI with unique prefix "Out"
    Then I should be redirected to the categories list with success alert "Category created successfully"
    And the created category should appear in the categories search results as a main category
