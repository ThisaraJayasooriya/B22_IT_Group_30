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

  @TC-M1-UI-06
  Scenario: Update category name and verify Cancel button discards unsaved changes
    Given I am logged in as an admin
    And a single unused main category exists with unique prefix "Out"
    When I edit the category name to a new unique prefix "Gar" and click Cancel
    Then the original category name should remain unchanged in the list
    When I edit the category name to the new name and click Save
    Then I should be redirected to the categories list with success alert "Category updated successfully"
    And the updated category name should appear in the list

  @TC-M1-UI-07
  Scenario: Display 'Category not found' for non-existent category ID in Edit URL
    Given I am logged in as an admin
    When I navigate to the Edit Category page for non-existent ID 9999
    Then the Edit Category page should display "Category not found"

  @TC-M1-UI-08
  Scenario: Block deletion of category with assigned plants and show exact count
    Given I am logged in as an admin
    And a sub-category exists with 2 assigned plants
    When I attempt to delete the sub-category from the Categories UI and confirm
    Then the categories page should display alert "Category cannot be deleted because it has 2 plants."

  @TC-M1-UI-09
  Scenario: Delete an unused category and verify confirmation prompt cancel/confirm flow
    Given I am logged in as an admin
    And a single unused main category exists with unique prefix "Zen"
    When I click Delete on the unused category and cancel the confirmation dialog
    Then the unused category should still be visible in the list
    When I click Delete on the unused category and confirm the deletion
    Then the categories page should display alert "Category deleted successfully"
    And the unused category should be removed from the list

  @TC-M1-UI-10
  Scenario: Search categories by partial case-insensitive name and verify empty state
    Given I am logged in as an admin
    And a single unused main category exists with unique prefix "Fer"
    When I search for the category using an uppercase partial name on the Categories page
    Then the matching category should appear in the filtered list
    When I search for "NonExistentXYZ" on the Categories page
    Then the Categories table should display empty state "No category found"

  @TC-M1-UI-11
  Scenario: Verify parent filtering, Parent column sorting order, and 10-row pagination
    Given I am logged in as an admin
    And more than 10 categories exist including a main category with a sub-category
    When I open the Categories list page
    Then the Categories table should display 10 rows sorted by ID ascending
    When I sort the Categories table by Parent ascending
    Then main categories should appear first in the sorted list
    When I sort the Categories table by Parent descending
    Then sub-categories should appear before main categories in the sorted list
    When I filter the Categories list by the created main category
    Then only sub-categories of the created main category should be displayed

  @regression @TC-M1-UI-17 @BUG-002
  Scenario: Verify Category List "Reset" button clears the search input field
    Given I am logged in as an admin
    When I search for "zzznomatch" on the Categories page
    And I click Reset on the Categories page
    Then the Categories search input field should be empty

  @regression @TC-M1-UI-18 @BUG-003
  Scenario: Verify Category List summary line displays "Showing 1 of 1 categories" for 1 record
    Given I am logged in as an admin
    And a single unused main category exists with unique prefix "Uni"
    When I search for the unique category so exactly 1 record is returned
    Then the Categories table footer summary should display "Showing 1 of 1 categories"

  @regression @TC-M1-UI-19 @BUG-004
  Scenario: Verify Category List Parent filter dropdown removes deleted main category without reload
    Given I am logged in as an admin
    And a single unused main category exists with unique prefix "Tmp"
    When I delete the unused main category from the Categories page without reloading
    Then the deleted main category should be removed from the Parent category filter dropdown
