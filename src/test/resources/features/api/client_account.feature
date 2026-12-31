@api @M6
Feature: Client account

  @M6-API-10
  Scenario: A Client sees only their own details and no password data
    Given the client is logged in through the API
    When I request my account details
    Then the account response has status 200
    And the account details are:
      | username | user                  |
      | fullName | Test Client           |
      | email    | user@qatraining.local |
      | role     | CLIENT                |
      | status   | ACTIVE                |
    And the account response contains no password data