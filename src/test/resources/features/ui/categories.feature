@ui @M1
Feature: Category Management in the Admin App

  Background:
    Given the M1 admin is logged in through the API
    And a main category named "Indoor" exists
    And a main category named "Outdoor" exists
    And a sub-category named "Succulent" exists under "Indoor"
    And a sub-category named "Ferns" exists under "Indoor"
    And a sub-category named "Herbs" exists under "Outdoor"

  @M1-UI-01
  Scenario: Ten categories per page
    Given at least 12 categories exist
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    Then the category list shows 10 rows
    And the category list shows page 1 in ascending ID order
    And every category row has Edit and Delete actions
    When the admin goes to category page 2
    Then the category list shows page 2 in ascending ID order

  @M1-UI-02
  Scenario: Partial case-insensitive search
    Given the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "FER"
    Then the category list includes "Ferns"
    And every listed category name contains "fer"

  @M1-UI-03
  Scenario: Filter by parent
    Given the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin filters categories by parent "Indoor"
    Then the category list includes "Succulent"
    And the category list includes "Ferns"
    And the category list does not include "Indoor"
    And the category list does not include "Outdoor"
    And the category list does not include "Herbs"
    And every listed category has parent "Indoor"

  @M1-UI-04
  Scenario: Sort by parent
    Given the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin sorts categories by Parent
    Then the listed categories are sorted by Parent ascending
    When the admin sorts categories by Parent
    Then the listed categories are sorted by Parent descending

  @M1-UI-05
  Scenario: Add a main category
    Given no category named "Shrubs" exists
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin clicks Add Category
    Then the category page path is "/admin/categories/add"
    When the admin enters the category name "Shrubs"
    And the admin saves the category
    Then the category page shows "Category created successfully"
    When the admin searches categories for "Shrubs"
    Then "Shrubs" is listed with no parent

  @M1-UI-06
  Scenario: Add a sub-category
    Given no category named "Palms" exists
    And the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    Then the parent category options include "Indoor"
    And the parent category options include "Outdoor"
    And the parent category options exclude "Succulent"
    And the parent category options exclude "Ferns"
    And the parent category options exclude "Herbs"
    When the admin enters the category name "Palms"
    And the admin selects the parent category "Indoor"
    And the admin saves the category
    Then the category page shows "Category created successfully"
    When the admin searches categories for "Palms"
    Then "Palms" is listed under "Indoor"

  @M1-UI-07
  Scenario: Name is required
    Given the current category count is noted
    And the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin saves the category
    Then the category page shows "Category name is required"
    And the category count is unchanged

  @M1-UI-08
  Scenario: Name too short
    Given the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin enters the category name "Ab"
    And the admin saves the category
    Then the category page shows "Category name must be between 3 and 10 characters"

  @M1-UI-09
  Scenario: Duplicate name
    Given the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin enters the category name "ferns"
    And the admin selects the parent category "Indoor"
    And the admin saves the category
    Then the category page shows "Category name already exists"

  @M1-UI-10
  Scenario: Category cannot be its own parent
    Given the M1 admin is logged in to the Admin App
    When the admin opens the Edit page of category "Outdoor"
    Then the parent category options include "Indoor"
    And the parent category options exclude "Outdoor"
    And the parent category options exclude "Succulent"
    And the parent category options exclude "Ferns"
    And the parent category options exclude "Herbs"

  @M1-UI-11
  Scenario: Rename a category
    Given no category named "Bushes" exists
    And a main category named "Shrubs" exists
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "Shrubs"
    And the admin clicks Edit on category "Shrubs"
    And the admin enters the category name "Bushes"
    And the admin saves the category
    Then the category page shows "Category updated successfully"
    When the admin searches categories for "Bushes"
    Then the category list includes "Bushes"
    And the number of stored categories named "Shrubs" is 0

  @M1-UI-12
  Scenario: A parent cannot move
    Given a main category named "Tropical" with only sub-category "Bromelia" exists
    And a main category named "Temperate" exists
    And the M1 admin is logged in to the Admin App
    When the admin opens the Edit page of category "Tropical"
    And the admin selects the parent category "Temperate"
    And the admin saves the category
    Then the category page shows "A category with sub-categories cannot be moved under another category"
    When the admin opens the category list
    And the admin searches categories for "Tropical"
    Then "Tropical" is listed with no parent

  @M1-UI-13
  Scenario: Delete an unused category
    Given no category named "Spare" exists
    And a main category named "Spare" exists
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "Spare"
    And the admin clicks Delete on category "Spare"
    Then the category delete prompt names "Spare"
    When the admin confirms the category delete
    Then the category page shows "Category deleted successfully"
    And the category list does not include "Spare"

  @M1-UI-14
  Scenario: Cannot delete a parent
    Given a main category named "Woody" with only sub-category "Oak" exists
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "Woody"
    And the admin clicks Delete on category "Woody"
    And the admin confirms the category delete
    Then the category page shows "Category cannot be deleted because it has 1 sub-category."
    And the category list includes "Woody"

  @M1-UI-15
  Scenario: A visitor is redirected to login
    When a visitor opens the category list
    Then the category page path is "/admin/login"

  @M1-UI-16
  Scenario: Name too long
    Given the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin enters the category name "Houseplants"
    And the admin saves the category
    Then the category page shows "Category name must be between 3 and 10 characters"

  # Fails because of a known bug: ?page=2abc opens page 2 instead of falling back to page 1.
  @M1-UI-17 @known-bug @M1-BUG-001
  Scenario: Malformed page falls back to page 1
    Given at least 12 categories exist
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list with "?page=2abc"
    Then the category list shows page 1 in ascending ID order

  # Fails because of a known bug: an oversized Edit ID shows a parameter error instead of "Category not found".
  @M1-UI-18 @known-bug @M1-BUG-003
  Scenario: Oversized ID shows the recovery screen
    Given the M1 admin is logged in to the Admin App
    When the admin opens the Edit page with id "99999999999999999999"
    Then the category page shows "Category not found"
    And the category page shows "Back to Categories"

  # Fails because of a known bug: Reset restores the full list but leaves the old search text visible.
  @M1-UI-19 @known-bug @M1-BUG-002
  Scenario: Reset clears the search box
    Given the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "FER"
    Then the category list includes "Ferns"
    When the admin resets the category filters
    Then the category list shows page 1 in ascending ID order
    And the category search box is empty
