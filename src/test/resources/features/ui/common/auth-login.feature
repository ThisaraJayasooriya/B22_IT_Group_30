@ui @common @auth
Feature: Common Admin and Client login

  Scenario: Admin can log in to the Admin Dashboard
    Given I am logged in as an admin
    Then I should be on "/admin/dashboard"

  Scenario: Client can log in to the Plant Catalog
    Given I am logged in as a client
    Then I should be on "/client/plants"
