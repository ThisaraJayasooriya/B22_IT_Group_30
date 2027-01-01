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
