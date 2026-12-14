# PayPal Clone - Test Automation Framework 🧪

Comprehensive test automation framework for the PayPal Clone microservices application.

---

## 📋 Quick Start

### **1️⃣ Install Dependencies**
```powershell
cd test-automation
mvn clean install
```

### **2️⃣ Start All Services**
```powershell
.\start-all-services.ps1
```

### **3️⃣ Verify Services Are Up**
```powershell
.\check-services-health.ps1
```

### **4️⃣ Run Tests**
```powershell
cd test-automation
mvn test
```

### **5️⃣ View Report**
```powershell
start test-automation\target\extent-reports\ExtentReport.html
```

---

## 🏗️ Architecture

```
paypal_clone/
├── user-service/           # User management (port 8081)
├── transaction-service/    # Transaction processing (port 8082)
├── wallet-service/         # Wallet operations (port 8083)
├── notification-service/   # Notifications (port 8084)
├── reward-service/         # Rewards (port 8085)
├── api-gateway/            # API Gateway (port 8080)
└── test-automation/        # 🧪 TEST FRAMEWORK
    ├── src/
    │   └── test/
    │       └── java/
    │           └── com/paypal/tests/
    │               ├── api/           # Individual service API tests
    │               │   ├── gateway/   # Gateway routing, CORS, security
    │               │   ├── user/      # User service tests
    │               │   ├── wallet/    # Wallet operations
    │               │   ├── transaction/ # Transaction tests
    │               │   ├── notification/ # Notification tests
    │               │   └── reward/    # Reward tests
    │               ├── integration/   # Cross-service integration tests
    │               └── e2e/           # End-to-end user journey tests
    ├── testng.xml             # Main test suite
    ├── testng-smoke.xml       # Quick smoke tests
    └── pom.xml                # Maven dependencies
```

---

## 🧪 Test Framework Stack

| Component | Technology | Purpose |
|-----------|-----------|---------|
| **Test Framework** | TestNG | Test organization, parallel execution, annotations |
| **API Testing** | REST Assured | HTTP client, fluent API, powerful assertions |
| **Reporting** | Extent Reports | HTML reports with screenshots and logs |
| **Build Tool** | Maven | Dependency management, test execution |
| **CI/CD** | Jenkins | Automated test execution |
| **Monitoring** | Prometheus + Grafana | Test metrics and dashboards |
| **Assertions** | Hamcrest | Readable, expressive assertions |

---

## 📊 Test Coverage

### **68 Total Test Cases**

| Test Suite | Tests | Description |
|------------|-------|-------------|
| **API Gateway** | 12 | Routing, JWT validation, CORS, rate limiting, health checks |
| **Authentication** | 10 | Signup, login, JWT generation, token validation |
| **User Service** | 8 | User CRUD operations, profile management |
| **Wallet Service** | 12 | Wallet creation, funding, withdrawal, balance checks |
| **Transaction Service** | 10 | Money transfers, transaction history, status checks |
| **Notification Service** | 8 | Email/SMS triggers, notification history |
| **Reward Service** | 6 | Points calculation, reward redemption |
| **Integration Tests** | 2 | Cross-service workflows |

---

## ✅ What Gets Tested

### **✅ API Gateway Tests**
- JWT authentication and authorization
- Route forwarding to microservices
- CORS configuration
- Rate limiting
- Error handling (401, 403, 404, 503)
- Health check endpoints
- Request/response logging

### **✅ User Service Tests**
- User registration (email, phone validation)
- Login with JWT generation
- Password encryption
- Profile retrieval and updates
- User search
- Duplicate user prevention

### **✅ Wallet Service Tests**
- Wallet creation for new users
- Funding wallet (add money)
- Withdrawal from wallet
- Balance inquiries
- Insufficient balance handling
- Transaction limits
- Wallet status checks

### **✅ Transaction Service Tests**
- Money transfer between wallets
- Transaction history retrieval
- Transaction status tracking
- Failed transaction handling
- Transaction ID generation
- Amount validation

### **✅ Notification Service Tests**
- Email notification triggers
- SMS notification triggers
- Notification templates
- Delivery status tracking
- User notification preferences

### **✅ Reward Service Tests**
- Cashback calculation
- Points accumulation
- Reward tier management
- Redemption processing

