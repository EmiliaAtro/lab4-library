pipeline {
    agent any

    parameters {
        choice(name: 'APP_ENV', choices: ['dev', 'test'], description: 'Окружение для проверки конфигурации')
    }

    environment {
        PATH = "/opt/homebrew/bin:/usr/local/bin:${env.PATH}"
    }

    stages {
        stage('Build') {
            steps {
                sh 'mvn compile'
            }
        }
        stage('Static Analysis') {
            steps {
                sh 'mvn checkstyle:check'
            }
        }
        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }
        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }
        stage('Configuration Check') {
            steps {
                script {
                    if (!(params.APP_ENV in ['dev', 'test'])) {
                        error("Unsupported environment: ${params.APP_ENV}")
                    }
                    withEnv(["APP_ENV=${params.APP_ENV}"]) {
                        sh 'APP_CONFIG="config/$APP_ENV.properties" java -cp target/lab1_library-1.0-SNAPSHOT.jar by.ipprpo.library.ConfigApp --check'
                        sh 'APP_CONFIG="config/$APP_ENV.properties" java -cp target/lab1_library-1.0-SNAPSHOT.jar by.ipprpo.library.ConfigApp --demo'
                    }
                }
            }
        }
        stage('Renewal Access Check') {
            steps {
                script {
                    withEnv(["APP_ENV=${params.APP_ENV}"]) {
                        withCredentials([string(credentialsId: 'lab7-renewal-test-key', variable: 'RENEWAL_TEST_KEY')]) {
                            sh 'APP_CONFIG="config/$APP_ENV.properties" RENEWAL_REQUEST_KEY="$RENEWAL_TEST_KEY" java -cp target/lab1_library-1.0-SNAPSHOT.jar by.ipprpo.library.ConfigApp --renewal-check'
                        }
                    }
                }
            }
        }
    }
}
