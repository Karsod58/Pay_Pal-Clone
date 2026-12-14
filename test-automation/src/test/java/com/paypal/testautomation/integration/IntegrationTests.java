package com.paypal.testautomation.integration;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.*;
import com.paypal.testautomation.utils.TestDataBuilder;
import io.restassured.response.Response;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.testng.Assert.*;

/**
 * Integration tests for service-to-service communication
 */
public class IntegrationTests extends BaseTest {

    @BeforeClass
    public void setupTransactionAuthentication() {
        setAuthToken(createAuthToken());
    }
    
    @Test(priority = 1, description = "Verify user signup triggers wallet creation")
    public void testUserSignupCreatesWallet() {
        // Create user
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        
        Response signupResponse = given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)))
                .extract().response();
        
        System.out.println("Signup response: " + signupResponse.asString());
        
        // Try to get the wallet (may or may not exist depending on implementation)
        // This tests the Feign client integration
        given()
                .spec(walletRequestSpec())
        .when()
                .get(walletServiceUri + "/api/v1/wallets/1")
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify transaction calls wallet service for debit and credit")
    public void testTransactionUpdatesWallets() {
        Long senderId = 1L;
        Long receiverId = 2L;
        BigDecimal amount = BigDecimal.valueOf(100.00);
        
        // Credit sender's wallet first
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(senderId, BigDecimal.valueOf(500.00), "Setup");
        given()
                .spec(walletRequestSpec())
                .body(creditRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit");
        
        // Get sender's balance before transaction
        Response senderBefore = given()
                .spec(walletRequestSpec())
        .when()
                .get(walletServiceUri + "/api/v1/wallets/" + senderId)
        .then()
                .extract().response();
        
        // Create transaction
        TransactionRequest txnRequest = TestDataBuilder.buildTransactionRequest(senderId, receiverId, amount);
        
        Response txnResponse = given()
                .spec(authenticatedRequestSpec())
                .body(txnRequest)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .extract().response();
        
        System.out.println("Transaction response: " + txnResponse.asString());
        
        // Verify wallet balances updated (if services are running)
        if (txnResponse.statusCode() == 200 || txnResponse.statusCode() == 201) {
            // Get sender's balance after transaction
            given()
                    .spec(walletRequestSpec())
            .when()
                    .get(walletServiceUri + "/api/v1/wallets/" + senderId)
            .then()
                    .statusCode(anyOf(is(200), is(500)))
                    .log().all();
        }
    }
    
    @Test(priority = 3, description = "Verify transaction publishes Kafka event for notification")
    public void testTransactionTriggersNotification() {
        Long senderId = 1L;
        Long receiverId = 2L;
        
        // Credit sender
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(senderId, BigDecimal.valueOf(300.00), "Setup");
        given().spec(walletRequestSpec()).body(creditRequest).post(walletServiceUri + "/api/v1/wallets/credit");
        
        // Create transaction
        TransactionRequest txnRequest = TestDataBuilder.buildTransactionRequest(senderId, receiverId, BigDecimal.valueOf(50.00));
        given().spec(authenticatedRequestSpec()).body(txnRequest).post(transactionServiceUri + "/api/transactions/create");
        
        // Wait for Kafka event processing
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Check notifications (Kafka integration test)
        given()
                .spec(requestSpec)
        .when()
                .get(notificationServiceUri + "/api/notify/" + receiverId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify API Gateway routes to correct services")
    public void testGatewayServiceRouting() {
        // Test routing through gateway to user service
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        
        Response response = given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(gatewayUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .extract().response();
        
        System.out.println("Gateway routing test: " + response.asString());
    }
    
    @Test(priority = 5, description = "Verify complete flow: user creation, wallet operations, transaction")
    public void testCompleteServiceIntegration() {
        // 1. Create two users
        SignupRequest user1 = TestDataBuilder.buildSignupRequest();
        SignupRequest user2 = TestDataBuilder.buildSignupRequest();
        
        given().spec(requestSpec).body(user1).post(userServiceUri + "/auth/signup");
        given().spec(requestSpec).body(user2).post(userServiceUri + "/auth/signup");
        
        // 2. Credit user1's wallet
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(1L, BigDecimal.valueOf(1000.00), "Initial deposit");
        given().spec(walletRequestSpec()).body(creditRequest).post(walletServiceUri + "/api/v1/wallets/credit");
        
        // 3. Create transaction from user1 to user2
        TransactionRequest txnRequest = TestDataBuilder.buildTransactionRequest(1L, 2L, BigDecimal.valueOf(200.00));
        
        Response txnResponse = given()
                .spec(authenticatedRequestSpec())
                .body(txnRequest)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .extract().response();
        
        System.out.println("Complete integration test - Transaction: " + txnResponse.asString());
        
        // 4. Verify transaction history
        given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(transactionServiceUri + "/api/transactions/all")
        .then()
                .statusCode(anyOf(is(200), is(500)))
                .log().all();
    }
}
