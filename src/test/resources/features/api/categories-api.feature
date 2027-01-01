@api @M5
Feature: Categories API

  @M5-API-14
  Scenario: M5-API-14 An invalid token is ignored and the categories are returned
    Given the category "Outdoor" is in the catalog with its sub-category "Flowering"
    When I request the categories with the invalid token "invalid-token-123"
    Then the request succeeds with status 200
    And the response message is "Categories retrieved successfully"
    And every main category has an id, a name and a list of sub-categories

  @M5-API-15
  Scenario: M5-API-15 A guest can read the main categories with their sub-categories
    Given the category "Outdoor" is in the catalog with its sub-category "Flowering"
    When I request the categories without a token
    Then the request succeeds with status 200
    And the response message is "Categories retrieved successfully"
    And every main category has an id, a name and a list of sub-categories
