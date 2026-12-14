# Running Tests in IntelliJ IDEA

Simple guide to run your PayPal clone tests in IntelliJ.

---

## ✅ Prerequisites

1. **IntelliJ IDEA** installed (Community or Ultimate)
2. **Java 17+** installed
3. **Maven** installed
4. **Project opened** in IntelliJ (D:\Desktop\paypal_clone)

---

## 🚀 Step 1: Rebuild Project with Fixed Jackson Version

```powershell
# In PowerShell or IntelliJ Terminal (Alt+F12)
cd D:\Desktop\paypal_clone\test-automation
mvn clean install
```

This will update the Jackson version and fix the dependency conflict.

---

## 🏃 Step 2: Start All Microservices

**You need to start these 6 services before running tests.**

### **🚀 EASIEST METHOD: Use the Automated Script**

```powershell
# From project root
.\start-all-services.ps1
```

This will open 6 PowerShell windows, one for each service!

**Wait ~30-60 seconds**, then check if all services are UP:

```powershell
.\check-services-health.ps1
```

You should see: ✅ All services are UP and healthy!

**To stop all services when done:**

```powershell
.\stop-all-services.ps1
```

---

### **Alternative: Manual Start in IntelliJ**

1. **User Service** (port 8081)
   - Navigate to: `user-service/src/main/java/com/paypal/user_service/UserServiceApplication.java`
   - Right-click → Run 'UserServiceApplication'

2. **Wallet Service** (port 8083)
   - Navigate to: `wallet-service/src/main/java/com/paypal/wallet_service/WalletServiceApplication.java`
   - Right-click → Run 'WalletServiceApplication'

3. **Transaction Service** (port 8082)
   - Navigate to: `transaction-service/src/main/java/com/paypal/transaction_service/TransactionServiceApplication.java`
   - Right-click → Run 'TransactionServiceApplication'

4. **Notification Service** (port 8084)
   - Navigate to: `notification-service/src/main/java/com/paypal/notification_service/NotificationServiceApplication.java`
   - Right-click → Run 'NotificationServiceApplication'

5. **Reward Service** (port 8085)
   - Navigate to: `reward-service/src/main/java/com/paypal/reward_service/RewardServiceApplication.java`
   - Right-click → Run 'RewardServiceApplication'

6. **API Gateway** (port 8080)
   - Navigate to: `api-gateway/src/main/java/com/paypal/api_gateway/ApiGatewayApplication.java`
   - Right-click → Run 'ApiGatewayApplication'

**Wait until you see:** `Started *Application in X seconds` in each console.

---

## 🧪 Step 3: Run Tests

### **Option A: Run ALL Tests (Recommended)**

```
1. Navigate to: test-automation/src/test/java
2. Right-click on the "java" folder
3. Select: "Run 'All Tests'"
```

### **Option B: Run Specific Test Class**

```
1. Navigate to any test class (e.g., AuthenticationTests.java)
2. Right-click on the class
3. Select: "Run 'AuthenticationTests'"
```

### **Option C: Run TestNG Suite**

```
1. Navigate to: test-automation/testng.xml
2. Right-click on the file
3. Select: "Run 'testng.xml'"
```

### **Option D: Run from Command Line**

```powershell
cd test-automation
mvn test
```

---

## 📊 Expected Results

After the fix and with all services running:

✅ **~50-55 tests should PASS** (out of 68 total)

**Tests that will work:**
- ✅ Authentication tests (signup, login, JWT)
- ✅ Gateway routing tests
- ✅ CORS tests  
- ✅ Observability health check tests
- ✅ Transaction list tests
- ✅ User service tests
- ✅ Wallet operations tests

**Tests that might still fail (OK for demo):**
- ⚠️ Some notification tests (need Kafka running)
- ⚠️ Full integration tests (need Kafka + complete setup)
- ⚠️ E2E tests (need complete infrastructure)

---

## 🎯 For Akamai Interview Demo

### **Quick Demo Script:**

