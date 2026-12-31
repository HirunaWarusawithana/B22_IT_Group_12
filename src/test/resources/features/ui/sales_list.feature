@ui @M3
Feature: Search, filter and sort the Sales list in the Admin App

  Background:
    Given these plants are in the shop:
      | plant      | price | quantity |
      | Aloe Vera  | 12.50 | 20       |
      | Basil      | 4.75  | 5        |
      | Jade Plant | 8.00  | 3        |
      | Mint       | 3.20  | 4        |
    And the Admin is logged in to the Admin App

  @M3-UI-08
  Scenario: Searching for "admin" shows the Admin sale but not the Client purchase
    Given the Admin sold 1 of "Mint"
    And the Client bought 1 of "Aloe Vera"
    When the Admin opens the Sales list page
    And the Admin searches the Sales list for "admin"
    Then the Sales list shows this sale:
      | plant | quantity | total | customer |
      | Mint  | 1        | 3.20  | Admin    |
    And the Sales list shows no sale with customer "user"

  @M3-UI-09
  Scenario: Searching for a text that does not exist shows "No sales found"
    Given the Admin sold 1 of "Mint"
    When the Admin opens the Sales list page
    And the Admin searches the Sales list for "zzznone"
    Then the Sales list has no rows
    And the Sales list shows the text "No sales found"

  @M3-UI-10
  Scenario: The customer type "Client" shows only Client purchases
    Given the Admin sold 1 of "Basil"
    And the Client bought 1 of "Jade Plant"
    When the Admin opens the Sales list page
    Then the customer type filter shows "All"
    When the Admin selects the customer type "Client"
    Then the Sales list shows this sale:
      | plant      | quantity | total | customer |
      | Jade Plant | 1        | 8.00  | user     |
    And the Sales list shows no sale with customer "Admin"

  @M3-UI-11
  Scenario: Filtering from today to today shows the sale made today
    Given the Admin sold 1 of "Basil"
    When the Admin opens the Sales list page
    And the Admin filters the Sales list from today to today
    Then the Sales list shows this sale:
      | plant | quantity | total | customer |
      | Basil | 1        | 4.75  | Admin    |

  @M3-UI-12
  Scenario: A Sold from date after the Sold to date shows an error
    Given the Admin sold 1 of "Basil"
    When the Admin opens the Sales list page
    And the Admin tries to filter the Sales list from "2026-12-01" to "2026-11-30"
    Then the error below the Sold to field is '"Sold to" must be on or after "Sold from"'
    And the Sales list shows this sale:
      | plant | quantity | total | customer |
      | Basil | 1        | 4.75  | Admin    |

  @M3-UI-13
  Scenario: Sorting by Total price sorts the totals as numbers
    Given the Admin sold 1 of "Aloe Vera"
    And the Admin sold 1 of "Mint"
    And the Admin sold 3 of "Mint"
    When the Admin opens the Sales list page
    And the Admin sorts the Sales list by Total price ascending
    Then the Sales list shows these totals in this order:
      | 3.20  |
      | 9.60  |
      | 12.50 |

  # Fails because of a known bug: the page shows an error instead of the default list.
  @M3-UI-17 @known-bug @M3-BUG-004
  Scenario: A Sold from date that does not exist is ignored in the page address
    Given the Admin sold 1 of "Aloe Vera"
    And the Admin sold 2 of "Basil"
    When the Admin opens the Sales list page
    And the Admin opens the Sales list page with Sold from "2026-02-30" in the address
    Then the Sold from and Sold to fields are empty
    And the page shows no message
    And the Sales list shows this sale:
      | plant     | quantity | total | customer |
      | Aloe Vera | 1        | 12.50 | Admin    |
    And the Sales list shows this sale:
      | plant | quantity | total | customer |
      | Basil | 2        | 9.50  | Admin    |
