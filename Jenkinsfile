def mvn(String args) {
    if (isUnix()) {
        sh "sh mvnw -B ${args}"
    } else {
        bat "mvnw.cmd -B ${args}"
    }
}

pipeline {
    agent any

    triggers {
        pollSCM('* * * * *')
    }

    options {
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                script { mvn('clean compile') }
            }
        }

        stage('Unit Test') {
            steps {
                script { mvn('test') }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Integration Test') {
            steps {
                script { mvn('verify -DskipUnitTests=true') }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'target/failsafe-reports/*.xml'
                }
            }
        }
    }

    post {
        success {
            echo 'Tum asamalar basarili.'
        }
        failure {
            echo 'Pipeline basarisiz oldu, deploy yapilmayacak.'
        }
    }
}
