@ui @M6
Feature: Buy Plant page

  @M6-UI-03
  Scenario: The page shows the plant, quantity 1 and the total price
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And I am logged in to the Client App
    When I open the Buy Plant page of "Boston Fern M6"
    Then the Buy Plant page of "Boston Fern M6" is open
    And the unit price is "12.50" and the available stock is "10"
    And the purchase quantity is "1"
    And the total price is "12.50"
    And I can confirm the purchase

  @M6-UI-04
  Scenario: The total price follows the quantity
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And I am logged in to the Client App
    When I open the Buy Plant page of "Boston Fern M6"
    Then the Buy Plant page of "Boston Fern M6" is open
    And the purchase quantity is "1"
    When I enter the purchase quantity "3"
    Then the total price is "37.50"
    When I enter the purchase quantity "8"
    Then the total price is "100.00"

  @M6-UI-06
  Scenario: A quantity above the available stock is not sent
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And I am logged in to the Client App
    When I open the Buy Plant page of "Boston Fern M6"
    And I enter the purchase quantity "11"
    And I click Confirm Purchase
    Then the error below the purchase quantity is "Only 10 items available in stock", shown in red
    And no purchase was sent to the server
    And the Buy Plant page of "Boston Fern M6" is open
    And the shop still has 10 of "Boston Fern M6"

  # Fails because of a known bug: the page says "Quantity must be at least 1".
  @M6-UI-07 @known-bug @M6-BUG-002
  Scenario: A quantity of 0 is not sent
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And I am logged in to the Client App
    When I open the Buy Plant page of "Boston Fern M6"
    And I enter the purchase quantity "0"
    And I click Confirm Purchase
    Then the error below the purchase quantity is "Quantity must be greater than 0", shown in red
    And no purchase was sent to the server

  @M6-UI-08
  Scenario: An empty quantity is not sent
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And I am logged in to the Client App
    When I open the Buy Plant page of "Boston Fern M6"
    And I enter the purchase quantity ""
    And I click Confirm Purchase
    Then the error below the purchase quantity is "Quantity is required", shown in red
    And no purchase was sent to the server

  @M6-UI-09
  Scenario: A plant that is out of stock cannot be bought
    Given the shop sells "Rare Orchid M6" at "20.00" with a stock of 0
    And I am logged in to the Client App
    When I open the Buy Plant page of "Rare Orchid M6"
    Then the Buy Plant page of "Rare Orchid M6" is open
    And a yellow banner in the card says "This plant is out of stock"
    And I cannot confirm the purchase