@ui @M3
Feature: Top bar of the Admin App

  # Fails because of a known bug: the top bar says "Traning" instead of "Training".
  @M3-UI-16 @known-bug @M3-BUG-002
  Scenario: The top bar shows the correct application name
    Given the Admin is logged in to the Admin App
    When the Admin opens the Sales list page
    Then the top bar shows the application name "QA Training App · Admin"
    When the Admin opens the Sell Plant page
    Then the top bar shows the application name "QA Training App · Admin"
