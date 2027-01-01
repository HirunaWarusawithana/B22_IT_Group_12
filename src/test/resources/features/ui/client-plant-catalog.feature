@ui @M5
Feature: Plant catalog

  Scenario Outline: <id> A plant with quantity <quantity> shows the <colour> badge <badge>
    Given these plants are in the catalog:
      | plant           | price | quantity |
      | Test Plant Zero | 10.00 | 0        |
      | Test Plant One  | 10.00 | 1        |
      | Test Plant Five | 10.00 | 5        |
    And I am on the plant catalog as a guest
    When I search for the plant <plant>
    Then the plant <plant> has the <colour> badge <badge>
    And the Buy button of <plant> is <button>

    @M5-UI-07 @known-bug @M5-BUG-001
    Examples:
      | id       | plant             | quantity | colour | badge          | button   |
      | M5-UI-07 | "Test Plant Zero" | 0        | red    | "Out of Stock" | disabled |

    @M5-UI-08
    Examples:
      | id       | plant            | quantity | colour | badge         | button  |
      | M5-UI-08 | "Test Plant One" | 1        | orange | "Only 1 left" | enabled |

    @M5-UI-09
    Examples:
      | id       | plant             | quantity | colour | badge      | button  |
      | M5-UI-09 | "Test Plant Five" | 5        | green  | "In Stock" | enabled |

  @M5-UI-10
  Scenario: M5-UI-10 Search ignores upper and lower case and finds part of a name
    Given these plants are in the catalog:
      | plant           | price | quantity |
      | Rose            | 10.00 | 10       |
      | Desert Rose     | 10.00 | 10       |
      | Test Plant Five | 10.00 | 5        |
    And I am on the plant catalog as a guest
    When I search for the plant "ROSE"
    Then the plants displayed include "Rose, Desert Rose"
    And every displayed plant has "rose" in its name

  @M5-UI-11
  Scenario: M5-UI-11 A main category without plants shows "No plants found"
    Given the category "Outdoor" is in the catalog with its sub-category "Flowering"
    And the empty main category "M5 Empty" is in the catalog
    And these plants are in the catalog:
      | plant           | price | quantity |
      | Test Plant Five | 10.00 | 5        |
    And I am on the plant catalog as a guest
    Then the category filter lists "Outdoor" with its sub-category "Flowering"
    When I filter by the category "All M5 Empty"
    Then the catalog shows the message "No plants found"

  @M5-UI-12
  Scenario: M5-UI-12 Plants are sorted by price from highest to lowest
    Given the catalog has at least 25 plants
    And I am on the plant catalog as a guest
    When I sort by "Price (high to low)"
    Then the prices of at least 25 plants go from highest to lowest
