pipeline {
    agent any

    tools {
        maven 'Maven-3.9'
        jdk 'JDK-17'
    }

    stages {
        stage('Checkout from GitHub') {
            steps {
                git branch: 'main', url: 'https://github.com<your-username>/ecommerce-hybrid-framework.git'
            }
        }

        stage('Run Hybrid API & UI Tests') {
            steps {
                sh 'mvn clean test -Dheadless=true'
            }
        }
    }

    post {
        always {
            // Archives TestNG XML results and publishes Extent HTML Report
            junit '**/target/surefire-reports/*.xml'
            publishHTML(target: [
                allowMissing: false,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'reports',
                reportFiles: 'ExtentReport.html',
                reportName: 'Extent Automation Report'
            ])
        }
    }
}
