@ui @M4
Feature: Admin Dashboard and User Management in the browser (M4)

  Rule: Admin Dashboard
    @M4-UI-01
    Scenario: An Admin lands on the Dashboard after signing in
      Given I am on the Admin login page
      When I sign in with the configured Admin account
      Then the Admin Dashboard opens at "/admin/dashboard"
      And Dashboard is selected in the Admin navigation
      And the Dashboard shows the summary cards
        | Categories   |
        | Plants       |
        | Sales        |
        | Client Users |

    @M4-UI-02
    Scenario: Dashboard separates category totals and counts stock below five
      Given M4 has the seeded inventory and two sales
      And I am signed in to the Admin App for M4
      Then the Dashboard displays these increases over its initial totals
        | main-categories | 2 |
        | sub-categories  | 3 |
        | total-plants    | 5 |
        | low-stock       | 3 |
      When the M4 fixture stock of "Boston Fern" changes to 5 and I reload the Dashboard
      Then the Dashboard displays these increases over its initial totals
        | low-stock | 2 |
      When the M4 fixture stock of "Boston Fern" changes to 0 and I reload the Dashboard
      And the M4 fixture stock of "Mint" changes to 5 and I reload the Dashboard
      Then the Dashboard displays these increases over its initial totals
        | low-stock | 2 |
      When the M4 fixture stock of "Mint" changes to 4 and I reload the Dashboard
      And the M4 fixture stock of "Basil" changes to 4 and I reload the Dashboard
      Then the Dashboard displays these increases over its initial totals
        | low-stock | 4 |

    @M4-UI-03
    Scenario: Dashboard revenue displays two decimals and a thousands separator
      Given M4 has the seeded inventory and two sales
      And M4 has a premium plant priced at 1250.00
      And I am signed in to the Admin App for M4
      Then the Dashboard displays these increases over its initial totals
        | total-sales   | 2     |
        | total-revenue | 28.20 |
      When I record an Admin sale of 1 "Premium Aloe" and reload the Dashboard
      Then the Dashboard displays these increases over its initial totals
        | total-sales   | 3        |
        | total-revenue | 1278.20 |

    # Fails because of a known bug: View users opens the Plants page.
    @M4-UI-04 @known-bug @M4-BUG-001
    Scenario: Dashboard View links open their corresponding lists with matching totals
      Given M4 has three Clients with different registration times and mixed statuses
      And M4 has the seeded inventory and two sales
      And I am signed in to the Admin App for M4
      Then the Dashboard displays these increases over its initial totals
        | main-categories | 2 |
        | sub-categories  | 3 |
        | total-plants    | 5 |
        | low-stock       | 3 |
        | total-sales     | 2 |
        | total-users     | 3 |
        | active-users    | 2 |
        | inactive-users  | 1 |
      And each Dashboard View link opens its matching list with the same counts

  Rule: User Management
    Background:
      Given I am signed in to the Admin App for M4

    @M4-UI-05
    Scenario: User Management shows the required columns and two pages of Clients
      Given M4 has three Clients with different registration times and mixed statuses
      And M4 has eight more recently registered Clients
      When I open User Management for the M4 fixture Clients
      Then User Management shows the required Client columns
      And User Management lists the Clients "page08, page07, page06, page05, page04, page03, page02, page01, amber, zoo" in order
      And User Management shows page 1 and summary "Showing 1–10 of 11 users"
      When I select User Management page 2
      Then User Management lists the Clients "shopper" in order
      And User Management shows page 2 and summary "Showing 11 of 11 users"
      When I open User Management with out-of-range page 999
      Then User Management lists the Clients "shopper" in order
      And User Management shows page 2 and summary "Showing 11 of 11 users"

    @M4-UI-06
    Scenario: Clients show the proper status badges, actions and Sri Lanka registration date
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      Then Client "zoo" has the "Active" badge and only the "Deactivate" action
      And Client "amber" has the "Inactive" badge and only the "Activate" action
      And User Management shows the Sri Lanka registration date for "amber"

    @M4-UI-07
    Scenario: Search matches uppercase username and email and preserves settings until reset
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      Then the user search placeholder is "Username or email"
      When I search for "ZOO_{key}" in User Management using "Search"
      Then User Management lists the Clients "zoo" in order
      When I search for "MAPLE-{key}" in User Management using "Enter"
      Then User Management lists the Clients "amber" in order
      When I search for "{key}" in User Management using "Search"
      And I choose the "Inactive" user status filter
      And I click the "Username" user sort header
      And I reload User Management
      Then the user search value is "{key}"
      And the selected user status filter is "Inactive"
      And the "Username" user sort indicates "ascending" with a "up" arrow
      And User Management lists the Clients "amber" in order
      When I reset the User Management filters
      Then the user search value is ""
      And the selected user status filter is "All"
      And the "Registered Date" user sort indicates "descending" with a "down" arrow
      And User Management shows page 1

    @M4-UI-08
    Scenario: Status changes immediately filter the user list
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      Then the selected user status filter is "All"
      And User Management lists the Clients "amber, zoo, shopper" in order
      When I choose the "Inactive" user status filter
      Then User Management lists the Clients "amber" in order
      When I choose the "Active" user status filter
      Then User Management lists the Clients "zoo, shopper" in order
      When I choose the "All" user status filter
      Then User Management lists the Clients "amber, zoo, shopper" in order

    @M4-UI-09
    Scenario: Username and Registered Date sorting can be reversed
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      Then User Management lists the Clients "amber, zoo, shopper" in order
      And the "Registered Date" user sort indicates "descending" with a "down" arrow
      When I click the "Username" user sort header
      Then User Management lists the Clients "amber, shopper, zoo" in order
      And the "Username" user sort indicates "ascending" with a "up" arrow
      When I click the "Username" user sort header
      Then User Management lists the Clients "zoo, shopper, amber" in order
      And the "Username" user sort indicates "descending" with a "down" arrow
      When I click the "Registered Date" user sort header
      Then User Management lists the Clients "shopper, zoo, amber" in order
      And the "Registered Date" user sort indicates "ascending" with a "up" arrow
      When I click the "Registered Date" user sort header
      Then User Management lists the Clients "amber, zoo, shopper" in order
      And the "Registered Date" user sort indicates "descending" with a "down" arrow

    @M4-UI-10
    Scenario: An unmatched search displays an empty user list
      When I open User Management
      And I search for "NO_MATCH_{key}" in User Management using "Search"
      Then User Management displays "No users found" with no Client rows or summary

    # The M4-BUG-002 tag keeps this scenario failing while the manually reported bug is open.
    @M4-UI-11 @known-bug @M4-BUG-002
    Scenario: Cancelling deactivation leaves the Client active after reload
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      And I ask to deactivate Client "zoo"
      Then the deactivation prompt is for Client "zoo"
      When I cancel the deactivation
      Then Client "zoo" remains active after cancelling and reloading

    @M4-UI-12
    Scenario: Confirming deactivation saves the inactive status
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      And I ask to deactivate Client "zoo"
      Then the deactivation prompt is for Client "zoo"
      When I confirm the deactivation
      Then User Management shows the message "User deactivated successfully."
      And Client "zoo" has the "Inactive" badge and only the "Activate" action
      When I reload User Management
      Then Client "zoo" has the "Inactive" badge and only the "Activate" action

    @M4-UI-13
    Scenario: Activating a Client requires no confirmation and persists after reload
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      And I activate Client "amber" directly
      Then User Management shows the message "User activated successfully."
      And Client "amber" has the "Active" badge and only the "Deactivate" action
      When I reload User Management
      Then Client "amber" has the "Active" badge and only the "Deactivate" action

    @M4-UI-14
    Scenario: Deactivating a Client updates the filtered list and preserves the search
      Given M4 has three Clients with different registration times and mixed statuses
      When I open User Management for the M4 fixture Clients
      And I search for "{key}" in User Management using "Search"
      And I choose the "Active" user status filter
      Then User Management lists the Clients "zoo, shopper" in order
      When I ask to deactivate Client "zoo"
      And I confirm the deactivation
      Then User Management shows the message "User deactivated successfully."
      And the selected user status filter is "Active"
      And the user search value is "{key}"
      And User Management lists the Clients "shopper" in order
      When I choose the "Inactive" user status filter
      Then User Management lists the Clients "amber, zoo" in order
      And Client "zoo" has the "Inactive" badge and only the "Activate" action

    @M4-UI-15
    Scenario: Deactivating a Client retains their original sale in Admin Sales
      Given M4 has the seeded inventory and two sales
      When I search Admin Sales for "shopper" and record the "Mint" sale
      And I open User Management for the M4 fixture Clients
      And I ask to deactivate Client "shopper"
      And I confirm the deactivation
      Then User Management shows the message "User deactivated successfully."
      And searching Admin Sales for "shopper" still shows the original "Mint" sale
