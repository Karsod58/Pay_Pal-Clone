# CI/CD Pipeline Architecture - PayPal Clone

## Overview

Comprehensive Jenkins-based CI/CD pipeline for PayPal Clone microservices with parallel builds, automated testing, and artifact management.

## Pipeline Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Master Pipeline                           │
│                   (Jenkinsfile)                              │
└─────────────────────────────────────────────────────────────┘
                            │
        ┌───────────────────┼───────────────────┐
        │                   │                   │
        ▼                   ▼                   ▼
┌──────────────┐    ┌──────────────┐    ┌──────────────┐
│   Parallel   │    │   Parallel   │    │  Sequential  │
│  Build Stage │    │  Test Stage  │    │Test Execution│
└──────────────┘    └──────────────┘    └──────────────┘
        │                   │                   │
    ┌───┴───┬───┬───┬───┬──┐  ┌───┴───┬───┬───┬───┬──┐  │
    ▼       ▼   ▼   ▼   ▼  ▼  ▼       ▼   ▼   ▼   ▼  ▼  ▼
  User  Wallet Txn Not Rwd GW User  Wallet Txn Not Rwd GW API
Service Service Svc Svc Svc    Test   Test Test Test Test  Tests
```

## Pipeline Stages

### Stage 1: Checkout

```groovy
stage('Checkout') {
    steps {
        echo 'Checking out code from repository...'
        checkout scm
    }
}
```

**Purpose**: Pull latest code from Git repository

**Duration**: ~5-10 seconds

### Stage 2: Parallel Build

```groovy
stage('Build All Services') {
    parallel {
        stage('Build User Service') { ... }
        stage('Build Wallet Service') { ... }
        stage('Build Transaction Service') { ... }
        stage('Build Notification Service') { ... }
        stage('Build Reward Service') { ... }
        stage('Build API Gateway') { ... }
    }
}
```

**Purpose**: Build all 6 services in parallel using Maven

**Commands**:
```bash
mvn clean package -DskipTests
```

**Duration**: ~2-3 minutes (parallel)

**Outputs**: 
- JAR files in each service's `target/` directory
- Compilation logs

### Stage 3: Parallel Unit Tests

```groovy
stage('Unit Tests') {
    parallel {
        stage('Test User Service') { ... }
        stage('Test Wallet Service') { ... }
        stage('Test Transaction Service') { ... }
        stage('Test Notification Service') { ... }
        stage('Test Reward Service') { ... }
        stage('Test API Gateway') { ... }
    }
}
```

**Purpose**: Run unit tests for all services in parallel

**Commands**:
```bash
mvn test
```

**Duration**: ~1-2 minutes (parallel)

**Outputs**:
- Test results in `target/surefire-reports/`
- JUnit XML reports

### Stage 4: Integration Tests

```groovy
stage('Integration Tests') {
    steps {
        dir('test-automation') {
            bat 'mvn test -DsuiteXmlFile=testng-integration.xml'
        }
    }
}
```

**Purpose**: Run integration tests for service-to-service communication

**Duration**: ~2-3 minutes

**Requirements**:
- All services must be running
- Kafka and Redis must be available

### Stage 5: API Tests

```groovy
stage('API Tests') {
    steps {
        dir('test-automation') {
            bat 'mvn test'
        }
    }
}
```

**Purpose**: Run comprehensive API tests for all endpoints

**Duration**: ~3-5 minutes

**Tests Executed**: 56+ test cases

### Stage 6: Archive Artifacts

```groovy
stage('Archive Artifacts') {
    steps {
        archiveArtifacts artifacts: '**/target/*.jar', fingerprint: true
    }
}
```

**Purpose**: Archive build artifacts for deployment

**Artifacts Saved**:
- user-service-0.0.1-SNAPSHOT.jar
- wallet-service-0.0.1-SNAPSHOT.jar
- transaction-service-0.0.1-SNAPSHOT.jar
- notification-service-0.0.1-SNAPSHOT.jar
- reward-service-0.0.1-SNAPSHOT.jar
- api-gateway-0.0.1-SNAPSHOT.jar

### Post Actions

```groovy
post {
    always {
        junit '**/target/surefire-reports/*.xml'
        publishHTML([...])
    }
    success {
        echo 'Build succeeded!'
    }
    failure {
        echo 'Build failed!'
    }
}
```

**Purpose**: 
- Publish test results
- Generate HTML reports
- Send notifications

## Individual Service Pipelines

Each service has its own pipeline in `jenkins/` directory:

### User Service Pipeline

**File**: `jenkins/Jenkinsfile.user-service`

**Stages**:
1. Checkout
2. Build (mvn clean install -DskipTests)
3. Unit Tests (mvn test)
4. Package (mvn package)
5. Archive JAR artifact

**Trigger**: Manual or on push to user-service/

### Wallet Service Pipeline

**File**: `jenkins/Jenkinsfile.wallet-service`

**Same stages as User Service**

### Transaction Service Pipeline

**File**: `jenkins/Jenkinsfile.transaction-service`

**Same stages as User Service**

### Notification Service Pipeline

**File**: `jenkins/Jenkinsfile.notification-service`

**Same stages as User Service**

### Reward Service Pipeline

**File**: `jenkins/Jenkinsfile.reward-service`

**Same stages as User Service**

### API Gateway Pipeline

**File**: `jenkins/Jenkinsfile.api-gateway`

**Same stages as User Service**

### Test Automation Pipeline

**File**: `jenkins/Jenkinsfile.test-automation`

**Stages**:
1. Checkout
2. Build test-automation module
3. Run API Tests
4. Run Integration Tests
5. Run E2E Tests
6. Generate Extent Reports
7. Publish HTML Reports

## Pipeline Configuration

### Tools Configuration

```groovy
tools {
    maven 'Maven-3.9.6'
    jdk 'JDK-17'
}
```

**Required Configuration in Jenkins**:
- Maven 3.9.6 installed and configured
- JDK 17 installed and configured

### Environment Variables

```groovy
environment {
    MAVEN_OPTS = '-Xmx1024m'
}
```

## Creating Jenkins Jobs

### Master Pipeline Job

1. Jenkins → New Item
2. Name: `PayPal-Clone-Master-Pipeline`
3. Type: Pipeline
4. Configuration:
   - Definition: Pipeline script from SCM
   - SCM: Git
   - Repository URL: `file:///D:/Desktop/paypal_clone`
   - Script Path: `Jenkinsfile`