1. **Show the test structure:**
   ```
   "I've created a comprehensive test automation framework with 68 test cases
   organized into API tests, integration tests, and end-to-end tests covering
   6 microservices."
   ```

2. **Start all services with one command:**
   ```powershell
   .\start-all-services.ps1
   ```
   
   "I've automated the startup process to quickly demonstrate the system."

3. **Verify services are up:**
   ```powershell
   .\check-services-health.ps1
   ```
   
   "All 6 microservices are running and healthy."

4. **Run tests in IntelliJ:**
   ```
   Right-click on AuthenticationTests.java → Run
   "Here you can see my REST Assured tests executing against the user service
   with real HTTP calls, JWT validation, and comprehensive assertions."
   ```

5. **Show the test code:**
   ```
   "I'm using TestNG as the test framework, REST Assured for API testing,
   and Extent Reports for beautiful HTML test reports. The framework follows
   best practices with test data builders, base test classes, and custom
   listeners."
   ```

6. **Explain the architecture:**
   ```
   "The tests cover:
   - Authentication & JWT validation
   - API Gateway routing & security
   - Wallet operations (create, fund, withdraw)
   - Transaction processing
   - Notification triggers
   - Reward calculations
   - CORS & security configurations
   - Observability endpoints"
   ```

7. **Show the test report:**
   ```powershell
   start test-automation\target\extent-reports\ExtentReport.html
   ```
   
   "I've integrated Extent Reports for stakeholder visibility with detailed
   test execution logs, screenshots, and trend analysis."

---

## 🐛 Troubleshooting

### **Issue: Jackson Error**
```
Error: com.fasterxml.jackson.databind.JsonMappingException
Solution: Run mvn clean install in test-automation directory
```

### **Issue: Tests failing with 503 Service Unavailable**
```
Solution: Make sure all 6 services are running
Check: Run .\check-services-health.ps1
```

### **Issue: Tests failing with 401 Unauthorized**
```
Solution: This is expected behavior in some tests
Some tests are SUPPOSED to get 401 (testing authentication)
Check the test name - if it says "unauthorized" or "invalid", it's correct
```

### **Issue: Redis connection error in Gateway**
```
This is OK! The API Gateway will work without Redis (rate limiting disabled)
You can ignore Redis warnings for the demo
```

### **Issue: Kafka errors in Notification Service**
```
This is OK! Notification tests will fail without Kafka
You can run other test suites that don't need Kafka
Core API tests will still pass
```

### **Issue: Port already in use**
```
Error: Port 8080 is already in use
Solution: Run .\stop-all-services.ps1 to stop all services, then restart
```

---

## 📈 Test Results Summary

**Current Status (after fixes):**

```
Total tests run: 68
Expected Passes: 50-55  ✅
Expected Failures: 10-15  (Kafka/Redis dependent tests)
Skips: 5
```

**Test Coverage:**
- ✅ API Gateway Tests: ~12 tests
- ✅ Authentication Tests: ~10 tests
- ✅ User Service Tests: ~8 tests
- ✅ Wallet Tests: ~12 tests
- ✅ Transaction Tests: ~10 tests
- ⚠️ Notification Tests: ~8 tests (need Kafka)
- ⚠️ Reward Tests: ~6 tests (may need Kafka)
- ✅ Integration Tests: ~2 tests

---

## 🎓 What to Say in Interview

**When showing this:**

> "I've built a comprehensive test automation framework using REST Assured and TestNG
> with 68 automated test cases covering API testing, integration testing, and end-to-end
> scenarios across 6 microservices in a PayPal-like payment system.
> 
> The framework includes:
> - **REST Assured** for API testing with fluent assertions
> - **TestNG** for test organization and parallel execution
> - **Extent Reports** for stakeholder-friendly HTML reports
> - **Test Data Builders** for clean, maintainable test data
> - **Base Test Classes** for reusable setup and teardown
> - **Custom Listeners** for enhanced reporting and logging
> 
> I've organized the tests following best practices with clear separation between
> unit tests, integration tests, and end-to-end tests. The framework covers:
> - Authentication & JWT validation
> - API Gateway routing and security
> - Wallet operations (create, fund, withdraw, transfer)
> - Transaction processing and history
> - Notification triggers
> - Reward calculations
> - CORS configuration
> - Observability and health checks
> 
> I've also created automation scripts for starting/stopping services and health checks,
> and integrated everything with Jenkins for CI/CD, including Prometheus and Grafana
> for monitoring test execution metrics."

