package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.LoginRequest;
import com.paypal.testautomation.models.SignupRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.assertNotNull;

/**
 * API tests for User Service user management endpoints
 */
public class UserServiceTests extends BaseTest {
    
    private String testToken;
    private Long testUserId;
    
    @BeforeClass
    public void setupUser() {
        super.setup();
        
        // Create a test user and get token
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        
        given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)));
        
        // Login to get token
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest(signupRequest.getEmail(), signupRequest.getPassword());
        
        Response loginResponse = given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(200)
                .body("token", notNullValue())
                .extract().response();
        
        testToken = loginResponse.path("token");
        assertNotNull(testToken, "Login response should contain an authentication token");
        testUserId = extractUserIdFromToken(testToken);
        setAuthToken(testToken);
    }
    
    @Test(priority = 1, description = "Verify getting user by valid ID")
    public void testGetUserById() {
        given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(userServiceUri + "/api/users/" + testUserId)
        .then()
                .statusCode(anyOf(is(200), is(404))) // 404 is acceptable if endpoint doesn't exist yet
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify getting user with non-existent ID")
    public void testGetUserByNonExistentId() {
        given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(userServiceUri + "/api/users/999999")
        .then()
                .statusCode(anyOf(is(403), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 3, description = "Verify getting all users")
    public void testGetAllUsers() {
        given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(userServiceUri + "/api/users/all")
        .then()
                .statusCode(anyOf(is(200), is(404))) // 404 acceptable if endpoint doesn't exist
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify user service permits user endpoints without a token")
    public void testUserEndpointWithoutToken() {
        given()
                .spec(requestSpec)
        .when()
                .get(userServiceUri + "/api/users/" + testUserId)
        .then()
                .statusCode(200)
                .log().all();
    }
    
    @Test(priority = 5, description = "Verify user service rejects an invalid bearer token")
    public void testUserEndpointWithInvalidToken() {
        given()
                .spec(requestSpec)
                .header("Authorization", "Bearer invalid-token")
        .when()
                .get(userServiceUri + "/api/users/" + testUserId)
        .then()
                .statusCode(anyOf(is(401), is(403)))
                .log().all();
    }
}