### Individual Service Jobs

Repeat for each service:

1. Jenkins → New Item
2. Name: `User-Service-Pipeline` (or respective service)
3. Type: Pipeline
4. Configuration:
   - Definition: Pipeline script from SCM
   - SCM: Git
   - Repository URL: `file:///D:/Desktop/paypal_clone`
   - Script Path: `jenkins/Jenkinsfile.user-service`

## Build Triggers

### Manual Trigger

- Click "Build Now" button
- Immediate execution

### SCM Polling

Configure in Jenkins job:

```
Build Triggers:
  ☑ Poll SCM
  Schedule: H/5 * * * *  (every 5 minutes)
```

### Webhook Trigger

For GitHub/GitLab integration:

```
Build Triggers:
  ☑ GitHub hook trigger for GITScm polling
```

**Webhook URL**: `http://your-jenkins-url:8090/github-webhook/`

### Scheduled Builds

```
Build Triggers:
  ☑ Build periodically
  Schedule: H 2 * * *  (daily at 2 AM)
```

## Viewing Build Results

### Console Output

1. Click on build number (e.g., #1)
2. Click "Console Output"
3. View real-time logs

### Test Results

1. Build page → "Test Result"
2. View pass/fail statistics
3. Drill down to individual test failures

### HTML Reports

1. Build page → "Test Automation Report"
2. View Extent Reports with beautiful visualizations
3. See test execution timeline

### Artifacts

1. Build page → "Build Artifacts"
2. Download JAR files
3. Use for deployment

## Pipeline Best Practices

### 1. Parallel Execution

✅ **Do**: Run independent stages in parallel
```groovy
parallel {
    stage('Build User') { ... }
    stage('Build Wallet') { ... }
}
```

❌ **Don't**: Run everything sequentially

### 2. Fail Fast

✅ **Do**: Fail build immediately on critical errors
```groovy
bat 'mvn test || exit 1'
```

### 3. Test Pyramid

- Many unit tests (fast, isolated)
- Some integration tests (medium speed)
- Few E2E tests (slow, comprehensive)

### 4. Caching

Configure Maven cache for faster builds:
```groovy
options {
    buildDiscarder(logRotator(numToKeepStr: '10'))
}
```

### 5. Notifications

Add email/Slack notifications:
```groovy
post {
    failure {
        emailext subject: "Build Failed: ${env.JOB_NAME} #${env.BUILD_NUMBER}",
                 body: "Check console output at ${env.BUILD_URL}",
                 to: "team@example.com"
    }
}
```

## Troubleshooting

### Build Fails at Checkout

**Problem**: Can't access repository

**Solution**:
- Check repository URL is correct
- Verify Git is installed: `git --version`
- Check credentials if using remote repo

### Build Fails at Compile

**Problem**: Compilation errors

**Solution**:
- Run locally: `mvn clean install`
- Fix compilation errors
- Check Java version: `java -version` (should be 17)

### Tests Fail

**Problem**: Test failures

**Solution**:
- Check services are running
- Review test logs in Extent Report
- Run tests locally: `cd test-automation && mvn test`

### Maven Not Found

**Problem**: "mvn: command not found"

**Solution**:
- Install Maven
- Configure in Jenkins: Manage Jenkins → Global Tool Configuration
- Add to PATH: `C:\apache-maven-3.9.6\bin`

### Out of Memory

**Problem**: Java heap space error

**Solution**:
```groovy
environment {
    MAVEN_OPTS = '-Xmx2048m'
}
```

## Performance Optimization

### 1. Skip Unnecessary Steps

Skip tests during build if already run:
```groovy
bat 'mvn clean package -DskipTests'
```

### 2. Use Build Cache

Configure local Maven repository:
```groovy
bat 'mvn -Dmaven.repo.local=.m2/repository clean install'
```

### 3. Parallel Builds

Always use parallel stages for independent tasks

### 4. Resource Allocation

Allocate sufficient resources to Jenkins:
- 4GB+ RAM
- 2+ CPU cores
- 20GB+ disk space

## Deployment Stage (Future)

### Planned Deployment Pipeline

```groovy
stage('Deploy to Dev') {
    when {
        branch 'develop'
    }
    steps {
        // Copy JARs to deployment directory
        // Restart services
        // Run smoke tests
    }
}

stage('Deploy to Production') {
    when {
        branch 'main'
    }
    steps {
        input message: 'Deploy to Production?'
        // Blue-green deployment
        // Health checks
        // Rollback capability
    }
}
```

## Metrics and Monitoring

### Track in Jenkins

- Build success rate
- Average build duration
- Test pass rate
- Code coverage trends
- Build queue time

### Integration with Prometheus

Export Jenkins metrics to Prometheus:
1. Install Prometheus Plugin
2. Configure metrics endpoint
3. Add to prometheus.yml

## Security Best Practices

1. **Don't store credentials in Jenkinsfile**
   - Use Jenkins Credentials
   - Reference as environment variables

2. **Limit permissions**
   - Configure role-based access
   - Use separate accounts for CI

3. **Scan dependencies**
   - Run OWASP dependency check
   - Fail build on high severity

4. **Use HTTPS**
   - Configure SSL for Jenkins
   - Use secure webhooks

## References

- [Jenkins Pipeline Syntax](https://www.jenkins.io/doc/book/pipeline/syntax/)
- [Maven Lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
- [TestNG Documentation](https://testng.org/doc/documentation-main.html)
- [REST Assured](https://rest-assured.io/)

## Conclusion

Robust CI/CD pipeline with:
- ✅ Parallel execution for speed
- ✅ Comprehensive test coverage
- ✅ Automated reporting
- ✅ Artifact management
- ✅ Windows compatibility
- ✅ SDET best practices

Ready for production use and continuous deployment integration.
