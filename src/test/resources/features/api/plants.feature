@api
Feature: Plant management API (M2)

  Background:
    Given the admin is logged in through the API

  @M2-API-01
  Scenario: The admin creates a plant with a valid name, sub-category, price and quantity
    Given the sub-category "Succulent" under "Indoor" exists
    And no plant named "Snake Plant" exists
    When I create a plant named "Snake Plant" in "Succulent" with price "12.5" and quantity "10"
    Then the plant request returns status 201
    And the plant response message is "Plant created successfully"
    And the saved plant has name "Snake Plant", category "Succulent", price "12.50" and quantity 10