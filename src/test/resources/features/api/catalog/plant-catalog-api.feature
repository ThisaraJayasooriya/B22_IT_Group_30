@api @m05 @catalog
Feature: Public Plant Catalog API

  @M05_API_001
  Scenario: Retrieve default plant catalog
    When I request the default public plant catalog
    Then the catalog response status should be 200
    And the catalog request should be successful
    And the default catalog pagination should be correct
    And the catalog plants should appear in ascending name order