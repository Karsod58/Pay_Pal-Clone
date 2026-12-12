package com.paypal.testautomation.base;

import com.paypal.testautomation.config.TestConfig;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;

/**
 * Base test class for all API tests
 * Configures REST Assured with common settings
 */
public class BaseTest {
    
    protected static String baseUri;
    protected static String userServiceUri;
    protected static String walletServiceUri;
    protected static String transactionServiceUri;
    protected static String notificationServiceUri;
    protected static String rewardServiceUri;
    protected static String gatewayUri;
    
    protected RequestSpecification requestSpec;
    protected String authToken;
    
    @BeforeClass
    public void setup() {
        // Load configuration
        baseUri = TestConfig.getProperty("base.uri", "http://localhost");
        userServiceUri = baseUri + ":" + TestConfig.getProperty("user.service.port", "8081");
        walletServiceUri = baseUri + ":" + TestConfig.getProperty("wallet.service.port", "8083");
        transactionServiceUri = baseUri + ":" + TestConfig.getProperty("transaction.service.port", "8082");
        notificationServiceUri = baseUri + ":" + TestConfig.getProperty("notification.service.port", "8084");
        rewardServiceUri = baseUri + ":" + TestConfig.getProperty("reward.service.port", "8085");
        gatewayUri = baseUri + ":" + TestConfig.getProperty("gateway.port", "8080");
        
        // Configure REST Assured
        RestAssured.baseURI = baseUri;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        
        // Build request specification
        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new RequestLoggingFilter())
                .addFilter(new ResponseLoggingFilter())
                .build();
    }
    
    /**
     * Set authentication token for protected endpoints
     */
    protected void setAuthToken(String token) {
        this.authToken = token;
        requestSpec = new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }
    
    /**
     * Clear authentication token
     */
    protected void clearAuthToken() {
        this.authToken = null;
        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }
}
