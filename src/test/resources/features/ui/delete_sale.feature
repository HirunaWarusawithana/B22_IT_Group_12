@ui @M3
Feature: Delete a sale in the Admin App

  Background:
    Given these plants are in the shop:
      | plant      | price | quantity |
      | Basil      | 4.75  | 5        |
      | Jade Plant | 8.00  | 3        |
    And the Admin is logged in to the Admin App

  @M3-UI-14
  Scenario: Cancelling the delete prompt keeps the sale
    Given the Admin sold 2 of "Basil"
    When the Admin opens the Sales list page
    And the Admin clicks Delete on the sale of "Basil" with quantity "2"
    Then the delete prompt asks 'Are you sure you want to delete the sale of 2 × "Basil" to Admin? The quantity will be returned to stock.'
    When the Admin cancels the delete
    Then the Sales list shows this sale:
      | plant | quantity | total | customer |
      | Basil | 2        | 9.50  | Admin    |
    When the Admin opens the Sell Plant page
    Then the Plant dropdown lists these plants in this order:
      | Basil (Stock: 3) |

  @M3-UI-15
  Scenario: Confirming the delete prompt removes the sale and puts the stock back
    Given the Admin sold 2 of "Jade Plant"
    When the Admin opens the Sales list page
    And the Admin clicks Delete on the sale of "Jade Plant" with quantity "2"
    Then the delete prompt asks 'Are you sure you want to delete the sale of 2 × "Jade Plant" to Admin? The quantity will be returned to stock.'
    When the Admin confirms the delete
    Then the page shows the message "Sale deleted successfully"
    And the deleted sale is no longer in the Sales list
    When the Admin opens the Sell Plant page
    Then the Plant dropdown lists these plants in this order:
      | Jade Plant (Stock: 3) |
