@ui
Feature: Client registration

  @M5-UI-01
  Scenario: A guest registers with valid details and is sent to the login page
    Given I am on the register page
    Then all registration fields are shown and both passwords are masked
    When I register as "John Perera" with a new username and password "Secret@123"
    Then I am sent to "/client/login"
    And I see the message "Registration successful. Please log in."
    And the header still shows "Login" and "Register"
