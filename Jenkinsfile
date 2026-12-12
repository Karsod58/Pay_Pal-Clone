pipeline {
    agent any
    
    tools {
        maven 'Maven-3.9.6'
        jdk 'JDK-17'
    }
    
    environment {
        MAVEN_OPTS = '-Xmx1024m'
    }
    
    stages {
        stage('Checkout') {
            steps {
                echo 'Checking out code from repository...'
                checkout scm
            }
        }
        
        stage('Build All Services') {
            parallel {
                stage('Build User Service') {
                    steps {
                        dir('user-service') {
                            bat 'mvn clean package -DskipTests'
                        }
                    }
                }
                
                stage('Build Wallet Service') {
                    steps {
                        dir('wallet-service') {
                            bat 'mvn clean package -DskipTests'
                        }
                    }
                }
                
                stage('Build Transaction Service') {
                    steps {
                        dir('transaction-service') {
                            bat 'mvn clean package -DskipTests'
                        }
                    }
                }
                
                stage('Build Notification Service') {
                    steps {
                        dir('notification-service') {
                            bat 'mvn clean package -DskipTests'
                        }
                    }
                }
                
                stage('Build Reward Service') {
                    steps {
                        dir('reward-service') {
                            bat 'mvn clean package -DskipTests'
                        }
                    }
                }
                
                stage('Build API Gateway') {
                    steps {
                        dir('api-gateway') {
                            bat 'mvn clean package -DskipTests'
                        }
                    }
                }
            }
        }
        
        stage('Unit Tests') {
            parallel {
                stage('Test User Service') {
                    steps {
                        dir('user-service') {
                            bat 'mvn test'
                        }
                    }
                }
                
                stage('Test Wallet Service') {
                    steps {
                        dir('wallet-service') {
                            bat 'mvn test'
                        }
                    }
                }
                
                stage('Test Transaction Service') {
                    steps {
                        dir('transaction-service') {
                            bat 'mvn test'
                        }
                    }
                }
                
                stage('Test Notification Service') {
                    steps {
                        dir('notification-service') {
                            bat 'mvn test'
                        }
                    }
                }
                
                stage('Test Reward Service') {
                    steps {
                        dir('reward-service') {
                            bat 'mvn test'
                        }
                    }
                }
                
                stage('Test API Gateway') {
                    steps {
                        dir('api-gateway') {
                            bat 'mvn test'
                        }
                    }
                }
            }
        }
        
        stage('Integration Tests') {
            steps {
                echo 'Running integration tests...'
                dir('test-automation') {
                    bat 'mvn test -DsuiteXmlFile=testng-integration.xml'
                }
            }
        }
        
        stage('API Tests') {
            steps {
                echo 'Running API tests...'
                dir('test-automation') {
                    bat 'mvn test'
                }
            }
        }
        
        stage('Archive Artifacts') {
            steps {
                echo 'Archiving artifacts...'
                archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
            }
        }
    }
    
    post {
        always {
            echo 'Publishing test results...'
            junit '**/target/surefire-reports/*.xml'
            
            publishHTML([
                allowMissing: false,
                alwaysLinkToLastBuild: true,
                keepAll: true,
                reportDir: 'test-automation/target/extent-reports',
                reportFiles: 'ExtentReport.html',
                reportName: 'Test Automation Report'
            ])
        }
        
        success {
            echo 'Build succeeded!'
        }
        
        failure {
            echo 'Build failed!'
        }
    }
}
