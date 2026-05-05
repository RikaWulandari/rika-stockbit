@web
Feature: Bibit Website — Search Investasi Products in Explore

  Background:
    Given the user is on the Bibit platform in a logged-in session
    And the user opens the Explore section

  @web @search-reksa-dana
  Scenario: Search for Reksa Dana products
    When the user searches for "Mandiri" in the product catalogue
    Then search results should appear for "Mandiri"
    And the number of results should exceed 0

  @web @search-saham
  Scenario: Search for Saham products
    When the user searches for "Saham" in the product catalogue
    Then search results should appear for "Saham"
    And the number of results should exceed 0

  @web @search-fund
  Scenario: Search by specific fund manager name
    When the user searches for "Schroder" in the product catalogue
    Then search results should appear for "Schroder"
    And the number of results should exceed 0

  @web @logout
  Scenario: User logout from Bibit
    Given the user is on the Bibit platform in a logged-in session
    Then the user logs out