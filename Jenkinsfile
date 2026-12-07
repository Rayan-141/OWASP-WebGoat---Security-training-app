pipeline {
    agent any

    parameters {
        string(name: 'WEBGOAT_BASE_URL', defaultValue: 'http://127.0.0.1:8090', description: 'Local or explicitly authorized WebGoat base URL')
        booleanParam(name: 'RUN_ALL_JMETER_PROFILES', defaultValue: false, description: 'Run the 5/20/50-user local load profiles')
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        disableConcurrentBuilds()
    }

    environment {
        WEBGOAT_BASE_URL = "${params.WEBGOAT_BASE_URL}"
    }

    stages {
        stage('Check tools and target') {
            steps {
                sh 'java -version && mvn -version && node --version && npm --version'
                sh 'curl -fsS --max-time 10 "$WEBGOAT_BASE_URL/WebGoat/login" -o /dev/null'
            }
        }

        stage('Selenium + TestNG + ExtentReports') {
            steps {
                dir('selenium-automation') {
                    sh 'mvn clean test'
                }
            }
        }

        stage('Cypress') {
            steps {
                dir('cypress-automation') {
                    sh 'npm ci'
                    sh 'env -u ELECTRON_RUN_AS_NODE npm run cy:run'
                }
            }
        }

        stage('JMeter baseline') {
            steps {
                sh 'mkdir -p reports/jmeter/results reports/jmeter/html'
                sh 'rm -rf reports/jmeter/html/baseline'
                sh 'rm -f reports/jmeter/results/baseline.jtl'
                sh 'jmeter -n -t jmeter/baseline-load-test.jmx -l reports/jmeter/results/baseline.jtl -e -o reports/jmeter/html/baseline'
            }
        }

        stage('JMeter full profiles') {
            when {
                expression { return params.RUN_ALL_JMETER_PROFILES }
            }
            steps {
                sh 'rm -rf reports/jmeter/html/normal reports/jmeter/html/higher'
                sh 'rm -f reports/jmeter/results/normal.jtl reports/jmeter/results/higher.jtl'
                sh 'jmeter -n -t jmeter/normal-load-test.jmx -l reports/jmeter/results/normal.jtl -e -o reports/jmeter/html/normal'
                sh 'jmeter -n -t jmeter/higher-load-test.jmx -l reports/jmeter/results/higher.jtl -e -o reports/jmeter/html/higher'
            }
        }
    }

    post {
        always {
            script {
                try {
                    sh 'node tools/postprocess_reports.js'
                } catch (error) {
                    echo "Report post-processing did not complete: ${error}"
                }
            }
            junit allowEmptyResults: true, testResults: 'selenium-automation/target/surefire-reports/*.xml'
            archiveArtifacts allowEmptyArchive: true, artifacts: 'reports/extent/**,reports/jmeter/results/**,reports/jmeter/html/**,docs/reports/**,screenshots/**,docs/screenshots/**,logs/**,cypress-automation/cypress/screenshots/**'
        }
    }
}
