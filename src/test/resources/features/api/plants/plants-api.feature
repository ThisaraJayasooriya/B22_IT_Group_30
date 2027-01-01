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

  @PL-API-002
  Scenario Outline: Create a plant at the boundary values - <boundary>
    When I submit an admin plant via API with a <length> character name, price <price> and quantity <quantity>
    Then the admin plant API should respond 201 with message "Plant created successfully"
    And the saved admin plant should keep the submitted name with price "<saved>", quantity <quantity> and lowStock <low>

    Examples:
      | boundary       | length | price    | quantity | saved    | low   |
      | minimum        | 3      | 0.01     | 0        | 0.01     | true  |
      | maximum        | 25     | 10000.00 | 500      | 10000.00 | false |
      | trailing zeros | 16     | 10.500   | 6        | 10.50    | false |

  @PL-API-003
  Scenario: Update a plant and change its category
    Given an admin plant "QA Update Me" exists in "Ferns" with price "100.00" and quantity 10
    When I update admin plant "QA Update Me" via API to name "QA Update Me", category "Herbs", price 275.5 and quantity 2
    Then the admin plant API should respond 200 with message "Plant updated successfully"
    And the returned admin plant should be:
      | name         | category | parentCategory | price  | quantity | lowStock |
      | QA Update Me | Herbs    | Outdoor        | 275.50 | 2        | true     |
    When I update admin plant "QA Update Me" via API to name "QA UPDATE ME", category "Herbs", price 275.5 and quantity 2
    Then the admin plant API should respond 200 with message "Plant updated successfully"
    And the returned admin plant should be:
      | name         | category | parentCategory | price  | quantity | lowStock |
      | QA UPDATE ME | Herbs    | Outdoor        | 275.50 | 2        | true     |
    And retrieving that admin plant by ID should return the same data

  @PL-API-004
  Scenario: Delete a plant that has no sales records
    Given an admin plant "QA Delete Me" exists in "Herbs" with price "10.00" and quantity 2
    When I delete admin plant "QA Delete Me" via API
    Then the admin plant API should respond 200 with message "Plant deleted successfully"
    And the admin plant API response should have no data
    When I retrieve admin plant "QA Delete Me" via API
    Then the admin plant API should respond 404 with message "Plant not found"
    When I list admin plants via API with:
      | search | QA Delete Me |
    Then the admin plant API list should be empty
    When I delete admin plant "QA Delete Me" via API
    Then the admin plant API should respond 404 with message "Plant not found"

  @PL-API-005
  Scenario: Block deletion of a plant with sales and allow it after the sale is deleted
    Given an admin plant "QA Sold Plant" exists in "Succulent" with price "75.00" and quantity 6
    When I sell 1 unit of admin plant "QA Sold Plant" via API
    And I delete admin plant "QA Sold Plant" via API
    Then the admin plant API should respond 409 with message "Plant cannot be deleted because it has sales records."
    And admin plant "QA Sold Plant" should still exist with quantity 5
    When I delete that plant sale via API
    Then admin plant "QA Sold Plant" should still exist with quantity 6
    When I delete admin plant "QA Sold Plant" via API
    Then the admin plant API should respond 200 with message "Plant deleted successfully"

  @PL-API-006
  Scenario: Use a non-existent plant ID on the Admin plant endpoints
    Given admin plant ID 999999 does not exist
    Then GET, PUT and DELETE for admin plant ID 999999 should each respond 404 with "Plant not found" and no data
    And no admin plant named "QA Ghost Plant" should exist

  @PL-API-007
  Scenario: Report every required field of an empty plant request
    When I submit an empty admin plant via API
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name       | Plant name is required |
      | categoryId | Category is required   |
      | price      | Price is required      |
      | quantity   | Quantity is required   |

  @PL-API-007
  Scenario: Treat a plant name of spaces only as missing
    When I submit an admin plant via API with the exact name "   "
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name | Plant name is required |
    And the submitted admin plant should not be saved

  @PL-API-007
  Scenario Outline: Validate the plant name length - <case>
    When I submit an admin plant via API with the exact name "<name>"
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name | <message> |
    And the submitted admin plant should not be saved

    Examples:
      | case          | name                       | message                                        |
      | 2 characters  | AB                         | Plant name must be between 3 and 25 characters |
      | 26 characters | QA Maximum Length Plant 56 | Plant name must be between 3 and 25 characters |

  @PL-API-008
  Scenario Outline: Validate the plant price rules - <price>
    When I submit an admin plant via API named "QA Price Check" in "Succulent" with price <price> and quantity 5
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | price | <message> |
    And the submitted admin plant should not be saved

    @regression @BUG-PL-001
    Examples: Zero
      | price | message                      |
      | 0     | Price must be greater than 0 |

    Examples: Other invalid prices
      | price    | message                                 |
      | 10000.01 | Price cannot exceed 10000.00            |
      | 12.345   | Price can have at most 2 decimal places |
      | "abc"    | Price must be a number                  |

  @PL-API-009
  Scenario Outline: Validate the plant quantity rules - <quantity>
    When I submit an admin plant via API named "QA Qty Check" in "Succulent" with price 15.00 and quantity <quantity>
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | quantity | <message> |
    And the submitted admin plant should not be saved

    Examples:
      | quantity | message                         |
      | -1       | Quantity cannot be negative     |
      | 7.5      | Quantity must be a whole number |

  @PL-API-009 @regression @BUG-PL-001
  Scenario: Report one message for each of several invalid fields, including a zero price
    When I submit an admin plant via API with the exact name "AB", price 0 and quantity -1
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name     | Plant name must be between 3 and 25 characters |
      | price    | Price must be greater than 0                   |
      | quantity | Quantity cannot be negative                    |
    And the submitted admin plant should not be saved

  @PL-API-010
  Scenario Outline: Reject an invalid category when creating a plant - <category>
    When I submit an admin plant via API named "QA Cat Check" with category ID <category>, price 20.00 and quantity 4
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | categoryId | <message> |
    And the submitted admin plant should not be saved

    Examples:
      | category | message                             |
      | Indoor   | Category must be a sub-category     |
      | 999999   | Category not found                  |
      | "abc"    | Category must be a valid category ID |

  @PL-API-010
  Scenario: Reject a main category when updating a plant
    Given the M2 seed plants exist
    When I update admin plant "M2-Mint" via API to name "M2-Mint", category "Indoor", price 95.5 and quantity 5
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | categoryId | Category must be a sub-category |
    And admin plant "M2-Mint" should be saved as "M2-Mint" in "Herbs" with price "95.50" and quantity 5

  @PL-API-011
  Scenario: Reject duplicate plant names regardless of case and surrounding spaces
    Given the M2 seed plants exist
    When I submit an admin plant via API named "m2-MINT" in "Herbs" with price 30.00 and quantity 5
    Then the admin plant API should respond 409 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name | Plant name already exists |
    When I submit an admin plant via API named " M2-Mint " in "Herbs" with price 30.00 and quantity 5
    Then the admin plant API should respond 409 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name | Plant name already exists |
    When I update admin plant "M2-Fern Sword" via API to name "M2-ALOE GEL", category "Ferns", price 640.00 and quantity 4
    Then the admin plant API should respond 409 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | name | Plant name already exists |
    And admin plant "M2-Fern Sword" should be saved as "M2-Fern Sword" in "Ferns" with price "640.00" and quantity 4
    And there should be exactly 8 M2 seed plants

  @PL-API-011 @regression @BUG-PL-001
  Scenario: Check name uniqueness only after the price rule passes
    Given the M2 seed plants exist
    When I submit an admin plant via API named "M2-Mint" in "Herbs" with price 0 and quantity 5
    Then the admin plant API should respond 400 with message "Validation failed"
    And the admin plant API errors should be exactly:
      | price | Price must be greater than 0 |

  @PL-API-012
  Scenario: Search plants and filter by category together
    Given the M2 seed plants exist
    When I list admin plants via API with:
      | search | m2-ROSE |
    Then the admin plant API should list in order:
      | M2-Rose_Red   |
      | M2-Roses Pink |
    And searching admin plants via API for the character "_" should match it literally and include only "M2-Rose_Red"
    And searching admin plants via API for the character "%" should match it literally and include only ""
    When I list admin plants via API with:
      | search   | M2-     |
      | category | Outdoor |
    Then the admin plant API should list in order:
      | M2-Basil Sweet |
      | M2-Mint        |
      | M2-Orchid      |
      | M2-Rose_Red    |
      | M2-Roses Pink  |
    When I list admin plants via API with:
      | search   | M2-   |
      | category | Herbs |
    Then the admin plant API should list in order:
      | M2-Basil Sweet |
      | M2-Mint        |
    When I list admin plants via API with:
      | search   | M2-Orchid |
      | category | Herbs     |
    Then the admin plant API list should be empty

  @PL-API-013
  Scenario: Sort the Admin plant list by default, price ascending and name descending
    Given the M2 seed plants exist
    When I list admin plants via API with:
      | search | M2- |
    Then the admin plant API should list in order:
      | M2-Aloe Gel    |
      | M2-Basil Sweet |
      | M2-Cactus Mini |
      | M2-Fern Sword  |
      | M2-Mint        |
      | M2-Orchid      |
      | M2-Rose_Red    |
      | M2-Roses Pink  |
    And the admin plant page details should be:
      | page | size | totalElements | totalPages |
      | 1    | 10   | 8             | 1          |
    When I list admin plants via API with:
      | search  | M2-   |
      | sortBy  | price |
      | sortDir | asc   |
    Then the admin plant API should list these prices in order:
      | M2-Cactus Mini | 60.00   |
      | M2-Mint        | 95.50   |
      | M2-Basil Sweet | 120.00  |
      | M2-Aloe Gel    | 220.00  |
      | M2-Rose_Red    | 400.00  |
      | M2-Roses Pink  | 400.00  |
      | M2-Fern Sword  | 640.00  |
      | M2-Orchid      | 1500.00 |
    When I list admin plants via API with:
      | search  | M2-  |
      | sortBy  | name |
      | sortDir | desc |
    Then the admin plant API should list in order:
      | M2-Roses Pink  |
      | M2-Rose_Red    |
      | M2-Orchid      |
      | M2-Mint        |
      | M2-Fern Sword  |
      | M2-Cactus Mini |
      | M2-Basil Sweet |
      | M2-Aloe Gel    |

  @PL-API-014 @regression @BUG-PL-002
  Scenario: Paginate the Admin plant list without skipping or repeating a plant
    Given the M2 seed plants exist
    Then the M2 seed plants should be paged via API with size 3 as:
      | page | names                                       | totalPages | first | last  |
      | 1    | M2-Aloe Gel, M2-Basil Sweet, M2-Cactus Mini | 3          | true  | false |
      | 2    | M2-Fern Sword, M2-Mint, M2-Orchid           | 3          | false | false |
      | 3    | M2-Rose_Red, M2-Roses Pink                  | 3          | false | true  |
      | 4    |                                             | 3          |       |       |

  @PL-API-014
  Scenario Outline: Accept the page size boundaries - size <size>
    Given the M2 seed plants exist
    When I list admin plants via API with:
      | search | M2-    |
      | size   | <size> |
    Then the admin plant API should respond 200 with message "Plants retrieved successfully"
    And the admin plant page details should be:
      | page | size   | totalElements | totalPages | returned   |
      | 1    | <size> | 8             | <pages>    | <returned> |

    Examples:
      | size | pages | returned |
      | 1    | 8     | 1        |
      | 100  | 1     | 8        |

  @PL-API-014
  Scenario Outline: Reject an invalid list parameter - <parameter>=<value>
    When I list admin plants via API with:
      | <parameter> | <value> |
    Then the admin plant API should respond 400 with message "<message>"

    Examples:
      | parameter | value | message                                              |
      | size      | 0     | Size must be between 1 and 100                       |
      | sortBy    | color | Invalid sortBy value. Allowed: name, price, quantity |
      | sortDir   | up    | Invalid sortDir value. Allowed: asc, desc            |

  @PL-API-015
  Scenario: Verify the lowStock flag around the threshold of 5
    Given the M2 seed plants exist
    When I list admin plants via API with:
      | search  | M2-      |
      | sortBy  | quantity |
      | sortDir | asc      |
    Then the admin plant API should list this stock in order:
      | M2-Orchid      | 0  | true  |
      | M2-Cactus Mini | 1  | true  |
      | M2-Roses Pink  | 3  | true  |
      | M2-Fern Sword  | 4  | true  |
      | M2-Mint        | 5  | false |
      | M2-Rose_Red    | 12 | false |
      | M2-Basil Sweet | 25 | false |
      | M2-Aloe Gel    | 40 | false |
    When I update admin plant "M2-Mint" via API to name "M2-Mint", category "Herbs", price 95.5 and quantity 4
    Then the returned admin plant should be:
      | name    | category | parentCategory | price | quantity | lowStock |
      | M2-Mint | Herbs    | Outdoor        | 95.50 | 4        | true     |
    When I update admin plant "M2-Mint" via API to name "M2-Mint", category "Herbs", price 95.5 and quantity 5
    Then the returned admin plant should be:
      | name    | category | parentCategory | price | quantity | lowStock |
      | M2-Mint | Herbs    | Outdoor        | 95.50 | 5        | false    |
