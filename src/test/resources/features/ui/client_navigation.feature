@ui @M6
Feature: Client login and header

  @M6-UI-01
  Scenario: A Guest logs in first and then returns to the Buy Plant page
    Given the shop sells "Boston Fern M6" at "12.50" with a stock of 10
    When I open the Buy Plant page of "Boston Fern M6"
    Then I am sent to the login page, which will return me to the Buy Plant page of "Boston Fern M6"
    When I log in on the login page
    Then the Buy Plant page of "Boston Fern M6" is open

  @M6-UI-02
  Scenario: A Guest logs in first and then returns to My Purchases
    When I open My Purchases
    Then I am sent to the login page, which will return me to My Purchases
    When I log in on the login page
    Then My Purchases is open

  @M6-UI-14
  Scenario: A logged-in Client sees their own links in the header
    Given I am logged in to the Client App
    When I open the plant catalog page
    Then the header shows my username, My Purchases and Logout, but not Login and Register
    When I open My Purchases
    Then the header shows my username, My Purchases and Logout, but not Login and Register
    And My Purchases is highlighted in the header