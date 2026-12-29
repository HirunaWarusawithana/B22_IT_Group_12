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