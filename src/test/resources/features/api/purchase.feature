@api @M6
Feature: Buying a plant

  # Fails because of a known bug: the purchase does not reduce the stock.
  @M6-API-03 @known-bug @M3-BUG-001
  Scenario: A purchase reduces the stock by the quantity bought
    Given the shop sells "Aloe Vera M6" at "8.00" with a stock of 20
    And the client is logged in through the API
    And the remaining stock of "Aloe Vera M6" is 20
    When I buy 2 of "Aloe Vera M6"
    Then the purchase response has status 201 and the message "Purchase completed successfully."
    And the purchase shows 2 of "Aloe Vera M6" at "8.00" for a total of "16.00"
    And the purchase date is in UTC
    And the remaining stock of "Aloe Vera M6" is 18

  @M6-API-04
  Scenario: A quantity above the available stock is rejected
    Given the shop sells "Mini Cactus M6" at "5.00" with a stock of 3
    And the client is logged in through the API
    When I buy 4 of "Mini Cactus M6"
    Then the purchase response has status 400 and the message "Validation failed"
    And the purchase error for the quantity is "Only 3 items available in stock"
    And the remaining stock of "Mini Cactus M6" is 3
    And no purchase or sale was created

  @M6-API-05
  Scenario: A plant that is out of stock cannot be bought
    Given the shop sells "Rare Orchid M6" at "20.00" with a stock of 0
    And the client is logged in through the API
    When I buy 1 of "Rare Orchid M6"
    Then the purchase response has status 409 and the message "This plant is out of stock"
    And the remaining stock of "Rare Orchid M6" is 0
    And no purchase or sale was created

  @M6-API-06
  Scenario: A quantity of 0 is rejected
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And the client is logged in through the API
    When I buy 0 of "Boston Fern M6"
    Then the purchase response has status 400 and the message "Validation failed"
    And the purchase error for the quantity is "Quantity must be greater than 0"
    And the remaining stock of "Boston Fern M6" is 10
    And no purchase or sale was created

  @M6-API-07
  Scenario: A purchase without a quantity is rejected
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And the client is logged in through the API
    When I try to buy "Boston Fern M6" without a quantity
    Then the purchase response has status 400 and the message "Validation failed"
    And the purchase error for the quantity is "Quantity is required"
    And the remaining stock of "Boston Fern M6" is 10
    And no purchase or sale was created