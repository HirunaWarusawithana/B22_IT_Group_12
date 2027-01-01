@ui
Feature: Plant catalog

  Scenario Outline: <id> A plant with quantity <quantity> shows the <colour> badge <badge>
    Given I am on the plant catalog as a guest
    When I search for the plant <plant>
    Then the plant <plant> has the <colour> badge <badge>
    And the Buy button of <plant> is <button>

    @known-bug @M5-BUG-001
    Examples:
      | id       | plant             | quantity | colour | badge          | button   |
      | M5-UI-07 | "Test Plant Zero" | 0        | red    | "Out of Stock" | disabled |

    Examples:
      | id       | plant             | quantity | colour | badge         | button  |
      | M5-UI-08 | "Test Plant One"  | 1        | orange | "Only 1 left" | enabled |
      | M5-UI-09 | "Test Plant Five" | 5        | green  | "In Stock"    | enabled |

  @M5-UI-10
  Scenario: M5-UI-10 Search ignores upper and lower case and finds part of a name
    Given I am on the plant catalog as a guest
    When I search for the plant "ROSE"
    Then the only plants displayed are "Rose, Desert Rose"

  @M5-UI-11
  Scenario: M5-UI-11 A main category without plants shows "No plants found"
    Given I am on the plant catalog as a guest
    Then the category filter lists "Outdoor" with its sub-category "Flowering"
    When I filter by the category "All Herbs"
    Then the catalog shows the message "No plants found"

  @M5-UI-12
  Scenario: M5-UI-12 Plants are sorted by price from highest to lowest
    Given I am on the plant catalog as a guest
    When I sort by "Price (high to low)"
    Then the prices of at least 25 plants go from highest to lowest
