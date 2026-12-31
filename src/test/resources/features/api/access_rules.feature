@api @M6
Feature: Client API access rules

  @M6-API-11
  Scenario: A request without a token is rejected
    When I request the Client purchase list without a token
    Then the access response has status 401 and the message "Authentication required"
    And the access response contains no data

  @M6-API-13
  Scenario: An unsupported method on the purchase endpoint is rejected
    Given the client is logged in through the API
    When I send a DELETE request to the Client purchase endpoint
    Then the access response has status 405 and the message "Method DELETE is not supported for this endpoint"

  @M6-API-14
  Scenario: A purchase sent as plain text is rejected
    Given the client is logged in through the API
    When I send the purchase "plantId=1&quantity=1" as plain text
    Then the access response has status 415 and the message "Content-Type must be application/json"
    And the number of purchases has not changed