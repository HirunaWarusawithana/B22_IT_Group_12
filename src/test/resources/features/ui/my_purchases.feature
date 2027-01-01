@ui @M6
Feature: My Purchases page

  # Fails because of a known bug: the page shows the purchase date in UTC.
  @M6-UI-05 @known-bug @M6-BUG-003
  Scenario: A new purchase is shown on My Purchases
    Given the shop sells "Aloe Vera M6" at "8.00" with a stock of 20
    And I am logged in to the Client App
    When I open the Buy Plant page of "Aloe Vera M6"
    And I enter the purchase quantity "3"
    Then the total price is "24.00"
    When I click Confirm Purchase
    Then My Purchases says "Purchase completed successfully."
    And My Purchases is open
    And the first row shows 3 of "Aloe Vera M6" at "8.00" for a total of "24.00"
    And the first row shows the current date and time in Sri Lanka

  # Fails because of a known bug: the page shows the purchases of all Clients.
  @M6-UI-11 @known-bug @M6-BUG-001
  Scenario: Each Client sees only their own purchases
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
    When "First Buyer" logs in to the Client App
    And I open My Purchases
    Then My Purchases lists only these purchases, newest first:
      | plant          | quantity |
      | Aloe Vera M6   | 2        |
      | Boston Fern M6 | 1        |
      | Aloe Vera M6   | 1        |
    When I log out from the header
    And "Second Buyer" logs in to the Client App
    And I open My Purchases
    Then My Purchases lists only these purchases, newest first:
      | plant        | quantity |
      | Aloe Vera M6 | 1        |

  # Fails because of a known bug: the page shows the purchases of all Clients.
  @M6-UI-12 @known-bug @M6-BUG-001
  Scenario: A Client without purchases sees a message
    Given a new Client "New Buyer"
    When "New Buyer" logs in to the Client App
    And I click My Purchases in the header
    Then My Purchases is open
    And My Purchases is empty, with the message "You have not made any purchases yet." and the button "Browse plants"

  @M6-UI-13
  Scenario: A purchase keeps its price when the plant price changes
    Given the shop sells "Price Change M6" at "6.00" with a stock of 10
    And I am logged in to the Client App
    When I open the Buy Plant page of "Price Change M6"
    And I enter the purchase quantity "2"
    And I click Confirm Purchase
    Then My Purchases says "Purchase completed successfully."
    And the first row shows 2 of "Price Change M6" at "6.00" for a total of "12.00"
    When the Admin changes the price of "Price Change M6" to "9.50" in a second browser
    And I open My Purchases
    Then the first row shows 2 of "Price Change M6" at "6.00" for a total of "12.00"