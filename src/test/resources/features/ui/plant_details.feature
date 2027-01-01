@ui @M5
Feature: Plant details

  @M5-UI-13
  Scenario: M5-UI-13 A plant id of 0 shows "Plant not found"
    When I open the plant details page with the id 0
    Then the details page shows "Plant not found" and no plant details
    And the details page shows the text "The plant may have been removed or the link is incorrect."

  Scenario Outline: <id> The details of a plant with quantity <quantity> show the <colour> badge <badge>
    Given these plants are in the catalog:
      | plant           | price | quantity |
      | Test Plant Zero | 10.00 | 0        |
      | Test Plant Four | 10.00 | 4        |
    And I am on the plant catalog as a guest
    When I search for the plant <plant>
    And I open the details of the plant <plant>
    Then the details page shows the <colour> badge <badge>
    And the Buy button on the details page is <button>

    @M5-UI-14
    Examples:
      | id       | plant             | quantity | colour | badge          | button   |
      | M5-UI-14 | "Test Plant Zero" | 0        | red    | "Out of Stock" | disabled |

    @M5-UI-15
    Examples:
      | id       | plant             | quantity | colour | badge         | button  |
      | M5-UI-15 | "Test Plant Four" | 4        | orange | "Only 4 left" | enabled |
