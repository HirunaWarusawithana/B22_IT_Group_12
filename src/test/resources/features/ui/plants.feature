@ui @M2
Feature: Plant management in the Admin App (M2)

  Background:
    Given the admin is logged in through the API
    And the admin is logged in to the Admin App

  @M2-UI-01
  Scenario: The Plant list shows each plant's name, category, price and quantity with Edit and Delete actions
    Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
    And the plant "Aloe Vera" has price "12.50" and quantity "20"
    When I open the Plants page from the navigation menu
    Then the Plants page is open at "/admin/plants"
    And the plant list has the columns "Name, Category, Price, Quantity, Actions"
    And the row for "Aloe Vera" shows category "Succulent" under "Indoor", price "12.50" and quantity "20"
    And the row for "Aloe Vera" has Edit and Delete actions

  @M2-UI-02
  Scenario: The Plant list is sorted by plant name in ascending order by default
    Given a plant named "Mint" exists in "Herbs" under "Outdoor"
    And a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
    And a plant named "Jade Plant" exists in "Succulent" under "Indoor"
    And a plant named "Basil" exists in "Herbs" under "Outdoor"
    When I open the Plants page from the navigation menu
    Then the Plants page is open at "/admin/plants"
    And the plants on the page are listed in ascending order of name
    And "Aloe Vera" is listed before "Basil"

  @M2-UI-03
  Scenario: A plant price saved as a whole number is displayed with two decimal places
    Given a plant named "Money Tree" exists in "Succulent" under "Indoor"
    And the plant "Money Tree" has price "7" and quantity "3"
    When I open the Plants page from the navigation menu
    And I search the plant list for "Money Tree"
    Then the row for "Money Tree" shows price "7.00"

  @M2-UI-04
  Scenario: A "Low" badge is displayed for a plant whose quantity is 4
    Given a plant named "Mint" exists in "Herbs" under "Outdoor"
    And the plant "Mint" has price "3.20" and quantity "4"
    When I open the Plants page from the navigation menu
    And I search the plant list for "Mint"
    Then the row for "Mint" shows quantity "4" with a Low badge

  @M2-UI-05 @known-bug @M2-BUG-002
  Scenario: No "Low" badge is displayed for a plant whose quantity is exactly 5
    Given a plant named "Basil" exists in "Herbs" under "Outdoor"
    And the plant "Basil" has price "4.75" and quantity "5"
    When I open the Plants page from the navigation menu
    And I search the plant list for "Basil"
    Then the row for "Basil" shows quantity "5" without a Low badge

  @M2-UI-06
  Scenario: Searching with part of a plant name in a different letter case returns the matching plant
    Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
    And a plant named "Basil" exists in "Herbs" under "Outdoor"
    And a plant named "Mint" exists in "Herbs" under "Outdoor"
    When I open the Plants page from the navigation menu
    And I search the plant list for "VERA"
    Then only plants whose name contains "vera" are listed
    And the plant list includes "Aloe Vera"
    And the plant list does not include "Basil"
    And the plant list does not include "Mint"

  @M2-UI-07
  Scenario: Selecting a main category in the filter shows the plants of all its sub-categories
    Given a plant named "Aloe Vera" exists in "Succulent" under "Indoor"
    And a plant named "Boston Fern" exists in "Ferns" under "Indoor"
    And a plant named "Basil" exists in "Herbs" under "Outdoor"
    When I open the Plants page from the navigation menu
    And I filter the plant list by the category "All Indoor"
    Then the category filter shows "All Indoor"
    And every plant on the page belongs to the main category "Indoor"
    And the plant list includes "Aloe Vera"
    And the plant list includes "Boston Fern"
    And the plant list does not include "Basil"

  @M2-UI-08
  Scenario: The message "No plants found" is displayed when no plant matches
    When I open the Plants page from the navigation menu
    And I search the plant list for "Zzz No Such Plant"
    Then the plant list shows the message "No plants found"
    And no plant rows are shown
    And the plant list summary is empty

  @M2-UI-09
  Scenario: Clicking "Add Plant" opens the Add Plant page with empty fields
    When I open the Plants page from the navigation menu
    And I click the Add Plant button
    Then the Add Plant page is open at "/admin/plants/add"
    And the form title is "Add Plant"
    And the form has the fields "Plant Name, Category, Price, Quantity"
    And all form fields are empty

  @M2-UI-10
  Scenario: The Category dropdown on the Add Plant page lists only sub-categories
    Given the sub-category "Succulent" under "Indoor" exists
    And the sub-category "Ferns" under "Indoor" exists
    And the sub-category "Herbs" under "Outdoor" exists
    When I open the Plants page from the navigation menu
    And I click the Add Plant button
    Then the category dropdown lists "Succulent, Ferns, Herbs"
    And the category dropdown does not list "Indoor, Outdoor"

  @M2-UI-11
  Scenario: The admin adds a plant with valid details and returns to the list with a success message
    Given the sub-category "Ferns" under "Indoor" exists
    And no plant named "Spider Plant" exists
    When I open the Plants page from the navigation menu
    And I click the Add Plant button
    And I enter plant name "Spider Plant", category "Ferns", price "9.5" and quantity "7"
    And I save the plant
    Then I am taken back to the Plants page
    And the Plants page shows the message "Plant created successfully"
    When I search the plant list for "Spider Plant"
    Then the row for "Spider Plant" shows category "Ferns" under "Indoor", price "9.50" and quantity "7"

  @M2-UI-12
  Scenario: "Plant name is required" is shown below Plant Name when the name is empty
    Given the sub-category "Ferns" under "Indoor" exists
    When I open the Plants page from the navigation menu
    And I click the Add Plant button
    And I enter plant name "", category "Ferns", price "9.50" and quantity "7"
    And I save the plant
    Then the error "Plant name is required" is shown below the "Plant Name" field
    And I stay on the Add Plant page

  @M2-UI-13
  Scenario: "Price cannot exceed 10000.00" is shown below Price when the price is too high
    Given the sub-category "Ferns" under "Indoor" exists
    And no plant named "Royal Palm" exists
    When I open the Plants page from the navigation menu
    And I click the Add Plant button
    And I enter plant name "Royal Palm", category "Ferns", price "15000" and quantity "1"
    And I save the plant
    Then the error "Price cannot exceed 10000.00" is shown below the "Price" field
    And I stay on the Add Plant page
    And no plant named "Royal Palm" was saved

  @M2-UI-14
  Scenario: The admin deletes a plant without sales after confirming the prompt
    Given a plant named "Spider Plant" exists in "Ferns" under "Indoor"
    When I open the Plants page from the navigation menu
    And I search the plant list for "Spider Plant"
    And I click Delete on the row for "Spider Plant"
    Then a confirmation prompt asks 'Are you sure you want to delete the plant "Spider Plant"?'
    When I confirm the delete
    Then the Plants page shows the message "Plant deleted successfully"
    And the plant list does not include "Spider Plant"

  @M2-UI-15
  Scenario: A plant with sales records cannot be deleted and an error is shown
    Given a plant named "Basil" exists in "Herbs" under "Outdoor"
    And the plant "Basil" has price "4.75" and quantity "5"
    And the plant "Basil" has been sold once
    When I open the Plants page from the navigation menu
    And I search the plant list for "Basil"
    And I click Delete on the row for "Basil"
    Then a confirmation prompt asks 'Are you sure you want to delete the plant "Basil"?'
    When I confirm the delete
    Then the Plants page shows the message "Plant cannot be deleted because it has sales records."
    And the plant list includes "Basil"
  
  @M2-UI-16 @known-bug @M2-BUG-003
  Scenario: Every plant in the Plant list is shown on exactly one page
    Given at least 11 plants exist
    When I open the Plants page from the navigation menu
    And I go through every page of the plant list
    Then every plant in the summary total is shown on exactly one page