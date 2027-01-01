@api @m1
Feature: Category Management API

  Background:
    Given the M1 admin is logged in through the API
    And a main category named "Indoor" exists
    And a main category named "Outdoor" exists
    And a sub-category named "Succulent" exists under "Indoor"
    And a sub-category named "Ferns" exists under "Indoor"
    And a sub-category named "Herbs" exists under "Outdoor"

  @M1-API-01
  Scenario: Create a main category
    Given no category named "Bonsai" exists
    When the admin sends POST to "" with body
    """
    {"name": "Bonsai", "parentId": null}
    """
    Then the category response status is 201
    And the category response field "message" is "Category created successfully"
    And the category response field "data.name" is "Bonsai"
    And the category response field "data.parentId" is null

  @M1-API-02
  Scenario: Create a sub-category
    Given no category named "Palms" exists
    When the admin sends POST to "" with body
    """
    {"name": "Palms", "parentId": {Indoor}}
    """
    Then the category response status is 201
    And the category response field "message" is "Category created successfully"
    And the category response field "data.name" is "Palms"
    And the category response field "data.parentId" is the id of "Indoor"

  @M1-API-03
  Scenario: Name of only spaces
    When the admin sends POST to "" with body
    """
    {"name": "   ", "parentId": null}
    """
    Then the category response status is 400
    And the category response field "message" is "Validation failed"
    And the category response field "errors.name" is "Category name is required"

  @M1-API-04
  Scenario: Two-character name
    Given no category named "Ab" exists
    When the admin sends POST to "" with body
    """
    {"name": "Ab", "parentId": null}
    """
    Then the category response status is 400
    And the category response field "message" is "Validation failed"
    And the category response field "errors.name" is "Category name must be between 3 and 10 characters"
    And the number of stored categories named "Ab" is 0

  @M1-API-05
  Scenario: Spaces are trimmed
    Given no category named "Carnivores" exists
    When the admin sends POST to "" with body
    """
    {"name": "  Carnivores  ", "parentId": null}
    """
    Then the category response status is 201
    And the category response field "message" is "Category created successfully"
    And the category response field "data.name" is "Carnivores"

  @M1-API-06
  Scenario: Duplicate name
    When the admin sends POST to "" with body
    """
    {"name": "FERNS", "parentId": {Indoor}}
    """
    Then the category response status is 409
    And the category response field "errors.name" is "Category name already exists"
    And the number of stored categories named "Ferns" is 1

  @M1-API-07
  Scenario: Sub-category as parent
    Given no category named "Mini" exists
    When the admin sends POST to "" with body
    """
    {"name": "Mini", "parentId": {Succulent}}
    """
    Then the category response status is 400
    And the category response field "errors.parentId" is "Parent category must be a main category"
    And the number of stored categories named "Mini" is 0

  @M1-API-08
  Scenario: Rename a category
    Given no category named "Bushes" exists
    And a main category named "Shrubs" exists
    When the admin sends PUT to "/{Shrubs}" with body
    """
    {"name": "Bushes", "parentId": null}
    """
    Then the category response status is 200
    And the category response field "message" is "Category updated successfully"
    And the category response field "data.name" is "Bushes"

  @M1-API-09
  Scenario: Move a parent category
    Given a main category named "Tropical" with only sub-category "Bromelia" exists
    And a main category named "Temperate" exists
    When the admin sends PUT to "/{Tropical}" with body
    """
    {"name": "Tropical", "parentId": {Temperate}}
    """
    Then the category response status is 400
    And the category response field "errors.parentId" is "A category with sub-categories cannot be moved under another category"
    And the category "Tropical" has no parent in the API

  @M1-API-10
  Scenario: Delete a category with a sub-category
    Given a main category named "Woody" with only sub-category "Oak" exists
    When the admin sends DELETE to "/{Woody}"
    Then the category response status is 409
    And the category response field "message" is "Category cannot be deleted because it has 1 sub-category."
    And the number of stored categories named "Woody" is 1

  @M1-API-11
  Scenario: Delete an unused category
    Given no category named "Spare" exists
    And a main category named "Spare" exists
    When the admin sends DELETE to "/{Spare}"
    Then the category response status is 200
    And the category response field "message" is "Category deleted successfully"
    And the category response has no data field
    And the number of stored categories named "Spare" is 0

  @M1-API-12
  Scenario: Search
    When the admin sends GET to "?search=FERN"
    Then the category response status is 200
    And the returned categories include "Ferns"

  @M1-API-13
  Scenario: Page size above 100
    When the admin sends GET to "?size=101"
    Then the category response status is 400
    And the category response field "message" is "Size must be between 1 and 100"

  @M1-API-14
  Scenario: Main categories without the edited one
    When the admin sends GET to "/main?excludeId={Indoor}"
    Then the category response status is 200
    And the returned categories include "Outdoor"
    And the returned categories exclude "Indoor"
    And the returned categories exclude "Succulent"

  @M1-API-15
  Scenario: Unknown ID
    When the admin sends GET to "/999999"
    Then the category response status is 404
    And the category response field "message" is "Category not found"
