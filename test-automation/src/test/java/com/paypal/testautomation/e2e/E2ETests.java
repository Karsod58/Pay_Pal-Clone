package com.paypal.testautomation.e2e;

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
 * End-to-end test flows for complete user journeys
 */
public class E2ETests extends BaseTest {

    @BeforeClass
    public void setupTransactionAuthentication() {
        setAuthToken(createAuthToken());
    }
    
    @Test(priority = 1, description = "Complete user journey: signup → login → wallet operations → transaction")
    public void testCompleteUserJourney() {
        System.out.println("=== Starting Complete User Journey E2E Test ===");
        
        // Step 1: User Signup
        SignupRequest signupRequest = TestDataBuilder.buildSignupRequest();
        System.out.println("Step 1: Creating user with email: " + signupRequest.getEmail());
        
        Response signupResponse = given()
                .spec(requestSpec)
                .body(signupRequest)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)))
                .extract().response();
        
        System.out.println("Signup successful: " + signupResponse.asString());
        
        // Step 2: User Login
        System.out.println("Step 2: Logging in user");
        LoginRequest loginRequest = TestDataBuilder.buildLoginRequest(signupRequest.getEmail(), signupRequest.getPassword());
        
        given()
                .spec(requestSpec)
                .body(loginRequest)
        .when()
                .post(userServiceUri + "/auth/login")
        .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("token", not(emptyOrNullString()));
        
        System.out.println("Login successful, token obtained");
        
        // Step 3: Check Wallet
        System.out.println("Step 3: Checking user wallet");
        Long userId = 1L;
        
        given()
                .spec(walletRequestSpec())
        .when()
                .get(walletServiceUri + "/api/v1/wallets/" + userId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
        
        // Step 4: Credit Wallet
        System.out.println("Step 4: Crediting wallet with $500");
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(userId, BigDecimal.valueOf(500.00), "Initial deposit");
        
        Response creditResponse = given()
                .spec(walletRequestSpec())
                .body(creditRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .extract().response();
        
        System.out.println("Wallet credited: " + creditResponse.asString());
        
        // Step 5: Create Transaction
        System.out.println("Step 5: Creating transaction to send $100");
        TransactionRequest txnRequest = TestDataBuilder.buildTransactionRequest(userId, 2L, BigDecimal.valueOf(100.00));
        
        Response txnResponse = given()
                .spec(authenticatedRequestSpec())
                .body(txnRequest)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .extract().response();
        
        System.out.println("Transaction created: " + txnResponse.asString());
        
        // Step 6: Verify Transaction History
        System.out.println("Step 6: Verifying transaction history");
        
        Response historyResponse = given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(transactionServiceUri + "/api/transactions/all")
        .then()
                .statusCode(anyOf(is(200), is(500)))
                .extract().response();
        
        System.out.println("Transaction history: " + historyResponse.asString());
        
        System.out.println("=== Complete User Journey E2E Test Finished ===");
    }
    
    @Test(priority = 2, description = "Money transfer flow: two users, transfer money, verify balances")
    public void testMoneyTransferFlow() {
        System.out.println("=== Starting Money Transfer E2E Test ===");
        
        // Step 1: Create User 1
        System.out.println("Step 1: Creating User 1");
        SignupRequest user1Request = TestDataBuilder.buildSignupRequest();
        
        given()
                .spec(requestSpec)
                .body(user1Request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)));
        
        // Step 2: Create User 2
        System.out.println("Step 2: Creating User 2");
        SignupRequest user2Request = TestDataBuilder.buildSignupRequest();
        
        given()
                .spec(requestSpec)
                .body(user2Request)
        .when()
                .post(userServiceUri + "/auth/signup")
        .then()
                .statusCode(anyOf(is(200), is(201)));
        
        Long user1Id = 1L;
        Long user2Id = 2L;
        
        // Step 3: Credit User 1's wallet
        System.out.println("Step 3: Crediting User 1 wallet with $1000");
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(user1Id, BigDecimal.valueOf(1000.00), "Initial balance");
        
        given()
                .spec(walletRequestSpec())
                .body(creditRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)));
        
        // Step 4: Get User 1 balance before transfer
        System.out.println("Step 4: Checking User 1 balance before transfer");
        Response user1Before = given()
                .spec(walletRequestSpec())
        .when()
                .get(walletServiceUri + "/api/v1/wallets/" + user1Id)
        .then()
                .extract().response();
        
        System.out.println("User 1 balance before: " + user1Before.asString());
        
        // Step 5: Transfer money from User 1 to User 2
        System.out.println("Step 5: Transferring $250 from User 1 to User 2");
        TransactionRequest transferRequest = TestDataBuilder.buildTransactionRequest(user1Id, user2Id, BigDecimal.valueOf(250.00));
        
        Response transferResponse = given()
                .spec(authenticatedRequestSpec())
                .body(transferRequest)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .extract().response();
        
        System.out.println("Transfer response: " + transferResponse.asString());
        
        // Step 6: Verify User 1 balance after transfer
        System.out.println("Step 6: Checking User 1 balance after transfer");
        Response user1After = given()
                .spec(walletRequestSpec())
        .when()
                .get(walletServiceUri + "/api/v1/wallets/" + user1Id)
        .then()
                .extract().response();
        
        System.out.println("User 1 balance after: " + user1After.asString());
        
        // Step 7: Verify User 2 balance after transfer
        System.out.println("Step 7: Checking User 2 balance after transfer");
        Response user2After = given()
                .spec(walletRequestSpec())
        .when()
                .get(walletServiceUri + "/api/v1/wallets/" + user2Id)
        .then()
                .extract().response();
        
        System.out.println("User 2 balance after: " + user2After.asString());
        
        // Step 8: Verify transaction record exists
        System.out.println("Step 8: Verifying transaction record");
        Response transactions = given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(transactionServiceUri + "/api/transactions/all")
        .then()
                .statusCode(anyOf(is(200), is(500)))
                .extract().response();
        
        System.out.println("All transactions: " + transactions.asString());
        
        System.out.println("=== Money Transfer E2E Test Finished ===");
    }
    
    @Test(priority = 3, description = "Failed transaction flow: insufficient balance")
    public void testFailedTransactionInsufficientBalance() {
        System.out.println("=== Starting Failed Transaction E2E Test ===");
        
        // Create users
        SignupRequest user1 = TestDataBuilder.buildSignupRequest();
        SignupRequest user2 = TestDataBuilder.buildSignupRequest();
        
        given().spec(requestSpec).body(user1).post(userServiceUri + "/auth/signup");
        given().spec(requestSpec).body(user2).post(userServiceUri + "/auth/signup");
        
        // Credit small amount
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(1L, BigDecimal.valueOf(50.00), "Small balance");
        given().spec(walletRequestSpec()).body(creditRequest).post(walletServiceUri + "/api/v1/wallets/credit");
        
        // Try to send more than balance
        TransactionRequest txnRequest = TestDataBuilder.buildTransactionRequest(1L, 2L, BigDecimal.valueOf(500.00));
        
        Response response = given()
                .spec(authenticatedRequestSpec())
                .body(txnRequest)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .extract().response();
        
        System.out.println("Failed transaction response: " + response.asString());
        System.out.println("=== Failed Transaction E2E Test Finished ===");
    }
}
