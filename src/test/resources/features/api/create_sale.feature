@api @M3
Feature: Sell a plant through the API

  Background:
    Given these plants are in the shop:
      | plant       | price | quantity |
      | Aloe Vera   | 12.50 | 20       |
      | Basil       | 4.75  | 5        |
      | Boston Fern | 15.00 | 0        |
      | Jade Plant  | 8.00  | 3        |

  @M3-API-01
  Scenario: Selling 4 Aloe Vera creates a sale with total price 50.00
    When the Admin sells 4 of "Aloe Vera"
    Then the status code is 201
    And the message is "Sale completed successfully"
    And the new sale has these values:
      | plantName | quantity | unitPrice | totalPrice | customer |
      | Aloe Vera | 4        | 12.50     | 50.00      | Admin    |
    And the sold date is in UTC

  @M3-API-02
  Scenario: Selling all 5 Basil makes the stock 0
    When the Admin sells 5 of "Basil"
    Then the status code is 201
    And the new sale has these values:
      | plantName | quantity | unitPrice | totalPrice | customer |
      | Basil     | 5        | 4.75      | 23.75      | Admin    |
    And the stock of "Basil" is 0

  Scenario Outline: Selling <quantity> <plant> is rejected
    When the Admin sells <quantity> of "<plant>"
    Then the status code is 400
    And the error for "quantity" is "<error>"
    And no sale is created
    And the stock of "<plant>" is <stock>

    @M3-API-03
    Examples: Quantity 0
      | plant | quantity | error                           | stock |
      | Basil | 0        | Quantity must be greater than 0 | 5     |

    @M3-API-04
    Examples: Quantity with decimals
      | plant     | quantity | error                           | stock |
      | Aloe Vera | 1.5      | Quantity must be a whole number | 20    |

    @M3-API-05
    Examples: One more than the stock
      | plant     | quantity | error                            | stock |
      | Aloe Vera | 21       | Only 20 items available in stock | 20    |

  @M3-API-06
  Scenario: Selling a plant that does not exist is rejected
    When the Admin sells 1 of the plant with ID 99999
    Then the status code is 400
    And the error for "plantId" is "Plant not found"
    And no sale is created

  @M3-API-07
  Scenario: Selling a plant with stock 0 is rejected
    When the Admin sells 1 of "Boston Fern"
    Then the status code is 409
    And the message is "This plant is out of stock"
    And no sale is created
    And the stock of "Boston Fern" is 0

  @M3-API-08
  Scenario: A sale keeps its unit price when the plant price changes later
    Given the Admin sold 2 of "Jade Plant"
    And the new sale has these values:
      | plantName  | quantity | unitPrice | totalPrice | customer |
      | Jade Plant | 2        | 8.00      | 16.00      | Admin    |
    When the Admin changes the price of "Jade Plant" to 9.50
    And the Admin searches the sales for "Jade"
    Then the status code is 200
    And the price of "Jade Plant" is 9.50
    And the list shows the sale of "Jade Plant" with these values:
      | plantName  | quantity | unitPrice | totalPrice | customer |
      | Jade Plant | 2        | 8.00      | 16.00      | Admin    |
