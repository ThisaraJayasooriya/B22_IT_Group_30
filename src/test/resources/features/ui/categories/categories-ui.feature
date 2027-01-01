@ui @m01 @categories
Feature: Admin Categories UI

  @TC-M1-UI-01
  Scenario: Create a new main category via Admin UI
    Given I am logged in as an admin
    When I create a new main category via Admin UI with unique prefix "Out"
    Then I should be redirected to the categories list with success alert "Category created successfully"
    And the created category should appear in the categories search results as a main category

  @TC-M1-UI-02
  Scenario: Allow identical sub-category names under different parent categories
    Given I am logged in as an admin
    And two main categories exist with a sub-category under the first parent
    When I create a sub-category with the same name under the second parent via Admin UI
    Then I should be redirected to the categories list with success alert "Category created successfully"
    And both sub-categories with the same name should coexist under their respective parents

  @TC-M1-UI-03
  Scenario: Display required field error when submitting blank Category Name
    Given I am logged in as an admin
    When I submit the Add Category form with name "   "
    Then the category name validation error should be "Category name is required"

  @TC-M1-UI-04
  Scenario Outline: Accept exact boundary lengths (3 and 10 characters) on Add Category
    Given I am logged in as an admin
    When I create a boundary category of length <length> via Admin UI using sample "<sample>"
    Then I should be redirected to the categories list with success alert "Category created successfully"

    Examples:
      | length | sample     |
      | 3      | Zen        |
      | 10     | Succulents |

  @TC-M1-UI-05
  Scenario: Exclude sub-categories and self from Parent Category dropdown on Edit
    Given I am logged in as an admin
    And two main categories exist with a sub-category under the first parent
    When I open the Edit Category page for the first main category
    Then the Parent Category dropdown should include the other main category and exclude self and sub-categories
