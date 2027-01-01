@api @M5
Feature: Plants API

  Scenario Outline: <id> The plant list is refused when <case>
    When I request the plant list with page <page> and size <size>
    Then the request is refused with status 400
    And the response message is <message>
    And the response contains no data

    @M5-API-01
    Examples:
      | id        | case      | page | size | message                     |
      | M5-API-01 | page is 0 | 0    | 12   | "Page must be 1 or greater" |

    @M5-API-02
    Examples:
      | id        | case             | page | size | message                     |
      | M5-API-02 | page is negative | -1   | 12   | "Page must be 1 or greater" |

    @M5-API-04
    Examples:
      | id        | case        | page | size | message                          |
      | M5-API-04 | size is 101 | 1    | 101  | "Size must be between 1 and 100" |

    @M5-API-05
    Examples:
      | id        | case      | page | size | message                          |
      | M5-API-05 | size is 0 | 1    | 0    | "Size must be between 1 and 100" |

  @M5-API-03
  Scenario: M5-API-03 The plant list is refused when page is a decimal
    When I request the plant list with page 1.5 and size 12
    Then the request is refused with status 400
    And the response has an error message
    And the response contains no data

  @M5-API-06
  Scenario: M5-API-06 The plant search ignores upper and lower case and finds part of a name
    Given these plants are in the catalog:
      | plant           | price | quantity |
      | Rose            | 10.00 | 10       |
      | Desert Rose     | 10.00 | 10       |
      | Test Plant Five | 10.00 | 5        |
    When I search the public plants API for "ROSE"
    Then the request succeeds with status 200
    And the plants returned include "Rose, Desert Rose"
    And every returned plant has "rose" in its name

  @M5-API-07
  Scenario: M5-API-07 The plant list is sorted by price from highest to lowest
    Given the catalog has at least 25 plants
    When I request the plant list sorted by "price" in the direction "desc"
    Then the request succeeds with status 200
    And at least 25 plants are returned, with prices from highest to lowest

  @M5-API-08
  Scenario: M5-API-08 The plant list is refused when the sort direction is invalid
    When I request the plant list sorted by "price" in the direction "up"
    Then the request is refused with status 400
    And the response message is "Invalid sortDir value. Allowed: asc, desc"
    And the response contains no data

  @M5-API-16
  Scenario: M5-API-16 A guest can read the details of a plant
    Given these plants are in the catalog:
      | plant           | price | quantity |
      | Test Plant Five | 10.00 | 5        |
    When I request the plant named "Test Plant Five"
    Then the request succeeds with status 200
    And the plant has the fields "id, name, categoryId, categoryName, parentCategoryName, categoryPath, price, stockStatus, stockLabel, availableQuantity, canBuy"
    And the category path is the parent category, then " > ", then the sub-category

  @M5-API-17
  Scenario: M5-API-17 A plant id that does not exist is not found
    When I request the plant with the id 99999
    Then the request is refused with status 404
    And the response message is "Plant not found"
    And the response contains no data

  @M5-API-18
  Scenario: M5-API-18 A plant with quantity 0 is out of stock and cannot be bought
    Given these plants are in the catalog:
      | plant           | price | quantity |
      | Test Plant Zero | 10.00 | 0        |
    When I request the plant named "Test Plant Zero"
    Then the request succeeds with status 200
    And the stock status is "OUT_OF_STOCK"
    And the plant cannot be bought
