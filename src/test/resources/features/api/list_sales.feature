@api @M3
Feature: Search and filter the sales through the API

  Background:
    Given these plants are in the shop:
      | plant      | price | quantity |
      | Aloe Vera  | 12.50 | 20       |
      | Jade Plant | 8.00  | 3        |
      | Mint       | 3.20  | 4        |

  @M3-API-09
  Scenario: Searching for "ADMIN" finds the Admin sale but not the Client purchase
    Given the Admin sold 1 of "Jade Plant"
    And the Client bought 1 of "Mint"
    When the Admin searches the sales for "ADMIN"
    Then the status code is 200
    And the list shows the sale of "Jade Plant" with these values:
      | plantName  | quantity | unitPrice | totalPrice | customer |
      | Jade Plant | 1        | 8.00      | 8.00       | Admin    |
    And the list does not show the sale of "Mint"

  @M3-API-10
  Scenario: Searching for "%" finds no sales
    Given the Admin sold 1 of "Aloe Vera"
    When the Admin searches the sales for "%"
    Then the status code is 200
    And the list is empty

  @M3-API-11
  Scenario: Filtering from today to today finds the sale made today
    Given the Admin sold 1 of "Mint"
    When the Admin filters the sales from today to today
    Then the status code is 200
    And the list shows the sale of "Mint" with these values:
      | plantName | quantity | unitPrice | totalPrice | customer |
      | Mint      | 1        | 3.20      | 3.20       | Admin    |

  @M3-API-12
  Scenario: A from date after the to date is rejected
    When the Admin filters the sales from "2026-11-25" to "2026-11-24"
    Then the status code is 400
    And the message is "soldFrom must be on or before soldTo"
