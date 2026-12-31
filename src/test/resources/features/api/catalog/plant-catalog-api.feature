@api @m05 @catalog
Feature: Public Plant Catalog API

  @M05_API_001
  Scenario: Retrieve default plant catalog
    When I request the default public plant catalog
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the default catalog pagination should be correct
    And the catalog plants should appear in ascending name order

  @M05_API_002
  Scenario: Search plants using a mixed-case partial name
    When I request the public plant catalog with search "FeRn"
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the catalog should contain exactly 3 plants
    And the catalog should contain the following plants in order
      | Bird Nest Fern  |
      | Boston Fern     |
      | Maidenhair Fern |

  @M05_API_003
  Scenario: Search plants with a non-matching keyword
    When I request the public plant catalog with search "XYZ999"
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the catalog content should be empty

  @M05_API_004
  Scenario: Filter plants by main category Indoor
    When I request the public plant catalog for category "Indoor"
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the catalog should contain exactly 7 plants
    And all returned plants should belong to main category "Indoor"
    And the catalog should contain the following plants in order
      | Aloe Vera       |
      | Bird Nest Fern  |
      | Boston Fern     |
      | Cactus          |
      | Echeveria       |
      | Jade Plant      |
      | Maidenhair Fern |

  @M05_API_005
  Scenario: Filter plants by sub-category Ferns
    When I request the public plant catalog for category "Ferns"
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the catalog should contain exactly 3 plants
    And all returned plants should belong to sub-category "Ferns" with matching category ID
    And the catalog should contain the following plants in order
      | Bird Nest Fern  |
      | Boston Fern     |
      | Maidenhair Fern |

  @M05_API_006
  Scenario: Sort plants by price in descending order
    When I request the public plant catalog sorted by "price" in "desc" order
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the catalog plants should appear in descending price order

  @M05_API_007
  Scenario: Retrieve second page of the plant catalog
    When I request the public plant catalog with page 2 and size 12
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the catalog should contain exactly 3 plants
    And the catalog should contain the following plants in order
      | Rose     |
      | Rosemary |
      | Thyme    |

  @M05_API_008 @negative
  Scenario: Reject page number zero
    When I request the public plant catalog with page 0
    Then the catalog response status should be 400
    And the catalog request should fail
    And the catalog validation message should contain "Page must be 1 or greater"

  @M05_API_009 @negative
  Scenario: Reject page size greater than maximum allowed
    When I request the public plant catalog with size 101
    Then the catalog response status should be 400
    And the catalog request should fail
    And the catalog validation message should contain "Size must be between 1 and 100"

  @M05_API_010
  Scenario: Retrieve nested public category hierarchy
    When I request the public plant categories
    Then the catalog response status should be 200
    And the categories request should be successful
    And the category hierarchy should match
      | Indoor  | Ferns, Succulent |
      | Outdoor | Flowering, Herbs |
