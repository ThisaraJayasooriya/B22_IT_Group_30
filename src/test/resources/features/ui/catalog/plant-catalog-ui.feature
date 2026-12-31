@ui @m05 @catalog
Feature: Plant Catalog UI

  @M05_UI_001
  Scenario: Display plant card information
    Given I open the public plant catalog
    When I search the catalog for "Aloe Vera"
    Then the catalog plant name should be "Aloe Vera"
    And the displayed category should be "Indoor > Succulent"
    And the displayed price should be "500.00"
    And the stock badge should display "Only 3 left"
    And the stock badge should be orange
    And the Buy button should be enabled

  @M05_UI_002
  Scenario: Display default pagination with 12 plants on page 1 and 3 on page 2
    Given I open the public plant catalog
    Then the active catalog page number should be 1
    And the catalog page should display 12 plant cards
    And the catalog page should display the following plants in order
      | Aloe Vera       |
      | Basil           |
      | Bird Nest Fern  |
      | Boston Fern     |
      | Cactus          |
      | Echeveria       |
      | Hibiscus        |
      | Jade Plant      |
      | Jasmine         |
      | Lavender        |
      | Maidenhair Fern |
      | Mint            |
    When I navigate to catalog page 2
    Then the active catalog page number should be 2
    And the catalog page should display 3 plant cards
    And the catalog page should display the following plants in order
      | Rose     |
      | Rosemary |
      | Thyme    |

  @M05_UI_003
  Scenario: Search plants using a mixed-case keyword
    Given I open the public plant catalog
    When I search the catalog for "FeRn"
    Then the catalog page should display 3 plant cards
    And the catalog page should display the following plants in order
      | Bird Nest Fern  |
      | Boston Fern     |
      | Maidenhair Fern |

  @M05_UI_004
  Scenario: Display empty state message when no plants match search
    Given I open the public plant catalog
    When I search the catalog for "XYZ999"
    Then the catalog empty state message "No plants found" should be displayed

  @M05_UI_005
  Scenario: Display parent and child category hierarchy in category filter dropdown
    Given I open the public plant catalog
    Then the category filter dropdown should display the following hierarchy
      | Indoor  | Ferns, Succulent |
      | Outdoor | Flowering, Herbs |

  @M05_UI_006
  Scenario: Filter catalog by main category Indoor
    Given I open the public plant catalog
    When I filter the catalog by category "Indoor"
    Then the catalog page should display 7 plant cards
    And all displayed plant cards should belong to main category "Indoor"
    And the catalog page should display the following plants in order
      | Aloe Vera       |
      | Bird Nest Fern  |
      | Boston Fern     |
      | Cactus          |
      | Echeveria       |
      | Jade Plant      |
      | Maidenhair Fern |

  @M05_UI_007
  Scenario: Filter catalog by sub-category Herbs
    Given I open the public plant catalog
    When I filter the catalog by category "Herbs"
    Then the catalog page should display 4 plant cards
    And all displayed plant cards should display category path "Outdoor > Herbs"
    And the catalog page should display the following plants in order
      | Basil    |
      | Mint     |
      | Rosemary |
      | Thyme    |

  @M05_UI_008
  Scenario: Sort catalog by descending price across two pages
    Given I open the public plant catalog
    When I sort the catalog by "Price (high to low)"
    Then the catalog page should display 12 plant cards
    And the displayed plant prices across pages 1 and 2 should be in descending order

  @M05_UI_009
  Scenario: Display red out-of-stock badge and disabled Buy button for zero-stock plant
    Given the plant "Cactus" exists with quantity 0
    And I open the public plant catalog
    When I search the catalog for "Cactus"
    Then the catalog plant name should be "Cactus"
    And the stock badge should display "Out of Stock"
    And the stock badge should be red
    And the Buy button should be disabled

  @M05_UI_010
  Scenario: Display orange Only 1 left badge for single remaining low-stock plant
    Given the plant "Basil" exists with quantity 1
    And I open the public plant catalog
    When I search the catalog for "Basil"
    Then the catalog plant name should be "Basil"
    And the stock badge should display "Only 1 left"
    And the stock badge should be orange
    And the Buy button should be enabled
