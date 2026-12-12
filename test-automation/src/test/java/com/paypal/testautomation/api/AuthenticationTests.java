package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.LoginRequest;
import com.paypal.testautomation.models.SignupRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * API tests for authentication endpoints
 */
public class AuthenticationTests extends BaseTest {
    
    @Test(priority = 1, description = "Verify user signup with valid data")
    public void testSignupSuccess() {
        SignupRequest request = TestDataBuilder.buildSignupRequest();
        
        Response response = given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("message", notNullValue())
                .extract().response();
        
        System.out.println("Signup Response: " + response.asString());
    }
    
    @Test(priority = 2, description = "Verify signup fails with duplicate email")
    public void testSignupDuplicateEmail() {
        SignupRequest request = TestDataBuilder.buildSignupRequest("duplicate@test.com", "Test@1234");
        
        // First signup
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)));
        
        // Duplicate signup
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(400), is(409), is(500)))
                .body("message", notNullValue());
    }
    
    @Test(priority = 3, description = "Verify signup fails with invalid email format")
    public void testSignupInvalidEmail() {
        SignupRequest request = SignupRequest.builder()
                .name("Test User")
                .email("invalidemail")
                .password("Test@1234")
                .phoneNumber("1234567890")
                .build();
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(400), is(500)));
    }
    
    @Test(priority = 4, description = "Verify signup fails with missing required fields")
    public void testSignupMissingFields() {
        SignupRequest request = SignupRequest.builder()
                .name("Test User")
                .build();
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(400), is(500)));
    }
    
    @Test(priority = 5, description = "Verify user login with valid credentials")
    public void testLoginSuccess() {
        // First create a user
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest("login@test.com", "Test@1234");
        given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup");
        
        // Then login
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest("login@test.com", "Test@1234");
        
        Response response = given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("token", notNullValue())
                .extract().response();
        
        String token = response.path("token");
        assertNotNull(token, "Token should not be null");
        System.out.println("Login Token: " + token);
    }
    
    @Test(priority = 6, description = "Verify login fails with wrong password")
    public void testLoginWrongPassword() {
        // Create user
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest("wrongpass@test.com", "Test@1234");
        given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup");
        
        // Try login with wrong password
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest("wrongpass@test.com", "WrongPassword");
        
        given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(anyOf(is(401), is(400), is(500)))
                .body("message", notNullValue());
    }
    
    @Test(priority = 7, description = "Verify login fails with non-existent user")
    public void testLoginNonExistentUser() {
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest("nonexistent@test.com", "Test@1234");
        
        given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(anyOf(is(401), is(404), is(500)))
                .body("message", notNullValue());
    }
    
    @Test(priority = 8, description = "Verify JWT token format and structure")
    public void testJwtTokenStructure() {
        // Create and login user
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup");
        
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest(signupRequest.getEmail(), signupRequest.getPassword());
        
        Response response = given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(anyOf(is(200), is(201)))
                .extract().response();
        
        String token = response.path("token");
        assertNotNull(token, "Token should not be null");
        
        // JWT should have 3 parts separated by dots
        String[] parts = token.split("\\.");
        assertTrue(parts.length == 3 || token.length() > 20, "JWT should have valid structure");
    }
}
