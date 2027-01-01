@api @M6
Feature: Health check

  @M6-API-15
  Scenario: Anyone can see that the application and database are up without a token
    When I request the health status without a token
    Then the health response has status 200 and the message "Application is running"
    And the application status is "UP" and the database status is "UP"