# B22_IT_Group_12 - QA Training App tests

## You need
- JDK 17 or newer
- IntelliJ IDEA with the "Cucumber for Java" plugin
- MySQL running on port 3306

## Setup
1. Clone this repository and open it in IntelliJ.
2. Put your own application.yml in the app folder, with your MySQL username and password.
3. Wait for Maven to download the libraries.

## Run the tests
Maven panel > Lifecycle > test, or: mvn test

Run "clean" first if you deleted or renamed a feature file.
The report is in target/cucumber-report.html.

## M3 tests: Sales Management and Sell Plant (224179H)

**One extra setup step:** copy `local.properties.example`, name the copy `local.properties`, and fill in the
Client password (Deployment Guide, section 4.2). Git ignores this file. The Admin login is in
`config.properties`.

The application jar needs Java 21 or newer, so run these tests with JDK 21.

| Command | What it runs |
|---|---|
| `mvn test "-Dcucumber.filter.tags=@M3"` | All 33 M3 tests |
| `mvn test "-Dcucumber.filter.tags=@M3 and not @known-bug"` | The tests that must pass |
| `mvn test "-Dcucumber.filter.tags=@M3-UI-07"` | One test, by its ID |

These tests fail on purpose, because they check reported bugs:

| Test | Bug | What is wrong |
|---|---|---|
| M3-API-16 | M3-BUG-001 | A Client purchase does not reduce the stock |
| M3-UI-16 | M3-BUG-003 | A plant with quantity 5 has a "Low" badge |
| M3-UI-17 | M3-BUG-004 | A wrong date in the address shows an error instead of the default list |

Each test sets the price and quantity of the plants it needs and deletes the sales it made.
If another test left the Client `user` inactive, the M3 tests activate it before they log in.
Do not use the application by hand while these tests run, because new sales would be deleted too.