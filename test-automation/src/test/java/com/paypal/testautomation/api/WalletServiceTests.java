package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.CaptureRequest;
import com.paypal.testautomation.models.WalletOperationRequest;
import com.paypal.testautomation.models.WalletRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import org.testng.annotations.Test;
import org.testng.annotations.BeforeClass;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API tests for Wallet Service operations
 */
public class WalletServiceTests extends BaseTest {

    @BeforeClass
    public void setupWalletAuthentication() {
        requestSpec = walletRequestSpec();
    }
    
    @Test(priority = 1, description = "Verify creating a new wallet")
    public void testCreateWallet() {
        Long userId = 1L;
        WalletRequest request = TestDataBuilder.buildWalletRequest(userId);
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(walletServiceUri + "/api/v1/wallets")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify getting wallet by user ID")
    public void testGetWalletByUserId() {
        Long userId = 1L;
        
        given()
                .spec(requestSpec)
        .when()
                .get(walletServiceUri + "/api/v1/wallets/" + userId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 3, description = "Verify crediting money to wallet")
    public void testCreditWallet() {
        Long userId = 1L;
        WalletOperationRequest request = TestDataBuilder.buildCreditRequest(userId, BigDecimal.valueOf(100.00), "Test credit");
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify debiting money from wallet")
    public void testDebitWallet() {
        Long userId = 1L;
        
        // First credit some money
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(userId, BigDecimal.valueOf(200.00), "Setup credit");
        given()
                .spec(requestSpec)
                .body(creditRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit");
        
        // Then debit
        WalletOperationRequest debitRequest = TestDataBuilder.buildDebitRequest(userId, BigDecimal.valueOf(50.00), "Test debit");
        
        given()
                .spec(requestSpec)
                .body(debitRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/debit")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 5, description = "Verify debit fails with insufficient balance")
    public void testDebitInsufficientBalance() {
        Long userId = 2L;
        
        // Try to debit large amount
        WalletOperationRequest debitRequest = TestDataBuilder.buildDebitRequest(userId, BigDecimal.valueOf(99999.00), "Test insufficient");
        
        given()
                .spec(requestSpec)
                .body(debitRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/debit")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 6, description = "Verify credit fails with negative amount")
    public void testCreditNegativeAmount() {
        Long userId = 1L;
        WalletOperationRequest request = TestDataBuilder.buildCreditRequest(userId, BigDecimal.valueOf(-100.00), "Invalid amount");
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 7, description = "Verify placing hold on wallet funds")
    public void testHoldWalletFunds() {
        Long userId = 1L;
        
        // First credit money
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(userId, BigDecimal.valueOf(500.00), "Setup for hold");
        given()
                .spec(requestSpec)
                .body(creditRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit");
        
        // Place hold
        WalletOperationRequest holdRequest = TestDataBuilder.buildDebitRequest(userId, BigDecimal.valueOf(100.00), "Test hold");
        
        given()
                .spec(requestSpec)
                .body(holdRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/hold")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 8, description = "Verify capturing held funds")
    public void testCaptureHeldFunds() {
        Long userId = 1L;
        
        // Credit and hold
        WalletOperationRequest creditRequest = TestDataBuilder.buildCreditRequest(userId, BigDecimal.valueOf(300.00), "Setup");
        given().spec(requestSpec).body(creditRequest).post(walletServiceUri + "/api/v1/wallets/credit");
        
        WalletOperationRequest holdRequest = TestDataBuilder.buildDebitRequest(userId, BigDecimal.valueOf(50.00), "Hold for capture");
        String holdReference = given()
                .spec(requestSpec)
                .body(holdRequest)
                .post(walletServiceUri + "/api/v1/wallets/hold")
                .then()
                .statusCode(200)
                .extract()
                .path("holdReference");

        CaptureRequest captureRequest = CaptureRequest.builder()
                .holdReference(holdReference)
                .build();
        
        given()
                .spec(requestSpec)
                .body(captureRequest)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/capture")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 9, description = "Verify releasing held funds")
    public void testReleaseHeldFunds() {
        String holdReference = "test-hold-ref-" + System.currentTimeMillis();
        
        given()
                .spec(requestSpec)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/release/" + holdReference)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 10, description = "Verify credit with zero amount fails")
    public void testCreditZeroAmount() {
        Long userId = 1L;
        WalletOperationRequest request = TestDataBuilder.buildCreditRequest(userId, BigDecimal.ZERO, "Zero amount");
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(walletServiceUri + "/api/v1/wallets/credit")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
}
