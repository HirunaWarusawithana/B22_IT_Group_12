@ui @M6
Feature: Changes in another browser

 # Fails because of a known bug: the purchase does not reduce the stock.
  @M6-UI-10 @known-bug @M3-BUG-001
  Scenario: A purchase is rejected when the stock changed after the page was opened
    Given the shop sells "Stale Stock M6" at "4.00" with a stock of 3
    And a new Client "Second Buyer"
    And I am logged in to the Client App
    When I open the Buy Plant page of "Stale Stock M6"
    And I enter the purchase quantity "3"
    And "Second Buyer" buys 2 of "Stale Stock M6" in a second browser
    Then the shop now has 1 of "Stale Stock M6"
    When I click Confirm Purchase
    Then the error below the purchase quantity is "Only 1 items available in stock", shown in red
    And the page now shows an available stock of "1"
    And the Buy Plant page of "Stale Stock M6" is open
    And the shop still has 1 of "Stale Stock M6"

  @M6-UI-15
  Scenario: A Client is logged out when an Admin deactivates the account
    Given a new Client "Leaving Buyer"
    And "Leaving Buyer" logs in to the Client App
    When the Admin deactivates "Leaving Buyer" in a second browser
    And I click My Purchases in the header
    Then I am logged out and the login page says "Your account is inactive. Please contact support."