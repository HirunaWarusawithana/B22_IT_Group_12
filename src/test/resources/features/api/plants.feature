@api @M2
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

    @M2-API-04 @known-bug @M2-BUG-001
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

    @M2-API-09
    Scenario: A plant can be created with a quantity of 0 and is marked as low stock
        Given the sub-category "Herbs" under "Outdoor" exists
        And no plant named "Lavender" exists
        When I create a plant named "Lavender" in "Herbs" with price "6" and quantity "0"
        Then the plant request returns status 201
        And the plant response message is "Plant created successfully"
        And the saved plant is marked as low stock
        And the saved plant has name "Lavender", category "Herbs", price "6.00" and quantity 0

    @M2-API-10
    Scenario: A plant cannot be assigned to a main category
        Given the main category "Outdoor" exists
        And no plant named "Oak Sapling" exists
        When I create a plant named "Oak Sapling" in "Outdoor" with price "30" and quantity "2"
        Then the plant request returns status 400
        And the plant response is marked as not successful
        And the plant response message is "Validation failed"
        And the plant error for "categoryId" is "Category must be a sub-category"
        And no plant named "Oak Sapling" was saved

    @M2-API-11
    Scenario: A plant cannot be created with a category ID that does not exist
        Given no plant named "Cedar" exists
        When I create a plant named "Cedar" with category ID 99999, price "30" and quantity "2"
        Then the plant request returns status 400
        And the plant response is marked as not successful
        And the plant response message is "Validation failed"
        And the plant error for "categoryId" is "Category not found"
        And no plant named "Cedar" was saved

    @M2-API-12
    Scenario: An empty request body returns one required-field message for each field
        When I create a plant with an empty request body
        Then the plant request returns status 400
        And the plant response message is "Validation failed"
        And the plant errors are:
        | name       | Plant name is required |
        | categoryId | Category is required   |
        | price      | Price is required      |
        | quantity   | Quantity is required   |

    @M2-API-13
    Scenario: Filtering by a main category returns the plants of all its sub-categories
        Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
        And a plant named "Boston Fern" exists in "Ferns" under "Indoor"
        And a plant named "Basil" exists in "Herbs" under "Outdoor"
        And the main category "Indoor" exists
        When I list the plants of the main category "Indoor"
        Then the plant request returns status 200
        And the plant response message is "Plants retrieved successfully"
        And every listed plant belongs to the main category "Indoor"
        And the listed plants include "Aloe Vera"
        And the listed plants include "Boston Fern"
        And the listed plants do not include "Basil"
        And the listed plants are sorted by name

    @M2-API-14
    Scenario: A plant cannot be created with an existing name in a different letter case
        Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
        And the sub-category "Ferns" under "Indoor" exists
        When I create a plant named "aloe vera" in "Ferns" with price "9" and quantity "4"
        Then the plant request returns status 409
        And the plant response is marked as not successful
        And the plant response message is "Validation failed"
        And the plant error for "name" is "Plant name already exists"

    @M2-API-15
    Scenario: The admin can update a plant and keep its current name
        Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
        When I update the plant "Aloe Vera" with name "Aloe Vera", category "Succulent", price "13.75" and quantity "25"
        Then the plant request returns status 200
        And the plant response message is "Plant updated successfully"
        And the saved plant has name "Aloe Vera", category "Succulent", price "13.75" and quantity 25

    @M2-API-16
    Scenario: A plant that has sales records cannot be deleted
        Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
        And the plant "Aloe Vera" has been sold once
        When I delete the plant "Aloe Vera"
        Then the plant request returns status 409
        And the plant response is marked as not successful
        And the plant response message is "Plant cannot be deleted because it has sales records."
        And the plant "Aloe Vera" still exists with the name "Aloe Vera"

    @M2-API-17
    Scenario: A plant cannot be renamed to another plant's name in a different letter case
        Given a plant named "Basil" exists in "Herbs" under "Outdoor"
        And a plant named "Mint" exists in "Herbs" under "Outdoor"
        When I update the plant "Basil" with name "MINT", category "Herbs", price "4.75" and quantity "5"
        Then the plant request returns status 409
        And the plant response is marked as not successful
        And the plant response message is "Validation failed"
        And the plant error for "name" is "Plant name already exists"
        And the plant "Basil" still exists with the name "Basil"

    @M2-API-18
    Scenario: An existing plant cannot be moved to a main category
        Given a plant named "Mint" exists in "Herbs" under "Outdoor"
        And the main category "Outdoor" exists
        When I update the plant "Mint" with name "Mint", category "Outdoor", price "3.20" and quantity "4"
        Then the plant request returns status 400
        And the plant response is marked as not successful
        And the plant response message is "Validation failed"
        And the plant error for "categoryId" is "Category must be a sub-category"
        And the plant "Mint" is still in the category "Herbs"
  