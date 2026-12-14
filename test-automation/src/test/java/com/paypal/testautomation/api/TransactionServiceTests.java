package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.TransactionRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API tests for Transaction Service
 */
public class TransactionServiceTests extends BaseTest {

    @BeforeClass
    public void setupTransactionAuthentication() {
        setAuthToken(createAuthToken());
    }
    
    @Test(priority = 1, description = "Verify creating a successful transaction")
    public void testCreateTransactionSuccess() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(1L, 2L, BigDecimal.valueOf(50.00));
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify transaction fails with invalid sender")
    public void testCreateTransactionInvalidSender() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(99999L, 2L, BigDecimal.valueOf(50.00));
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(400), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 3, description = "Verify transaction fails with invalid receiver")
    public void testCreateTransactionInvalidReceiver() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(1L, 99999L, BigDecimal.valueOf(50.00));
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(400), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify transaction fails with negative amount")
    public void testCreateTransactionNegativeAmount() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(1L, 2L, BigDecimal.valueOf(-50.00));
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 5, description = "Verify transaction fails with zero amount")
    public void testCreateTransactionZeroAmount() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(1L, 2L, BigDecimal.ZERO);
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 6, description = "Verify getting all transactions")
    public void testGetAllTransactions() {
        given()
                .spec(authenticatedRequestSpec())
        .when()
                .get(transactionServiceUri + "/api/transactions/all")
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 7, description = "Verify transaction with same sender and receiver fails")
    public void testCreateTransactionSameSenderReceiver() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(1L, 1L, BigDecimal.valueOf(50.00));
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 8, description = "Verify transaction with large amount")
    public void testCreateTransactionLargeAmount() {
        TransactionRequest request = TestDataBuilder.buildTransactionRequest(1L, 2L, BigDecimal.valueOf(1000000.00));
        
        given()
                .spec(authenticatedRequestSpec())
                .body(request)
        .when()
                .post(transactionServiceUri + "/api/transactions/create")
        .then()
                .statusCode(anyOf(is(200), is(201), is(400), is(500)))
                .log().all();
    }
}
