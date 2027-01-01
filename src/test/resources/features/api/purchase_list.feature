@api @M6
Feature: Purchase list of a Client

  # Fails because of a known bug: the list shows the purchases of all Clients.
  @M6-API-09 @known-bug @M6-BUG-001
  Scenario: A Client sees only their own purchases
    Given the shop sells "Aloe Vera M6" at "8.00" with a stock of 20
    And the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    And a new Client "First Buyer" who bought:
      | plant          | quantity |
      | Aloe Vera M6   | 1        |
      | Boston Fern M6 | 1        |
      | Aloe Vera M6   | 2        |
    And a new Client "Second Buyer" who bought:
      | plant        | quantity |
      | Aloe Vera M6 | 1        |
    When "First Buyer" requests their purchase list
    Then the list shows only the 3 purchases of "First Buyer"