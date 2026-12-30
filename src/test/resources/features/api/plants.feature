@api
Feature: Plant management API (M2)

  Background:
    Given the admin is logged in through the API

  @M2-API-01
  Scenario: The admin creates a plant with a valid name, sub-category, price and quantity
    Given the sub-category "Succulent" under "Indoor" exists
    And no plant named "Snake Plant" exists
    When I create a plant named "Snake Plant" in "Succulent" with price "12.5" and quantity "10"
    Then the plant request returns status 201
    And the plant response message is "Plant created successfully"
    And the saved plant has name "Snake Plant", category "Succulent", price "12.50" and quantity 10


  @M2-API-02
  Scenario: A plant can be created with a price of exactly 10000.00, the maximum
    Given the sub-category "Succulent" under "Indoor" exists
    And no plant named "Golden Bonsai" exists
    When I create a plant named "Golden Bonsai" in "Succulent" with price "10000.00" and quantity "1"
    Then the plant request returns status 201
    And the plant response message is "Plant created successfully"
    And the saved plant has name "Golden Bonsai", category "Succulent", price "10000.00" and quantity 1

  Scenario Outline: A plant with one invalid value is rejected with the matching error
    Given the sub-category "<sub-category>" under "<main>" exists
    And no plant named "<name>" exists
    When I create a plant named "<name>" in "<sub-category>" with price "<price>" and quantity "<quantity>"
    Then the plant request returns status 400
    And the plant response is marked as not successful
    And the plant response message is "Validation failed"
    And the plant error for "<field>" is "<error>"
    And no other plant field has an error
    And no plant named "<name>" was saved

    @M2-API-03
    Examples: Price above the maximum
      | name          | sub-category | main   | price    | quantity | field | error                        |
      | Silver Bonsai | Succulent    | Indoor | 10000.01 | 1        | price | Price cannot exceed 10000.00 |

    @M2-API-04 @M2-BUG-001
    Examples: Price of 0
      | name       | sub-category | main   | price | quantity | field | error                        |
      | Free Plant | Succulent    | Indoor | 0     | 5        | price | Price must be greater than 0 |

    @M2-API-05
    Examples: Price with three decimal places
      | name       | sub-category | main   | price  | quantity | field | error                                   |
      | Peace Lily | Ferns        | Indoor | 10.555 | 5        | price | Price can have at most 2 decimal places |

    @M2-API-06
    Examples: Price as text
      | name         | sub-category | main   | price | quantity | field | error                  |
      | Rubber Plant | Succulent    | Indoor | abc   | 5        | price | Price must be a number |

    @M2-API-07
    Examples: Decimal quantity
      | name        | sub-category | main   | price | quantity | field    | error                           |
      | Fiddle Leaf | Succulent    | Indoor | 20    | 2.5      | quantity | Quantity must be a whole number |

    @M2-API-08
    Examples: Negative quantity
      | name     | sub-category | main    | price | quantity | field    | error                       |
      | Lavender | Herbs        | Outdoor | 6     | -1       | quantity | Quantity cannot be negative |

    @M2-API-19
    Examples: Name of 2 characters
      | name | sub-category | main    | price | quantity | field | error                                          |
      | Ab   | Herbs        | Outdoor | 5     | 5        | name  | Plant name must be between 3 and 25 characters |

    @M2-API-20
    Examples: Name of 26 characters
      | name                       | sub-category | main    | price | quantity | field | error                                          |
      | Abcdefghijklmnopqrstuvwxyz | Herbs        | Outdoor | 5     | 5        | name  | Plant name must be between 3 and 25 characters |