### **✅ Integration Tests**
- Complete user registration → wallet creation flow
- End-to-end money transfer with notifications
- Failed transaction handling across services

---

## 🚀 Test Execution Options

### **Option 1: Run All Tests**
```powershell
cd test-automation
mvn test
```

### **Option 2: Run Smoke Tests Only**
```powershell
mvn test -DsuiteXmlFile=testng-smoke.xml
```

### **Option 3: Run Specific Test Class**
```powershell
mvn test -Dtest=AuthenticationTests
```

### **Option 4: Run Tests by Package**
```powershell
mvn test -Dtest=com.paypal.tests.api.gateway.*
```

### **Option 5: Run in IntelliJ**
See [INTELLIJ_TEST_GUIDE.md](INTELLIJ_TEST_GUIDE.md)

---

## 📈 Test Reports

### **Extent Reports (Primary)**
- **Location:** `test-automation/target/extent-reports/ExtentReport.html`
- **Features:**
  - Beautiful dashboard with pie charts
  - Test execution timeline
  - Detailed logs with request/response
  - Screenshots on failures
  - Test categorization
  - Execution trends

### **TestNG Reports**
- **Location:** `test-automation/target/surefire-reports/index.html`
- **Features:**
  - Standard TestNG HTML reports
  - Test method details
  - Console output logs

### **Maven Surefire Reports**
- **Location:** `test-automation/target/surefire-reports/`
- **Features:**
  - XML reports for CI/CD integration
  - Per-test execution time
  - Failure stack traces

---

## 🛠️ Automation Scripts

### **Start All Services**
```powershell
.\start-all-services.ps1
```
Opens 6 PowerShell windows, one for each microservice.

### **Check Service Health**
```powershell
.\check-services-health.ps1
```
Verifies all services are UP by calling `/actuator/health`.

### **Stop All Services**
```powershell
.\stop-all-services.ps1
```
Gracefully stops all running Java processes.

---

## 🧩 Framework Features

### **1. Test Data Builders**
```java
User user = UserTestDataBuilder.builder()
    .withEmail("test@example.com")
    .withPhone("+1234567890")
    .withPassword("Test@1234")
    .build();
```

### **2. Base Test Classes**
- `BaseAPITest` - Common setup for all API tests
- `BaseIntegrationTest` - Setup for integration tests
- Automatic JWT token management
- Request/response logging

### **3. Custom Assertions**
```java
response.then()
    .statusCode(200)
    .body("status", equalTo("success"))
    .body("data.balance", greaterThan(0));
```

### **4. Extent Report Integration**
- Automatic screenshot capture on failure
- Request/response logging
- Test categorization (@Category)
- Priority levels (@Test(priority = 1))

### **5. Environment Configuration**
```properties
# test-automation/src/test/resources/config.properties
base.url=http://localhost:8080
user.service.url=http://localhost:8081
wallet.service.url=http://localhost:8083
...
```

---

## 🐛 Troubleshooting

### **Problem: Jackson Version Conflict**
```
Error: com.fasterxml.jackson.databind.JsonMappingException
Solution: 
cd test-automation
mvn clean install
```

### **Problem: Services Not Running**
```
Error: 503 Service Unavailable
Solution:
.\start-all-services.ps1
.\check-services-health.ps1
```

### **Problem: Tests Fail with 401 Unauthorized**
```
Check if:
1. API Gateway is running (port 8080)
2. User Service is running (port 8081)
3. JWT token generation is working
Note: Some tests SHOULD get 401 (testing auth)
```

### **Problem: Port Already in Use**
```
Error: Port 8080 is already in use
Solution:
.\stop-all-services.ps1
Wait 10 seconds
.\start-all-services.ps1
```

---

## 📚 Documentation

- **[INTELLIJ_TEST_GUIDE.md](INTELLIJ_TEST_GUIDE.md)** - Complete guide for running tests in IntelliJ
- **[ISSUES_FIXED.md](ISSUES_FIXED.md)** - Log of issues fixed during development
- **[Jenkins Pipelines](jenkins-ci/)** - CI/CD pipeline configurations
- **[Monitoring Setup](monitoring/)** - Prometheus and Grafana configs

