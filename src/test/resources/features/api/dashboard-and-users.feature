@api @M4
Feature: Admin Dashboard and User Management API (M4)

  Background:
    Given I authenticate through the API with the configured Admin account

  @M4-API-15
  Scenario: Dashboard totals describe the current database
    When I request the Admin Dashboard summary
    Then the Dashboard API returns 200 and the success message "Dashboard summary retrieved successfully"
    And the Dashboard API totals match the current category, plant, sales and Client lists

  @M4-API-13
  Scenario: Dashboard summary matches the seeded inventory, sales and Clients
    Given M4 has three Clients with different registration times and mixed statuses
    And M4 has the seeded inventory and two sales
    When I request the Admin Dashboard summary
    Then the Dashboard API returns 200 and the success message "Dashboard summary retrieved successfully"
    And the Dashboard API reports 2 additional main categories and 3 additional sub-categories
    And the Dashboard API reports 5 additional plants and 3 additional low-stock plants
    And the Dashboard API reports 2 additional sales and a revenue increase of "28.20"
    And the Dashboard API reports 3 additional Clients, with 2 active and 1 inactive

  @M4-API-14
  Scenario: Dashboard totals change after a Client purchase and deactivation
    Given M4 has three Clients with different registration times and mixed statuses
    And M4 has the seeded inventory and two sales
    When I request the Admin Dashboard summary
    Then the Dashboard API returns 200 and the success message "Dashboard summary retrieved successfully"
    And the Dashboard API reports 2 additional main categories and 3 additional sub-categories
    And the Dashboard API reports 5 additional plants and 3 additional low-stock plants
    And the Dashboard API reports 2 additional sales and a revenue increase of "28.20"
    And the Dashboard API reports 3 additional Clients, with 2 active and 1 inactive
    When the M4 shopper buys 1 "Aloe Vera" through the API
    And I send the Admin "deactivate" request for Client "zoo"
    Then the Admin user operation returns 200 with message "User deactivated successfully."
    When I request the Admin Dashboard summary
    Then the Dashboard API returns 200 and the success message "Dashboard summary retrieved successfully"
    And the Dashboard API reports 2 additional main categories and 3 additional sub-categories
    And the Dashboard API reports 5 additional plants and 3 additional low-stock plants
    And the Dashboard API reports 3 additional sales and a revenue increase of "40.70"
    And the Dashboard API reports 3 additional Clients, with 1 active and 2 inactive

  @M4-API-01
  Scenario: The default user list contains only Clients in newest-first order
    Given M4 has three Clients with different registration times and mixed statuses
    When I request the Admin user list with query ""
    Then the default user list begins with the fixture Clients "amber, zoo, shopper"
    And the user list reports page 1 and size 10
    And every returned record is a Client with all user details

  @M4-API-02
  Scenario: User search matches uppercase username and email substrings
    Given M4 has three Clients with different registration times and mixed statuses
    When I request the Admin user list with query "search=ZOO_{key}"
    Then the user list succeeds and contains "zoo" with a total of 1
    When I request the Admin user list with query "search=MAPLE-{key}"
    Then the user list succeeds and contains "amber" with a total of 1

  @M4-API-03
  Scenario: The user list filters All, Active and Inactive Clients
    Given M4 has three Clients with different registration times and mixed statuses
    When I request the Admin user list with query "search={key}&status=ALL"
    Then the user list succeeds and contains "amber, zoo, shopper" with a total of 3
    When I request the Admin user list with query "search={key}&status=ACTIVE"
    Then the user list succeeds and contains "zoo, shopper" with a total of 2
    And every returned Client has status "ACTIVE"
    When I request the Admin user list with query "search={key}&status=INACTIVE"
    Then the user list succeeds and contains "amber" with a total of 1
    And every returned Client has status "INACTIVE"

  @M4-API-04
  Scenario: Pagination reports the requested page, including past the last page
    Given M4 has three Clients with different registration times and mixed statuses
    When I request the Admin user list with query "search={key}&size=2&page=1"
    Then the user list succeeds and contains "amber, zoo" with a total of 3
    And the user list reports page 1 and size 2
    And the user list reports 2 total pages
    When I request the Admin user list with query "search={key}&size=2&page=2"
    Then the user list succeeds and contains "shopper" with a total of 3
    And the user list reports page 2 and size 2
    And the user list reports 2 total pages
    When I request the Admin user list with query "search={key}&size=2&page=3"
    Then the user list succeeds and contains "" with a total of 3
    And the user list reports page 3 and size 2
    And the user list reports 2 total pages

  @M4-API-05
  Scenario: Invalid status, page and size parameters produce validation errors
    When I request the Admin user list with query "status=BLOCKED"
    Then the Admin user operation returns 400 with message "Invalid value for parameter 'status'"
    When I request the Admin user list with query "page=0"
    Then the Admin user operation returns 400 with message "Page must be 1 or greater"
    When I request the Admin user list with query "size=101"
    Then the Admin user operation returns 400 with message "Size must be between 1 and 100"

  @M4-API-06
  Scenario: Username sorting is supported and email sorting is rejected
    Given M4 has three Clients with different registration times and mixed statuses
    When I request the Admin user list with query "search={key}&sortBy=username&sortDir=asc"
    Then the user list succeeds and contains "amber, shopper, zoo" with a total of 3
    When I request the Admin user list with query "sortBy=email"
    Then the Admin user operation returns 400 with message "Invalid sortBy value. Allowed: registeredDate, username"

  @M4-API-07
  Scenario: Deactivating an active Client saves the inactive status
    Given M4 has three Clients with different registration times and mixed statuses
    When I send the Admin "deactivate" request for Client "zoo"
    Then the Admin user operation returns 200 with message "User deactivated successfully."
    And the change response identifies Client "zoo" as "INACTIVE"
    When I request the Admin user list with query "search=ZOO_{key}&status=INACTIVE"
    Then the user list succeeds and contains "zoo" with a total of 1
    And every returned Client has status "INACTIVE"

  @M4-API-08
  Scenario: Deactivating an inactive Client produces a conflict
    Given M4 has three Clients with different registration times and mixed statuses
    When I send the Admin "deactivate" request for Client "amber"
    Then the Admin user operation returns 409 with message "User is already inactive"
    When I request the Admin user list with query "search=AMBER_{key}"
    Then the user list succeeds and contains "amber" with a total of 1
    And every returned Client has status "INACTIVE"

  @M4-API-09
  Scenario: Activating an inactive Client saves the active status
    Given M4 has three Clients with different registration times and mixed statuses
    When I send the Admin "activate" request for Client "amber"
    Then the Admin user operation returns 200 with message "User activated successfully."
    And the change response identifies Client "amber" as "ACTIVE"
    When I request the Admin user list with query "search=AMBER_{key}&status=ACTIVE"
    Then the user list succeeds and contains "amber" with a total of 1
    And every returned Client has status "ACTIVE"

  @M4-API-10
  Scenario: Activating an active Client produces a conflict
    Given M4 has three Clients with different registration times and mixed statuses
    When I send the Admin "activate" request for Client "zoo"
    Then the Admin user operation returns 409 with message "User is already active"
    When I request the Admin user list with query "search=ZOO_{key}"
    Then the user list succeeds and contains "zoo" with a total of 1
    And every returned Client has status "ACTIVE"

  @M4-API-11
  Scenario: Admin and missing accounts cannot be activated or deactivated
    When I send the Admin "deactivate" request for the Admin account
    Then the Admin user operation returns 404 with message "User not found"
    When I send the Admin "activate" request for the Admin account
    Then the Admin user operation returns 404 with message "User not found"
    When I send the Admin "deactivate" request for missing user ID 999999
    Then the Admin user operation returns 404 with message "User not found"
    When I send the Admin "activate" request for missing user ID 999999
    Then the Admin user operation returns 404 with message "User not found"
    When I request the Admin Dashboard summary
    Then the Dashboard API returns 200 and the success message "Dashboard summary retrieved successfully"

  @M4-API-12
  Scenario: Reactivation requires a fresh Client session
    Given M4 has a registered shopper
    When the M4 shopper signs in through the API
    Then the original Client session can read the active account
    When I send the Admin "deactivate" request for Client "shopper"
    Then the Admin user operation returns 200 with message "User deactivated successfully."
    When I send the Admin "activate" request for Client "shopper"
    Then the Admin user operation returns 200 with message "User activated successfully."
    And the original Client session is rejected
    And a new Client session can read the active account
