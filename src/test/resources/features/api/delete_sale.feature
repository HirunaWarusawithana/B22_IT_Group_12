@api @M3
Feature: Delete a sale through the API

  Background:
    Given these plants are in the shop:
      | plant | price | quantity |
      | Basil | 4.75  | 5        |
      | Mint  | 3.20  | 4        |

  @M3-API-14
  Scenario: Deleting a sale of 2 Basil puts the stock back to 5
    Given the Admin sold 2 of "Basil"
    And the stock of "Basil" is 3
    When the Admin deletes the sale of "Basil"
    Then the status code is 200
    And the message is "Sale deleted successfully"
    And the stock of "Basil" is 5

  @M3-API-15
  Scenario: Deleting the same sale a second time returns 404
    Given the Admin sold 1 of "Mint"
    When the Admin deletes the sale of "Mint"
    Then the status code is 200
    When the Admin deletes the sale of "Mint"
    Then the status code is 404
    And the message is "Sale not found"
    And the stock of "Mint" is 4