---

## 🎯 CI/CD Integration

### **Jenkins Pipeline**
```groovy
// Automated test execution on every commit
pipeline {
    stages {
        stage('Build') { ... }
        stage('Test') {
            steps {
                sh 'mvn test'
            }
        }
        stage('Report') {
            steps {
                publishHTML(target: [
                    reportDir: 'test-automation/target/extent-reports',
                    reportFiles: 'ExtentReport.html',
                    reportName: 'Test Report'
                ])
            }
        }
    }
}
```

### **Prometheus Metrics**
- Test execution duration
- Pass/fail rates
- API response times
- Service availability

### **Grafana Dashboards**
- Real-time test execution monitoring
- Historical trends
- Service health indicators

---

## 🔧 Configuration

### **Test Timeouts**
```java
// In BaseAPITest.java
RestAssured.config = RestAssured.config()
    .httpClient(HttpClientConfig.httpClientConfig()
        .setParam(CoreConnectionPNames.CONNECTION_TIMEOUT, 5000)
        .setParam(CoreConnectionPNames.SO_TIMEOUT, 5000));
```

### **Parallel Execution**
```xml
<!-- In testng.xml -->
<suite name="PayPal Test Suite" parallel="classes" thread-count="4">
```

### **Retry Failed Tests**
```java
// Automatic retry on failure (implemented in BaseAPITest)
@Test(retryAnalyzer = RetryAnalyzer.class)
```

---

## 📦 Dependencies

```xml
<dependencies>
    <!-- REST Assured for API testing -->
    <dependency>
        <groupId>io.rest-assured</groupId>
        <artifactId>rest-assured</artifactId>
        <version>5.3.0</version>
    </dependency>
    
    <!-- TestNG for test framework -->
    <dependency>
        <groupId>org.testng</groupId>
        <artifactId>testng</artifactId>
        <version>7.7.1</version>
    </dependency>
    
    <!-- Extent Reports for HTML reporting -->
    <dependency>
        <groupId>com.aventstack</groupId>
        <artifactId>extentreports</artifactId>
        <version>5.0.9</version>
    </dependency>
    
    <!-- Jackson for JSON processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.19.0</version>
    </dependency>
</dependencies>
```

---

## 🎓 Best Practices Implemented

✅ **DRY Principle** - Reusable base classes and utilities  
✅ **Page Object Model** - Adapted for API testing  
✅ **Test Data Builders** - Clean, fluent test data creation  
✅ **Separation of Concerns** - API, Integration, E2E separated  
✅ **Meaningful Test Names** - `shouldReturnUnauthorizedWhenTokenMissing()`  
✅ **Proper Assertions** - Using Hamcrest matchers  
✅ **Logging** - Request/response logging with filters  
✅ **Reporting** - Multiple report formats  
✅ **CI/CD Ready** - Maven, Jenkins, Prometheus integration  
✅ **Environment Agnostic** - Configurable base URLs  
✅ **Health Checks** - Verify services before testing  

---

## 🏆 Interview Talking Points

### **Framework Design**
- "Built on REST Assured + TestNG for robust API testing"
- "Implements test data builders for maintainability"
- "Separates API, integration, and E2E tests"
- "Includes custom listeners and retry logic"

### **Coverage**
- "68 automated tests across 6 microservices"
- "Covers happy paths, edge cases, and error scenarios"
- "Tests authentication, authorization, and business logic"

### **Automation**
- "One-command service startup and health checking"
- "Integrated with Jenkins for CI/CD"
- "Prometheus metrics for test monitoring"
- "Multiple report formats for different audiences"

### **Real-World Considerations**
- "Environment-agnostic configuration"
- "Automatic token management for auth"
- "Parallel execution for faster feedback"
- "Comprehensive error handling and logging"

---

## 📞 Support

For questions or issues:
1. Check [INTELLIJ_TEST_GUIDE.md](INTELLIJ_TEST_GUIDE.md)
2. Review [ISSUES_FIXED.md](ISSUES_FIXED.md)
3. Run health check: `.\check-services-health.ps1`

---

## 📝 License

This is a demo project for educational purposes.

---

**Built with ❤️ for the Akamai interview** 🚀

Ready to demonstrate professional test automation skills!
