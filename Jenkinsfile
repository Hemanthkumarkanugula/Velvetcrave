pipeline {
    agent any

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build WAR') {
            steps {
                sh '''
                    java -version
                    mvn --version
                    mvn --batch-mode clean verify
                '''
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv(
                    installationName: 'SonarQube',
                    credentialsId: 'velvetcrave-sonar-token'
        ) {
               sh '''
                  mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar \
                    -Dsonar.projectKey=velvetcrave \
                    -Dsonar.qualitygate.wait=true \
                    -Dsonar.qualitygate.timeout=300
                  '''
        }
    }
}
            

        stage('Archive WAR') {
            steps {
                archiveArtifacts artifacts: 'target/velvetcrave.war', fingerprint: true
            }
        }
    }
}

