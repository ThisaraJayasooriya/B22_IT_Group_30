@ui @m06 @buyplant
Feature: Buy Plant UI (Member 6)

  @UI-M6-009
  Scenario: Display Buy Plant details and recalculate total
    Given a plant fixture exists with price 15.75 and stock 8
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    Then the Buy Plant page should show the fixture name, unit price "15.75", available stock "8", quantity "1" and total "15.75"
    When I enter purchase quantity "4" on the Buy Plant page
    Then the Buy Plant total price should display "63.00"

  @regression @UI-M6-010 @BUG-M6-001
  Scenario: Purchase exactly the available stock
    Given a plant fixture exists with price 9.50 and stock 2
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I enter purchase quantity "2" on the Buy Plant page
    Then the Buy Plant total price should display "19.00"
    When I confirm the purchase and wait for My Purchases
    Then I should be on "/client/purchases"
    And the My Purchases page should display the success alert "Purchase completed successfully."
    And admin sales should include the new purchase for the client
    And the fixture plant available stock via API should be 0

  @UI-M6-011
  Scenario: Reject empty purchase quantity
    Given a plant fixture exists with price 15.75 and stock 8
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I clear the purchase quantity on the Buy Plant page
    And I click Confirm Purchase on the Buy Plant page
    Then I should remain on the Buy Plant page and see quantity validation error "Quantity is required"
    And the fixture plant stock and admin sales count should remain unchanged

  @UI-M6-012
  Scenario: Reject decimal purchase quantity
    Given a plant fixture exists with price 15.75 and stock 8
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I enter purchase quantity "2.5" on the Buy Plant page
    And I click Confirm Purchase on the Buy Plant page
    Then I should remain on the Buy Plant page and see quantity validation error "Quantity must be a whole number"
    And the fixture plant stock and admin sales count should remain unchanged

  @UI-M6-013
  Scenario: Reject purchase when stock drops after page load
    Given a plant fixture exists with price 15.75 and stock 6
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I enter purchase quantity "5" on the Buy Plant page
    And another session sells 4 units of the fixture plant via Admin API
    And I click Confirm Purchase on the Buy Plant page
    Then I should remain on the Buy Plant page and see quantity validation error "Only 2 items available in stock"
    And the fixture plant available stock via API should be 2

  @UI-M6-014
  Scenario: Disable purchase for out-of-stock plant
    Given a plant fixture exists with price 20.00 and stock 0
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    Then the Buy Plant page should display out-of-stock message "This plant is out of stock" with Confirm Purchase disabled

  @UI-M6-015
  Scenario: Cancel purchase and return to details
    Given a plant fixture exists with price 15.75 and stock 8
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I enter purchase quantity "3" on the Buy Plant page
    And I click Cancel on the Buy Plant page
    Then I should be redirected to the fixture Plant Details page
    And the fixture plant stock and admin sales count should remain unchanged

  @regression @UI-M6-016 @BUG-M6-003
  Scenario: Calculate correct total price when purchase quantity is 10
    Given a plant fixture exists with price 12.50 and stock 12
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I enter purchase quantity "10" on the Buy Plant page
    Then the Buy Plant total price should display "125.00"

  @regression @UI-M6-017 @BUG-M6-004
  Scenario: Display SRS validation message when purchase quantity is zero
    Given a plant fixture exists with price 12.50 and stock 10
    And I am logged in as a client
    When I open the Buy Plant page for the fixture plant
    And I enter purchase quantity "0" on the Buy Plant page
    And I click Confirm Purchase on the Buy Plant page
    Then I should remain on the Buy Plant page and see quantity validation error "Quantity must be greater than 0"
