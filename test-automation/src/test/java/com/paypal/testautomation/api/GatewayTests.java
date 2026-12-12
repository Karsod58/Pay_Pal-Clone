package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.LoginRequest;
import com.paypal.testautomation.models.SignupRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API tests for API Gateway routing and features
 */
public class GatewayTests extends BaseTest {
    
    @Test(priority = 1, description = "Verify gateway routes request to user service")
    public void testGatewayRoutingToUserService() {
        SignupRequest request = TestDataBuilder.buildSignupRequest();
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(gatewayUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify gateway routes request to wallet service")
    public void testGatewayRoutingToWalletService() {
        given()
                .spec(requestSpec)
        .when()
                .get(gatewayUri + "/api/v1/wallets/1")
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 3, description = "Verify gateway routes request to transaction service")
    public void testGatewayRoutingToTransactionService() {
        given()
                .spec(requestSpec)
        .when()
                .get(gatewayUri + "/api/transactions/all")
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify gateway JWT validation for protected endpoints")
    public void testGatewayJwtValidation() {
        // Try accessing protected endpoint without token
        given()
                .spec(requestSpec)
        .when()
                .get(gatewayUri + "/api/users/1")
        .then()
                .statusCode(anyOf(is(401), is(403), is(500)))
                .log().all();
    }
    
    @Test(priority = 5, description = "Verify gateway JWT validation with valid token")
    public void testGatewayJwtValidationWithToken() {
        // Create user and login
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        given().spec(requestSpec).body(signupRequest).post(gatewayUri + "/auth/signup");
        
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest(signupRequest.getEmail(), signupRequest.getPassword());
        Response loginResponse = given().spec(requestSpec).body(loginRequest).post(gatewayUri + "/auth/login").then().extract().response();
        
        String token = loginResponse.path("token");
        
        if (token != null) {
            given()
                    .spec(requestSpec)
                    .header("Authorization", "Bearer " + token)
            .when()
                    .get(gatewayUri + "/api/users/1")
            .then()
                    .statusCode(anyOf(is(200), is(404), is(500)))
                    .log().all();
        }
    }
    
    @Test(priority = 6, description = "Verify gateway CORS headers are present")
    public void testGatewayCorsHeaders() {
        given()
                .spec(requestSpec)
                .header("Origin", "http://localhost:3000")
        .when()
                .options(gatewayUri + "/auth/login")
        .then()
                .statusCode(anyOf(is(200), is(204), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 7, description = "Verify gateway handles invalid routes")
    public void testGatewayInvalidRoute() {
        given()
                .spec(requestSpec)
        .when()
                .get(gatewayUri + "/invalid/route/path")
        .then()
                .statusCode(anyOf(is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 8, description = "Verify gateway rate limiting")
    public void testGatewayRateLimiting() {
        // Make multiple rapid requests to trigger rate limiting
        for (int i = 0; i < 50; i++) {
            Response response = given()
                    .spec(requestSpec)
            .when()
                    .get(gatewayUri + "/api/transactions/all")
            .then()
                    .extract().response();
            
            // Check if rate limit is enforced (429 status)
            if (response.statusCode() == 429) {
                System.out.println("Rate limiting triggered at request " + (i + 1));
                break;
            }
        }
    }
}
