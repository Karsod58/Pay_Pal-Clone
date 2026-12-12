# PayPal Clone - Testing Guide

This guide provides a comprehensive approach to testing the PayPal Clone application using Selenium for UI tests and REST Assured for API tests.

## 📋 Table of Contents

1. [Setup Test Environment](#setup-test-environment)
2. [API Testing with REST Assured](#api-testing-with-rest-assured)
3. [UI Testing with Selenium](#ui-testing-with-selenium)
4. [Test Scenarios](#test-scenarios)
5. [Best Practices](#best-practices)

## 🔧 Setup Test Environment

### 1. Create Test Module

Create a new Maven module for tests:

```bash
cd d:\Desktop\paypal_clone
mkdir test-automation
cd test-automation
```

### 2. Create pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.paypal</groupId>
    <artifactId>test-automation</artifactId>
    <version>1.0.0</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- REST Assured for API Testing -->
        <dependency>
            <groupId>io.rest-assured</groupId>
            <artifactId>rest-assured</artifactId>
            <version>5.3.2</version>
            <scope>test</scope>
        </dependency>

        <!-- Selenium for UI Testing -->
        <dependency>
            <groupId>org.seleniumhq.selenium</groupId>
            <artifactId>selenium-java</artifactId>
            <version>4.15.0</version>
        </dependency>

        <!-- WebDriver Manager -->
        <dependency>
            <groupId>io.github.bonigarcia</groupId>
            <artifactId>webdrivermanager</artifactId>
            <version>5.6.2</version>
        </dependency>

        <!-- TestNG -->
        <dependency>
            <groupId>org.testng</groupId>
            <artifactId>testng</artifactId>
            <version>7.8.0</version>
            <scope>test</scope>
        </dependency>

        <!-- JUnit 5 (alternative to TestNG) -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.1</version>
            <scope>test</scope>
        </dependency>

        <!-- Hamcrest for assertions -->
        <dependency>
            <groupId>org.hamcrest</groupId>
            <artifactId>hamcrest</artifactId>
            <version>2.2</version>
            <scope>test</scope>
        </dependency>

        <!-- JSON -->
        <dependency>
            <groupId>com.google.code.gson</groupId>
            <artifactId>gson</artifactId>
            <version>2.10.1</version>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <version>1.18.30</version>
            <scope>provided</scope>
        </dependency>

        <!-- ExtentReports for reporting -->
        <dependency>
            <groupId>com.aventstack</groupId>
            <artifactId>extentreports</artifactId>
            <version>5.1.1</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.2.2</version>
            </plugin>
        </plugins>
    </build>
</project>
```

## 🔌 API Testing with REST Assured

### Test Structure

```
test-automation/
├── src/
│   ├── test/
│   │   ├── java/
│   │   │   ├── api/
│   │   │   │   ├── base/
│   │   │   │   │   └── BaseTest.java
│   │   │   │   ├── tests/
│   │   │   │   │   ├── AuthTests.java
│   │   │   │   │   ├── WalletTests.java
│   │   │   │   │   ├── TransactionTests.java
│   │   │   │   │   └── UserTests.java
│   │   │   │   ├── models/
│   │   │   │   │   ├── SignupRequest.java
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   └── TransactionRequest.java
│   │   │   │   └── utils/
│   │   │   │       ├── TestDataGenerator.java
│   │   │   │       └── ApiHelper.java
```

### Example: BaseTest.java

```java
package api.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

public class BaseTest {
    protected static final String BASE_URL = "http://localhost:8080";
    protected RequestSpecification requestSpec;

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = BASE_URL;
        
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .setContentType("application/json")
                .build();
    }

    protected String getAuthToken(String email, String password) {
        return RestAssured.given()
                .spec(requestSpec)
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", 
                      email, password))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
```

### Example: AuthTests.java

```java
package api.tests;

import api.base.BaseTest;
import io.restassured.RestAssured;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;

public class AuthTests extends BaseTest {

    @Test(priority = 1)
    public void testUserSignup() {
        String requestBody = """
        {
            "name": "Test User",
            "email": "test@example.com",
            "password": "Password123!"
        }
        """;

        RestAssured.given()
                .spec(requestSpec)
                .body(requestBody)
        .when()
                .post("/auth/signup")
        .then()
                .statusCode(200)
                .body(containsString("registered successfully"));
    }

    @Test(priority = 2)
    public void testUserSignupDuplicateEmail() {
        String requestBody = """
        {
            "name": "Test User",
            "email": "test@example.com",
            "password": "Password123!"
        }
        """;

        RestAssured.given()
                .spec(requestSpec)
                .body(requestBody)
        .when()
                .post("/auth/signup")
        .then()
                .statusCode(400)
                .body(containsString("already exists"));
    }

    @Test(priority = 3)
    public void testUserLogin() {
        String requestBody = """
        {
            "email": "test@example.com",
            "password": "Password123!"
        }
        """;

        RestAssured.given()
                .spec(requestSpec)
                .body(requestBody)
        .when()
                .post("/auth/login")
        .then()
                .statusCode(200)
                .body("token", notNullValue());
    }

    @Test(priority = 4)
    public void testUserLoginInvalidCredentials() {
        String requestBody = """
        {
            "email": "test@example.com",
            "password": "WrongPassword"
        }
        """;

        RestAssured.given()
                .spec(requestSpec)
                .body(requestBody)
        .when()
                .post("/auth/login")
        .then()
                .statusCode(401)
                .body(containsString("Invalid credentials"));
    }
}
```

### Example: TransactionTests.java

```java
package api.tests;

import api.base.BaseTest;
import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;

public class TransactionTests extends BaseTest {
    private String authToken;
    private Long userId;

    @BeforeClass
    public void setupAuth() {
        // Create and login user
        authToken = getAuthToken("test@example.com", "Password123!");
    }

    @Test(priority = 1)
    public void testCreateTransaction() {
        String requestBody = """
        {
            "senderId": 1,
            "receiverId": 2,
            "amount": 50.00,
            "description": "Test payment",
            "type": "DEBIT"
        }
        """;

        RestAssured.given()
                .spec(requestSpec)
                .header("Authorization", "Bearer " + authToken)
                .body(requestBody)
        .when()
                .post("/api/transactions/create")
        .then()
                .statusCode(200)
                .body("amount", equalTo(50.00f))
                .body("type", equalTo("DEBIT"));
    }

    @Test(priority = 2)
    public void testGetAllTransactions() {
        RestAssured.given()
                .spec(requestSpec)
                .header("Authorization", "Bearer " + authToken)
        .when()
                .get("/api/transactions/all")
        .then()
                .statusCode(200)
                .body("$", not(empty()));
    }
}
```

## 🌐 UI Testing with Selenium

### Test Structure

```
test-automation/
├── src/
│   ├── test/
│   │   ├── java/
│   │   │   ├── ui/
│   │   │   │   ├── base/
│   │   │   │   │   └── BaseUITest.java
│   │   │   │   ├── pages/
│   │   │   │   │   ├── LandingPage.java
│   │   │   │   │   ├── LoginPage.java
│   │   │   │   │   ├── SignupPage.java
│   │   │   │   │   ├── DashboardPage.java
│   │   │   │   │   └── SendMoneyPage.java
│   │   │   │   ├── tests/
│   │   │   │   │   ├── AuthenticationTests.java
│   │   │   │   │   ├── DashboardTests.java
│   │   │   │   │   └── TransactionTests.java
│   │   │   │   └── utils/
│   │   │   │       ├── WaitHelper.java
│   │   │   │       └── ScreenshotHelper.java
```

### Example: BaseUITest.java

```java
package ui.base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import java.time.Duration;

public class BaseUITest {
    protected WebDriver driver;
    protected static final String BASE_URL = "http://localhost:3000";

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
    }

    @AfterClass
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
```

### Example: LoginPage.java (Page Object Model)

```java
package ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class LoginPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private By emailInput = By.name("email");
    private By passwordInput = By.name("password");
    private By loginButton = By.xpath("//button[contains(text(),'Sign In')]");
    private By signupLink = By.linkText("Sign up now");
    private By errorMessage = By.className("error-message");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void enterEmail(String email) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        driver.findElement(emailInput).sendKeys(email);
    }

    public void enterPassword(String password) {
        driver.findElement(passwordInput).sendKeys(password);
    }

    public void clickLogin() {
        driver.findElement(loginButton).click();
    }

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public boolean isErrorDisplayed() {
        try {
            return driver.findElement(errorMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickSignupLink() {
        driver.findElement(signupLink).click();
    }
}
```

### Example: DashboardPage.java

```java
package ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class DashboardPage {
    private WebDriver driver;
    private WebDriverWait wait;

    // Locators
    private By balanceAmount = By.xpath("//h2[contains(@class,'text-5xl')]");
    private By sendMoneyButton = By.xpath("//button[contains(text(),'Send Money')]");
    private By transactionsLink = By.xpath("//a[contains(text(),'Transactions')]");
    private By profileLink = By.xpath("//a[contains(text(),'Settings')]");
    private By logoutButton = By.xpath("//button[contains(text(),'Logout')]");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean isDashboardDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(balanceAmount));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getBalance() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(balanceAmount));
        return driver.findElement(balanceAmount).getText();
    }

    public void clickSendMoney() {
        wait.until(ExpectedConditions.elementToBeClickable(sendMoneyButton));
        driver.findElement(sendMoneyButton).click();
    }

    public void clickTransactions() {
        driver.findElement(transactionsLink).click();
    }

    public void logout() {
        driver.findElement(logoutButton).click();
    }
}
```

### Example: AuthenticationTests.java

```java
package ui.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import ui.base.BaseUITest;
import ui.pages.DashboardPage;
import ui.pages.LandingPage;
import ui.pages.LoginPage;
import ui.pages.SignupPage;

public class AuthenticationTests extends BaseUITest {

    @Test(priority = 1)
    public void testUserSignup() {
        driver.get(BASE_URL);
        
        LandingPage landingPage = new LandingPage(driver);
        landingPage.clickSignup();
        
        SignupPage signupPage = new SignupPage(driver);
        String email = "testuser" + System.currentTimeMillis() + "@example.com";
        signupPage.signup("Test User", email, "Password123!", "Password123!");
        
        // Wait for success message
        Assert.assertTrue(signupPage.isSuccessMessageDisplayed());
    }

    @Test(priority = 2)
    public void testUserLogin() {
        driver.get(BASE_URL + "/login");
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("test@example.com", "Password123!");
        
        DashboardPage dashboardPage = new DashboardPage(driver);
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(), 
                         "Dashboard should be displayed after login");
    }

    @Test(priority = 3)
    public void testLoginWithInvalidCredentials() {
        driver.get(BASE_URL + "/login");
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("invalid@example.com", "wrongpassword");
        
        Assert.assertTrue(loginPage.isErrorDisplayed(), 
                         "Error message should be displayed");
    }

    @Test(priority = 4)
    public void testLogout() {
        driver.get(BASE_URL + "/login");
        
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("test@example.com", "Password123!");
        
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.logout();
        
        // Should be redirected to login page
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
```

## 🎯 Test Scenarios

### Critical User Flows

#### 1. Complete User Journey
```
1. Visit landing page
2. Click Sign Up
3. Fill registration form
4. Verify wallet created
5. Login with new credentials
6. View dashboard
7. Send money to another user
8. View transaction history
9. Logout
```

#### 2. Transaction Flow
```
1. Login as User A
2. Check balance
3. Send $50 to User B
4. Verify balance deducted
5. Logout
6. Login as User B
7. Verify balance credited
8. Check notification received
```

#### 3. Error Handling
```
1. Try sending money with insufficient balance
2. Try login with invalid credentials
3. Try signup with existing email
4. Try transaction with invalid amount
```

## ✅ Best Practices

### API Testing

1. **Use Test Data Generators**
```java
public class TestDataGenerator {
    public static String generateEmail() {
        return "test" + System.currentTimeMillis() + "@example.com";
    }
    
    public static String generatePassword() {
        return "Test@" + UUID.randomUUID().toString().substring(0, 8);
    }
}
```

2. **Extract Reusable Methods**
3. **Use Data Providers for Multiple Test Cases**
4. **Implement Proper Cleanup (Delete test data)**
5. **Use Assertions Effectively**

### UI Testing

1. **Use Page Object Model (POM)**
2. **Implement Explicit Waits**
```java
WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
wait.until(ExpectedConditions.elementToBeClickable(element));
```

3. **Take Screenshots on Failure**
```java
@AfterMethod
public void takeScreenshotOnFailure(ITestResult result) {
    if (result.getStatus() == ITestResult.FAILURE) {
        File screenshot = ((TakesScreenshot) driver)
            .getScreenshotAs(OutputType.FILE);
        // Save screenshot
    }
}
```

4. **Use Descriptive Test Names**
5. **Keep Tests Independent**
6. **Handle Dynamic Elements**

## 🚀 Running Tests

### Run All Tests
```bash
mvn clean test
```

### Run Specific Test Class
```bash
mvn test -Dtest=AuthTests
```

### Run with TestNG XML
```bash
mvn test -DsuiteXmlFile=testng.xml
```

### Generate Reports
```bash
mvn surefire-report:report
```

## 📊 Test Reporting

Use ExtentReports for beautiful HTML reports:

```java
ExtentReports extent = new ExtentReports();
ExtentSparkReporter spark = new ExtentSparkReporter("target/reports/test-report.html");
extent.attachReporter(spark);

ExtentTest test = extent.createTest("Test Name");
test.pass("Test passed");
extent.flush();
```

---

Happy Testing! 🎉
