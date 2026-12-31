// Configure a trusted agent with JDK 21, Maven, Playwright OS dependencies,
// Jenkins JUnit + Allure plugins, and an accessible, running training app.
pipeline {
    agent any
    options { disableConcurrentBuilds() }
    stages {
        stage('Install Chromium') {
            steps {
                script {
                    def cmd = 'mvn -B exec:java "-Dexec.args=install chromium"'
                    if (isUnix()) { sh cmd } else { bat cmd }
                }
            }
        }
        stage('Run tests') {
            steps {
                script {
                    def cmd = 'mvn -B clean test'
                    if (isUnix()) { sh cmd } else { bat cmd }
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/TEST-*.xml'
                    archiveArtifacts allowEmptyArchive: true, artifacts: 'target/cucumber.html'
                    allure results: [[path: 'target/allure-results']]
                }
            }
        }
    }
}
