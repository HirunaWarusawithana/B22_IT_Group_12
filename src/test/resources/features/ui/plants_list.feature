@ui @M3
Feature: Low stock badge on the Plants list in the Admin App

  # Fails because of a known bug: a plant with quantity 5 also gets the badge.
  @M3-UI-16 @known-bug @M3-BUG-003
  Scenario: Only a quantity below 5 gets the "Low" badge
    Given these plants are in the shop:
      | plant      | price | quantity |
      | Basil      | 4.75  | 5        |
      | Jade Plant | 8.00  | 3        |
    And the Admin is logged in to the Admin App
    When the Admin opens the Plants list page
    Then "Jade Plant" shows quantity "3" with a Low badge
    And "Basil" shows quantity "5" without a Low badge
