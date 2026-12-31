@api @M6
Feature: Buy-info of a plant

  @M6-API-01
  Scenario: A Client sees the details and exact stock of a plant that is in stock
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And the client is logged in through the API
    When I request the buy-info of "Boston Fern M6"
    Then the purchase response has status 200 and the message "Purchase details retrieved successfully"
    And the buy-info shows "Boston Fern M6" at "12.50" with a stock of 10

  @M6-API-02
  Scenario: The buy-info of a plant that does not exist is not found
    Given the client is logged in through the API
    When I request the buy-info of the plant with ID 999999
    Then the purchase response has status 404 and the message "Plant not found"
    And the purchase response contains no data