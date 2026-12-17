pipeline {
    agent any

    environment {
        SE_CACHE_PATH = "${WORKSPACE}\\target\\selenium-cache"
    }

    stages {
        stage('Checkout from GitHub') {
            steps {
                checkout scm
            }
        }

        stage('Run Hybrid API & UI Tests') {
            steps {
                bat 'mvn clean test -Dheadless=true'
            }
        }
    }

    post {
        always {
            junit '**/target/surefire-reports/*.xml'
            publishHTML(target: [
                allowMissing: true,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'reports',
                reportFiles: 'ExtentReport.html',
                reportName: 'Extent Automation Report'
            ])
        }
    }
}
