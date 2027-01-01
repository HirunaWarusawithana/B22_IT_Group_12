@api @M6
Feature: Two Clients buy the last item

  # Fails because of a known bug: the purchase does not reduce the stock, so both succeed.
  @M6-API-08 @known-bug @M3-BUG-001
  Scenario Outline: Only one of two Clients can buy the last item (run <run>)
    Given the shop sells "Mini Cactus M6" at "5.00" with a stock of 1
    And a new Client "First Buyer"
    And a new Client "Second Buyer"
    And the client is logged in through the API
    When "<starts>" and "<follows>" buy 1 of "Mini Cactus M6" at the same time
    Then one purchase succeeds and the other is rejected with status 409 and the message "This plant is out of stock"
    And the remaining stock of "Mini Cactus M6" is 0
    And exactly 1 new sale is recorded

    Examples:
      | run | starts       | follows      |
      | 1   | First Buyer  | Second Buyer |
      | 2   | First Buyer  | Second Buyer |
      | 3   | Second Buyer | First Buyer  |