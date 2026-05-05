@android
Feature: SauceDemo Android App — Core User Journeys

  Background:
    Given the SauceDemo app is open on the login screen

  @android @login
  Scenario: Successful login with registered account
    When the user logs in with registered credentials
    Then the product catalog should be displayed

  @android @purchase
  Scenario: Purchase Sauce Labs Backpack in Blue, quantity 2
    When the user logs in with registered credentials
    Then the product catalog should be displayed
    When the user opens the item "Sauce Labs Backpack"
    And the user selects the Blue colour variant
    And the user sets the quantity to 2
    And the user taps Add to Cart
    And the user navigates to the cart
    Then the cart should include "Sauce Labs Backpack"
    And the first cart item quantity should equal 2

  @android @sort
  Scenario: Sort catalog by product name — Z to A
    When the user logs in with registered credentials
    Then the product catalog should be displayed
    When the user sorts the catalog by Name descending
    Then the catalog items should appear in reverse alphabetical order

  @android @sort
  Scenario: Sort catalog by price — cheapest first
    When the user logs in with registered credentials
    Then the product catalog should be displayed
    When the user sorts the catalog by Price ascending
    Then the catalog items should appear from cheapest to most expensive
