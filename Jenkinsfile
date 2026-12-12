pipeline {
    agent any

    environment {
        PATH = "/opt/homebrew/bin:/usr/local/bin:${env.PATH}"
    }

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '15'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Selenium POM Suite') {
            steps {
                dir('selenium-pom-framework') {
                    sh 'mvn clean test -Dheadless=true'
                }
            }
        }

        stage('Cypress E2E Suite') {
            steps {
                dir('cypress-e2e') {
                    sh '''
                        export NVM_DIR="$HOME/.nvm"
                        [ -s "$NVM_DIR/nvm.sh" ] && . "$NVM_DIR/nvm.sh"
                        unset ELECTRON_RUN_AS_NODE
                        ([ -f package-lock.json ] && npm ci || npm install) && npx cypress run
                    '''
                }
            }
        }

        stage('JMeter Non-GUI Smoke & Report') {
            steps {
                dir('jmeter-performance') {
                    sh 'rm -rf results/html-report results/jenkins.jtl && mkdir -p results && jmeter -n -t test-plans/01_Catalogue_Search_Load.jmx -Jthreads=5 -Jrampup=5 -Jduration=15 -l results/jenkins.jtl -e -o results/html-report'
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts(
                artifacts: [
                    'selenium-pom-framework/target/reports/**',
                    'selenium-pom-framework/target/screenshots/**',
                    'selenium-pom-framework/target/logs/**',
                    'cypress-e2e/cypress/screenshots/**',
                    'jmeter-performance/results/**'
                ].join(', '),
                allowEmptyArchive: true
            )

            publishHTML(target: [
                reportName: 'Selenium ExtentReport',
                reportDir: 'selenium-pom-framework/target/reports',
                reportFiles: 'ExtentReport.html',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])

            publishHTML(target: [
                reportName: 'JMeter Performance Report',
                reportDir: 'jmeter-performance/results/html-report',
                reportFiles: 'index.html',
                keepAll: true,
                alwaysLinkToLastBuild: true,
                allowMissing: true
            ])
        }
    }
}
