pipeline {
    agent any

    options {
        disableConcurrentBuilds()
        skipDefaultCheckout()
    }

    parameters {
        choice(name: 'SUITE', choices: ['Smoke', 'M4', 'Full'],
               description: 'Run the app health check, the M4 scenarios, or the full suite')
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm
            }
        }

        stage('Run tests') {
            steps {
                withCredentials([file(credentialsId: 'qa-training-app-yml',
                                      variable: 'QA_APP_YAML')]) {
                    sh '''
                        set +x
                        set -eu
                        trap 'rm -f app/application.yml' EXIT
                        install -m 600 "$QA_APP_YAML" app/application.yml

                        case "${SUITE:-Smoke}" in
                            Smoke) set -- '-Dcucumber.filter.tags=@M6-API-15' ;;
                            M4)    set -- '-Dcucumber.filter.tags=@M4' ;;
                            Full)  set -- ;;
                        esac

                        mvn -B -Dheadless=true "$@" clean test
                    '''
                }
            }
            post {
                always {
                    junit testResults: 'target/surefire-reports/TEST-*.xml',
                          allowEmptyResults: true
                    archiveArtifacts artifacts: 'target/cucumber-report.html',
                                     allowEmptyArchive: true
                }
            }
        }
    }
}
