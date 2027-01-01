@api @M3
Feature: Buy a plant through the API

  # Fails because of a known bug: the purchase does not reduce the stock.
  @M3-API-16 @known-bug @M3-BUG-001
  Scenario: Buying 3 Aloe Vera reduces the stock from 20 to 17
    Given these plants are in the shop:
      | plant     | price | quantity |
      | Aloe Vera | 12.50 | 20       |
    And the stock of "Aloe Vera" is 20
    When the Client buys 3 of "Aloe Vera"
    Then the status code is 201
    And the message is "Purchase completed successfully."
    And the stock of "Aloe Vera" is 17