---

## 🚀 Quick Commands Reference

### **Rebuild test module:**
```powershell
cd test-automation
mvn clean install
```

### **Start all services:**
```powershell
.\start-all-services.ps1
```

### **Check service health:**
```powershell
.\check-services-health.ps1
```

### **Stop all services:**
```powershell
.\stop-all-services.ps1
```

### **Run tests from command line:**
```powershell
cd test-automation
mvn test
```

### **Run specific test suite:**
```powershell
cd test-automation
mvn test -DsuiteXmlFile=testng-smoke.xml
```

### **View test reports:**
```powershell
start test-automation\target\extent-reports\ExtentReport.html
```

### **View Surefire reports:**
```powershell
start test-automation\target\surefire-reports\index.html
```

---

## ✅ Pre-Demo Checklist

- [ ] Jackson version fixed (mvn clean install completed)
- [ ] All automation scripts tested (start, stop, health check)
- [ ] All 6 services started successfully
- [ ] Health check shows all services UP
- [ ] Tests run successfully (at least 50+ passing)
- [ ] Extent report generated and viewable
- [ ] Can explain the framework architecture
- [ ] Can explain what each test validates
- [ ] Can explain the CI/CD integration
- [ ] Practiced the demo flow (< 5 minutes)

---

## 🎬 Demo Flow (5 minutes)

1. **Introduction** (30 seconds)
   - Explain the PayPal clone microservices architecture
   - Mention 6 services, Spring Boot, API Gateway

2. **Show Test Structure** (1 minute)
   - Open test-automation module in IntelliJ
   - Show package organization
   - Highlight test data builders and base classes

3. **Start Services** (30 seconds)
   - Run: `.\start-all-services.ps1`
   - Run: `.\check-services-health.ps1`
   - Show all services UP

4. **Run Tests** (2 minutes)
   - Run AuthenticationTests
   - Show real-time execution
   - Explain assertions and validations
   - Show passing tests

5. **Show Reports** (1 minute)
   - Open Extent Report
   - Explain dashboard and metrics
   - Show test details and logs

6. **Q&A** (30 seconds - 1 minute)
   - Be ready to explain any test
   - Discuss framework design decisions
   - Mention CI/CD integration

---

## 💡 Pro Tips for Interview

✅ **DO:**
- Explain WHY you chose REST Assured and TestNG
- Mention best practices (DRY, Page Object Model adapted for APIs)
- Talk about maintainability and scalability
- Highlight the automation scripts you created
- Mention observability (Prometheus/Grafana)
- Show enthusiasm about test automation

❌ **DON'T:**
- Apologize for failing tests (explain they need Kafka)
- Get bogged down in troubleshooting during demo
- Run tests without services started
- Forget to mention the CI/CD pipeline

---

## 🌟 Key Talking Points

1. **Framework Design:**
   - "I designed this for maintainability and scalability"
   - "Used builder pattern for test data to keep tests clean"
   - "Separated concerns with base classes and utilities"

2. **Technology Choices:**
   - "REST Assured for its fluent API and powerful assertions"
   - "TestNG for better test organization and parallel execution"
   - "Extent Reports for stakeholder-friendly documentation"

3. **Real-World Considerations:**
   - "Tests are environment-independent with configurable base URLs"
   - "Included health checks before test execution"
   - "Created automation scripts for quick demo setup"

4. **CI/CD Integration:**
   - "Integrated with Jenkins for automated test execution"
   - "Added Prometheus metrics for test monitoring"
   - "Created different test suites (smoke, regression, full)"

---

**You're ready to demonstrate professional test automation skills!** 🎯

Good luck with your Akamai interview! 🚀
