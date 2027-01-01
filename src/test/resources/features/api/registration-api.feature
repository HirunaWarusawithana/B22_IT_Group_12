@api @M5
Feature: Registration API

  @M5-API-09
  Scenario: M5-API-09 A new client registers with valid details
    When I send a registration request with valid details
    Then the request succeeds with status 201
    And the response message is "Registration successful. Please log in."
    And the new account has the role "Client" and the status "Active"
    And the response contains no token

  @M5-API-10
  Scenario: M5-API-10 Registration is refused when the email is missing
    When I send a registration request without the field "email"
    Then the request is refused with status 400
    And the error for the field "email" is "Email is required"
    And the refused request created no account

  Scenario Outline: <id> Registration is refused when <case>
    When I send a registration request with password <password> and confirmPassword <confirm>
    Then the request is refused with status 400
    And the error for the field <field> is <error>
    And the refused request created no account

    @M5-API-11
    Examples:
      | id        | case                         | password     | confirm      | field             | error                    |
      | M5-API-11 | confirmPassword is different | "Secret@123" | "Secret@124" | "confirmPassword" | "Passwords do not match" |

    @M5-API-12
    Examples:
      | id        | case                                 | password    | confirm     | field      | error                                                                                      |
      | M5-API-12 | the password has no uppercase letter | "secret123" | "secret123" | "password" | "Password must contain at least one uppercase letter, one lowercase letter and one number" |

  @M5-API-13
  Scenario: M5-API-13 Registration is refused when the username and email are already used
    Given a client is already registered
    When I send a registration request with valid details
    Then the request is refused with status 409
    And the error for the field "email" is "Email is already registered"
    And the error for the field "username" is "Username is already taken"
    And the response contains no data

  @M5-API-19 @known-bug @M5-BUG-002
  Scenario: M5-API-19 A newly registered client can log in
    When I send a registration request with spaces around the full name and email
    Then the request succeeds with status 201
    And the new account has the role "Client" and the status "Active"
    When I log in with the username and password I registered
    Then the request succeeds with status 200
    And the response message is "Login successful"
    And the response contains a token
