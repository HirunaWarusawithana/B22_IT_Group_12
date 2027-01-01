// Runs all UI and API tests of Group 12 whenever this repository changes,
// and publishes the Cucumber HTML reports, the JUnit results and an Allure report.
// Needs on the Jenkins computer: Windows, MySQL, a JDK called "JDK", a Maven called "Maven"
// and an Allure Commandline called "Allure" (Manage Jenkins > Tools),
// the Allure Jenkins plugin, and the secret file "app-settings" (application.yml).
pipeline {
    agent any

    tools {
        jdk 'JDK'
        maven 'Maven'
    }

    triggers {
        // Looks for new commits about every 5 minutes, because GitHub cannot reach Jenkins on a laptop
        pollSCM('H/5 * * * *')
    }

    options {
        disableConcurrentBuilds()               // two builds would share the same port and database
        timeout(time: 60, unit: 'MINUTES')
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    environment {
        // Cucumber plugin that writes the Allure results into the allure-results folder
        ALLURE_PLUGIN = 'io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm'
    }

    stages {
        stage('Prepare') {
            steps {
                // The tests reuse an app that is already open, so they could test the wrong one
                bat '''
                    @echo off
                    netstat -ano | findstr /R /C:":8080 .*LISTENING" >nul
                    if %errorlevel%==0 (
                        echo Port 8080 is in use. Close the QA Training App and build again.
                        exit /b 1
                    )
                    exit /b 0
                '''
                // Allure results are kept outside target, because "mvn clean" in the second stage
                // would delete them. Old results from the last build are removed here.
                bat '''
                    @echo off
                    if exist "allure-results" rmdir /S /Q "allure-results"
                    exit /b 0
                '''
                // This file holds the database password, so it is kept in Jenkins and not in Git
                withCredentials([file(credentialsId: 'app-settings', variable: 'APP_SETTINGS')]) {
                    bat '''
                        @echo off
                        copy /Y "%APP_SETTINGS%" "app\\application.yml" || exit /b 1
                    '''
                }
            }
        }

        stage('Tests') {
            steps {
                bat 'mvn -B clean test -Dheadless=true -Dtimeout.seconds=20 -Dmaven.test.failure.ignore=true "-Dcucumber.filter.tags=not @known-bug" "-Dcucumber.plugin=html:target/report-tests.html,%ALLURE_PLUGIN%"'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'target/report-tests.html, target/*.log', allowEmptyArchive: true
                }
            }
        }

        // Kept apart, so that bugs we already reported do not hide a new failure
        stage('Known bugs') {
            steps {
                bat 'mvn -B clean test -Dheadless=true -Dtimeout.seconds=20 -Dmaven.test.failure.ignore=true "-Dcucumber.filter.tags=@known-bug" "-Dcucumber.plugin=html:target/report-known-bugs.html,%ALLURE_PLUGIN%"'
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/*.xml', skipMarkingBuildUnstable: true
                    archiveArtifacts artifacts: 'target/report-known-bugs.html', allowEmptyArchive: true
                }
            }
        }
    }

    post {
        always {
            // One Allure report with the results of both stages.
            // LEAVE_AS_IS: the known-bug failures must not change the build result.
            allure commandline: 'Allure', includeProperties: false, resultPolicy: 'LEAVE_AS_IS',
                   results: [[path: 'allure-results']]

            // Removes the database password from the workspace
            bat '''
                @echo off
                del /Q "app\\application.yml" 2>nul
                exit /b 0
            '''
        }
    }
}