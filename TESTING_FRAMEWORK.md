# Test Automation Framework - PayPal Clone

## Overview

Comprehensive test automation framework for PayPal Clone microservices using REST Assured, TestNG, and Extent Reports.

## Architecture

```
test-automation/
├── src/test/java/com/paypal/testautomation/
│   ├── api/              # API endpoint tests
│   │   ├── AuthenticationTests.java
│   │   ├── UserServiceTests.java
│   │   ├── WalletServiceTests.java
│   │   ├── TransactionServiceTests.java
│   │   ├── NotificationServiceTests.java
│   │   ├── RewardServiceTests.java
│   │   └── GatewayTests.java
│   ├── integration/      # Integration tests
│   │   └── IntegrationTests.java
│   ├── e2e/             # End-to-end tests
│   │   └── E2ETests.java
│   ├── base/            # Base test classes
│   │   └── BaseTest.java
│   ├── config/          # Configuration
│   │   └── TestConfig.java
│   ├── models/          # Test data models
│   ├── utils/           # Utilities
│   │   └── TestDataBuilder.java
│   └── listeners/       # Test listeners
│       └── ExtentReportListener.java
├── src/test/resources/
│   └── test.properties
├── testng.xml          # Main test suite
├── testng-smoke.xml    # Smoke tests
├── testng-integration.xml  # Integration tests
└── testng-e2e.xml      # E2E tests
```

## Technology Stack

- **REST Assured 5.3.2**: API testing framework
- **TestNG 7.8.0**: Testing framework
- **Extent Reports 5.1.1**: HTML test reports
- **Jackson**: JSON processing
- **Lombok**: Reduce boilerplate code
- **Spring Kafka Test**: Kafka testing utilities

## Test Coverage

### API Tests (60+ test cases)

1. **AuthenticationTests (8 tests)**
   - Signup success/failure scenarios
   - Login success/failure scenarios
   - JWT token validation
   - Duplicate email handling
   - Invalid input validation

2. **UserServiceTests (5 tests)**
   - Get user by ID
   - Get all users
   - Protected endpoint authentication
   - Invalid token handling

3. **WalletServiceTests (10 tests)**
   - Create wallet
   - Get wallet by user ID
   - Credit operations
   - Debit operations
   - Hold/Capture/Release funds
   - Insufficient balance scenarios
   - Invalid amount validation

4. **TransactionServiceTests (8 tests)**
   - Create transaction
   - Invalid sender/receiver
   - Negative/zero amount validation
   - Get all transactions
   - Same sender-receiver validation

5. **NotificationServiceTests (5 tests)**
   - Send notification
   - Get notifications by user
   - Empty message validation
   - Invalid user handling

6. **RewardServiceTests (4 tests)**
   - Get all rewards
   - Get rewards by user
   - Non-existent user handling
   - Invalid format validation

7. **GatewayTests (8 tests)**
   - Routing to all services
   - JWT validation at gateway
   - CORS headers
   - Rate limiting
   - Invalid route handling

### Integration Tests (5 tests)

- User signup triggers wallet creation
- Transaction updates wallets
- Kafka event propagation
- Gateway service routing
- Complete service integration flow

### End-to-End Tests (3 tests)

- Complete user journey (signup → login → wallet → transaction)
- Money transfer flow between users
- Failed transaction scenarios

## Running Tests

### Prerequisites

1. Start all 6 microservices:
   - user-service (8081)
   - wallet-service (8083)
   - transaction-service (8082)
   - notification-service (8084)
   - reward-service (8085)
   - api-gateway (8080)

2. Start Kafka and Zookeeper
3. Start Redis

### Run All Tests

```bash
cd test-automation
mvn clean test
```

### Run Specific Test Suites

```bash
# Smoke tests only
mvn test -DsuiteXmlFile=testng-smoke.xml

# Integration tests only
mvn test -DsuiteXmlFile=testng-integration.xml

# E2E tests only
mvn test -DsuiteXmlFile=testng-e2e.xml

# Run specific test class
mvn test -Dtest=AuthenticationTests

# Run specific test method
mvn test -Dtest=AuthenticationTests#testSignupSuccess
```

### Configuration

Edit `src/test/resources/test.properties`:

```properties
base.uri=http://localhost
user.service.port=8081
wallet.service.port=8083
transaction.service.port=8082
notification.service.port=8084
reward.service.port=8085
gateway.port=8080
```

## Test Reports

### Extent Reports

After test execution, HTML report is generated at:
```
test-automation/target/extent-reports/ExtentReport.html
```

Open in browser to view:
- Test execution summary
- Pass/Fail statistics
- Detailed logs for each test
- System information
- Execution timeline

### TestNG Reports

Standard TestNG reports at:
```
test-automation/target/surefire-reports/index.html
```

## Adding New Tests

### 1. Create Test Class

```java
package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class NewServiceTests extends BaseTest {
    
    @Test(priority = 1, description = "Test description")
    public void testNewFeature() {
        given()
                .spec(requestSpec)
        .when()
                .get(serviceUri + "/endpoint")
        .then()
                .statusCode(200)
                .body("field", equalTo("value"));
    }
}
```

### 2. Add to TestNG Suite

Edit `testng.xml` and add:

```xml
<class name="com.paypal.testautomation.api.NewServiceTests"/>
```

### 3. Create Test Data Models

```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewModel {
    private String field1;
    private Integer field2;
}
```

### 4. Use TestDataBuilder

```java
public static NewModel buildNewModel() {
    return NewModel.builder()
            .field1("value")
            .field2(123)
            .build();
}
```

## Best Practices

1. **Test Independence**: Each test should be independent and not rely on other tests
2. **Test Data**: Use TestDataBuilder to create unique test data
3. **Assertions**: Use meaningful assertions with clear messages
4. **Logging**: Add descriptive logs for debugging
5. **Priority**: Set test priority for execution order
6. **Description**: Add description annotation for clarity
7. **Clean Up**: Clean up test data if necessary (not required for H2 in-memory DB)

## Naming Conventions

- **Test Classes**: `<Feature>Tests.java` (e.g., `AuthenticationTests.java`)
- **Test Methods**: `test<Action><Scenario>` (e.g., `testLoginSuccess`)
- **Test Data**: Use meaningful variable names
- **Assertions**: Use descriptive failure messages

## CI/CD Integration

Tests are integrated with Jenkins pipeline:

```groovy
stage('API Tests') {
    steps {
        dir('test-automation') {
            bat 'mvn test'
        }
    }
}
```

## Troubleshooting

### Common Issues

1. **Connection Refused**
   - Ensure all services are running
   - Check ports are not blocked
   - Verify service URLs in test.properties

2. **Test Failures**
   - Check service logs
   - Review Extent Report for detailed error
   - Verify test data is valid

3. **Timeout Errors**
   - Increase timeout in test.properties
   - Check service performance
   - Review service resource usage

## Contact

For questions or issues with the test framework, contact the SDET team.
