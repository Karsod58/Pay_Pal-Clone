package com.paypal.testautomation.base;

import com.paypal.testautomation.config.TestConfig;
import com.paypal.testautomation.models.LoginRequest;
import com.paypal.testautomation.models.SignupRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.SkipException;

import java.io.IOException;
import java.util.Base64;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;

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
        
        // Build request specification
        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new RequestLoggingFilter(LogDetail.METHOD))
                .addFilter(new ResponseLoggingFilter(LogDetail.STATUS))
                .build();
    }
    
    /**
     * Set authentication token for protected endpoints
     */
    protected void setAuthToken(String token) {
        this.authToken = token;
    }

    protected RequestSpecification authenticatedRequestSpec() {
        if (authToken == null || authToken.isBlank()) {
            throw new IllegalStateException("No authentication token has been set");
        }
        return withBearerToken(authToken);
    }

    protected RequestSpecification withBearerToken(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Authentication token must not be blank");
        }
        return new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)
                .addHeader("Authorization", "Bearer " + token)
                .build();
    }

    protected String createAuthToken() {
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)));

        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest(
                signupRequest.getEmail(), signupRequest.getPassword());
        Response loginResponse = given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(200)
                .body("token", not(emptyOrNullString()))
                .extract().response();

        String token = loginResponse.path("token");
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Login succeeded without returning an authentication token");
        }
        return token;
    }

    protected Long extractUserIdFromToken(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalStateException("Login response did not contain a valid JWT");
        }
        try {
            JsonNode claims = new ObjectMapper().readTree(Base64.getUrlDecoder().decode(parts[1]));
            JsonNode userId = claims.get("userId");
            if (userId == null || userId.isNull()) {
                throw new IllegalStateException("JWT did not contain a userId claim");
            }
            return userId.asLong();
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Could not read the userId claim from the JWT", e);
        }
    }

    protected RequestSpecification walletRequestSpec() {
        String username = TestConfig.getProperty("wallet.service.username");
        String password = TestConfig.getProperty("wallet.service.password");
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new SkipException(
                    "Wallet Service uses HTTP Basic authentication; configure wallet.service.username "
                            + "and wallet.service.password in test.properties or as system properties");
        }

        RequestSpecification walletSpec = new RequestSpecBuilder()
                .addRequestSpecification(requestSpec)
                .build();
        walletSpec.auth().preemptive().basic(username, password);
        return walletSpec;
    }

    /**
     * Clear authentication token
     */
    protected void clearAuthToken() {
        this.authToken = null;
    }
}
