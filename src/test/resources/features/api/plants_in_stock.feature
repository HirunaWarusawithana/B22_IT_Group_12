@api @M3
Feature: List the plants in stock through the API

  @M3-API-13
  Scenario: Only plants with stock are listed, sorted by name
    Given these plants are in the shop:
      | plant       | price | quantity |
      | Mint        | 3.20  | 4        |
      | Boston Fern | 15.00 | 0        |
      | Jade Plant  | 8.00  | 3        |
      | Aloe Vera   | 12.50 | 20       |
      | Basil       | 4.75  | 5        |
    When the Admin asks for the plants in stock
    Then the status code is 200
    And the in-stock list shows these plants in this order:
      | Aloe Vera (Stock: 20) |
      | Basil (Stock: 5)      |
      | Jade Plant (Stock: 3) |
      | Mint (Stock: 4)       |
    And the in-stock list does not show "Boston Fern"
    And every plant in the in-stock list has stock above 0
