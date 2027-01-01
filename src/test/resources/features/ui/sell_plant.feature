@ui @M3
Feature: Sell a plant in the Admin App

  Background:
    Given these plants are in the shop:
      | plant       | price | quantity |
      | Aloe Vera   | 12.50 | 20       |
      | Basil       | 4.75  | 5        |
      | Boston Fern | 15.00 | 0        |
      | Jade Plant  | 8.00  | 3        |
      | Mint        | 3.20  | 4        |
    And the Admin is logged in to the Admin App
    And the Admin opens the Sell Plant page

  @M3-UI-01
  Scenario: The Plant dropdown lists only plants with stock, sorted by name
    Then the Plant dropdown lists these plants in this order:
      | Aloe Vera (Stock: 20) |
      | Basil (Stock: 5)      |
      | Jade Plant (Stock: 3) |
      | Mint (Stock: 4)       |
    And the Plant dropdown does not list "Boston Fern"

  @M3-UI-02
  Scenario: After selling 2 Jade Plant the Sales list opens with a success message
    When the Admin sells "Jade Plant (Stock: 3)" with quantity "2" on the page
    Then the Sales list page opens
    And the page shows the message "Sale completed successfully"
    And the stock of "Jade Plant" is 1

  @M3-UI-03
  Scenario: Selling 3 Aloe Vera adds a row with total price 37.50
    When the Admin sells "Aloe Vera (Stock: 20)" with quantity "3" on the page
    Then the Sales list page opens
    And the first row of the Sales list is:
      | plant     | quantity | total | customer |
      | Aloe Vera | 3        | 37.50 | Admin    |

  @M3-UI-04
  Scenario: A plant is required
    When the Admin tries to sell no plant with quantity "2"
    Then the error below the Plant field is "Plant is required"
    And there is no error below the Quantity field
    And the Admin is still on the Sell Plant page
    And no sale is created

  @M3-UI-05
  Scenario: A quantity is required
    When the Admin tries to sell "Basil (Stock: 5)" with quantity ""
    Then the error below the Quantity field is "Quantity is required"
    And there is no error below the Plant field
    And the Admin is still on the Sell Plant page
    And no sale is created

  @M3-UI-06
  Scenario: Selling more than the stock is rejected
    When the Admin tries to sell "Jade Plant (Stock: 3)" with quantity "4"
    Then the error below the Quantity field is "Only 3 items available in stock"
    And the Admin is still on the Sell Plant page
    And no sale is created
    When the Admin reloads the Sell Plant page
    Then the Plant dropdown lists these plants in this order:
      | Jade Plant (Stock: 3) |

  @M3-UI-07
  Scenario: A plant that is sold out is no longer in the Plant dropdown
    When the Admin sells "Mint (Stock: 4)" with quantity "4" on the page
    Then the Sales list page opens
    When the Admin opens the Sell Plant page
    Then the Plant dropdown does not list "Mint"
    And the Plant dropdown lists these plants in this order:
      | Aloe Vera (Stock: 20) |
      | Basil (Stock: 5)      |
      | Jade Plant (Stock: 3) |
