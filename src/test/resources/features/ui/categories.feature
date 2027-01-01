@ui @m1
Feature: Category Management in the Admin App

  Background:
    Given the M1 admin is logged in through the API
    And all sales, plants and categories are deleted
    And a main category named "Indoor" is set up
    And a main category named "Outdoor" is set up
    And a sub-category named "Succulent" is set up under "Indoor"
    And a sub-category named "Ferns" is set up under "Indoor"
    And a sub-category named "Herbs" is set up under "Outdoor"

  @M1-UI-01
  Scenario: Ten categories per page
    And a main category named "Cat06" is set up
    And a main category named "Cat07" is set up
    And a main category named "Cat08" is set up
    And a main category named "Cat09" is set up
    And a main category named "Cat10" is set up
    And a main category named "Cat11" is set up
    And a main category named "Cat12" is set up
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    Then the listed categories are "Indoor, Outdoor, Succulent, Ferns, Herbs, Cat06, Cat07, Cat08, Cat09, Cat10"
    And every category row has Edit and Delete actions
    When the admin goes to category page 2
    Then the listed categories are "Cat11, Cat12"

  @M1-UI-02
  Scenario: Partial case-insensitive search
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "FER"
    Then the listed categories are "Ferns"

  @M1-UI-03
  Scenario: Filter by parent
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin filters categories by parent "Indoor"
    Then the listed categories are "Succulent, Ferns"

  @M1-UI-04
  Scenario: Sort by parent
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin sorts categories by Parent
    Then the listed categories are "Indoor, Outdoor, Succulent, Ferns, Herbs"
    When the admin sorts categories by Parent
    Then the listed categories are "Herbs, Succulent, Ferns, Indoor, Outdoor"

  @M1-UI-05
  Scenario: Add a main category
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin clicks Add Category
    Then the category page path is "/admin/categories/add"
    When the admin enters the category name "Shrubs"
    And the admin saves the category
    Then the category page shows "Category created successfully"
    And "Shrubs" is listed with no parent

  @M1-UI-06
  Scenario: Add a sub-category
    And the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    Then the parent category options are "Indoor, Outdoor"
    When the admin enters the category name "Palms"
    And the admin selects the parent category "Indoor"
    And the admin saves the category
    Then the category page shows "Category created successfully"
    And "Palms" is listed under "Indoor"

  @M1-UI-07
  Scenario: Name is required
    And the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin saves the category
    Then the category page shows "Category name is required"
    When the admin opens the category list
    Then the listed categories are "Indoor, Outdoor, Succulent, Ferns, Herbs"

  @M1-UI-08
  Scenario: Name too short
    And the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin enters the category name "Ab"
    And the admin saves the category
    Then the category page shows "Category name must be between 3 and 10 characters"

  @M1-UI-09
  Scenario: Duplicate name
    And the M1 admin is logged in to the Admin App
    When the admin opens the Add Category page
    And the admin enters the category name "ferns"
    And the admin selects the parent category "Indoor"
    And the admin saves the category
    Then the category page shows "Category name already exists"

  @M1-UI-10
  Scenario: Category cannot be its own parent
    And the M1 admin is logged in to the Admin App
    When the admin opens the Edit page of category "Outdoor"
    Then the parent category options are "Indoor"

  @M1-UI-11
  Scenario: Rename a category
    And a main category named "Shrubs" is set up
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin clicks Edit on category "Shrubs"
    And the admin enters the category name "Bushes"
    And the admin saves the category
    Then the category page shows "Category updated successfully"
    And the category list includes "Bushes"
    And the category list does not include "Shrubs"

  @M1-UI-12
  Scenario: A parent cannot move
    And a main category named "Tropical" is set up
    And a sub-category named "Bromelia" is set up under "Tropical"
    And a main category named "Temperate" is set up
    And the M1 admin is logged in to the Admin App
    When the admin opens the Edit page of category "Tropical"
    And the admin selects the parent category "Temperate"
    And the admin saves the category
    Then the category page shows "A category with sub-categories cannot be moved under another category"
    When the admin opens the category list
    Then "Tropical" is listed with no parent

  @M1-UI-13
  Scenario: Delete an unused category
    And a main category named "Spare" is set up
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin clicks Delete on category "Spare"
    Then the category delete prompt names "Spare"
    When the admin confirms the category delete
    Then the category page shows "Category deleted successfully"
    And the category list does not include "Spare"

  @M1-UI-14
  Scenario: Cannot delete a parent
    And a main category named "Woody" is set up
    And a sub-category named "Oak" is set up under "Woody"
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin clicks Delete on category "Woody"
    And the admin confirms the category delete
    Then the category page shows "Category cannot be deleted because it has 1 sub-category."
    And the category list includes "Woody"

  @M1-UI-17 @bug
  Scenario: Malformed page falls back to page 1
    And a main category named "Cat06" is set up
    And a main category named "Cat07" is set up
    And a main category named "Cat08" is set up
    And a main category named "Cat09" is set up
    And a main category named "Cat10" is set up
    And a main category named "Cat11" is set up
    And a main category named "Cat12" is set up
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list with "?page=2abc"
    Then the listed categories are "Indoor, Outdoor, Succulent, Ferns, Herbs, Cat06, Cat07, Cat08, Cat09, Cat10"

  @M1-UI-18 @bug
  Scenario: Oversized ID shows the recovery screen
    And the M1 admin is logged in to the Admin App
    When the admin opens the Edit page with id "99999999999999999999"
    Then the category page shows "Category not found"
    And the category page shows "Back to Categories"

  @M1-UI-19
  Scenario: Reset clears the search box
    And the M1 admin is logged in to the Admin App
    When the admin opens the category list
    And the admin searches categories for "FER"
    Then the listed categories are "Ferns"
    When the admin resets the category filters
    Then the listed categories are "Indoor, Outdoor, Succulent, Ferns, Herbs"
    And the category search box is empty

  @M1-UI-15
  Scenario: A visitor is redirected to login
    When a visitor opens the category list
    Then the category page path is "/admin/login"
