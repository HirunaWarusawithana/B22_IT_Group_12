@ui @M5
Feature: Client registration

  @M5-UI-01
  Scenario: M5-UI-01 A guest registers with valid details and is sent to the login page
    Given I am on the register page
    Then all registration fields are shown and both passwords are masked
    When I register with valid details
    Then I am sent to "/client/login"
    And I see the message "Registration successful. Please log in."
    And the header still shows "Login" and "Register"

  @validation
  Scenario Outline: <id> <case>
    Given I am on the register page
    When I register with valid details, but with <field> as <value>
    Then the error <error> is shown in red below <field>
    And no account was created

    @M5-UI-02
    Examples:
      | id       | case                                    | field       | value | error                                           |
      | M5-UI-02 | Full Name has 1 character               | "Full Name" | "A"   | "Full name must be between 2 and 50 characters" |
      | M5-UI-02 | Full Name has 1 character inside spaces | "Full Name" | " A " | "Full name must be between 2 and 50 characters" |

    @M5-UI-03
    Examples:
      | id       | case                        | field       | value                                                 | error                                           |
      | M5-UI-03 | Full Name has 51 characters | "Full Name" | "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEFGHIJKLMNOPQRSTUVWXY" | "Full name must be between 2 and 50 characters" |

    @M5-UI-04
    Examples:
      | id       | case                              | field   | value            | error                                |
      | M5-UI-04 | Email ends with a 1-letter domain | "Email" | "john@example.c" | "Please enter a valid email address" |

    @M5-UI-05
    Examples:
      | id       | case                                    | field              | value        | error                    |
      | M5-UI-05 | Confirm Password has a different number | "Confirm Password" | "Secret@124" | "Passwords do not match" |

    @M5-UI-06
    Examples:
      | id       | case                                  | field              | value        | error                    |
      | M5-UI-06 | Confirm Password differs only in case | "Confirm Password" | "secret@123" | "Passwords do not match" |
