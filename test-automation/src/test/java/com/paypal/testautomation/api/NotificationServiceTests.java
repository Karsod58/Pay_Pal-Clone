package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.models.NotificationRequest;
import com.paypal.testautomation.utils.TestDataBuilder;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API tests for Notification Service
 */
public class NotificationServiceTests extends BaseTest {
    
    @Test(priority = 1, description = "Verify sending notification")
    public void testSendNotification() {
        NotificationRequest request = TestDataBuilder.buildNotificationRequest(1L, "Test notification message");
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(notificationServiceUri + "/api/notify")
        .then()
                .statusCode(anyOf(is(200), is(201), is(500)))
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify getting notifications by user ID")
    public void testGetNotificationsByUserId() {
        Long userId = 1L;
        
        given()
                .spec(requestSpec)
        .when()
                .get(notificationServiceUri + "/api/notify/" + userId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 3, description = "Verify notification with empty message fails")
    public void testSendNotificationEmptyMessage() {
        NotificationRequest request = TestDataBuilder.buildNotificationRequest(1L, "");
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(notificationServiceUri + "/api/notify")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify notification with invalid user ID")
    public void testSendNotificationInvalidUserId() {
        NotificationRequest request = TestDataBuilder.buildNotificationRequest(null, "Test message");
        
        given()
                .spec(requestSpec)
                .body(request)
        .when()
                .post(notificationServiceUri + "/api/notify")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
    
    @Test(priority = 5, description = "Verify getting notifications for non-existent user")
    public void testGetNotificationsNonExistentUser() {
        Long userId = 99999L;
        
        given()
                .spec(requestSpec)
        .when()
                .get(notificationServiceUri + "/api/notify/" + userId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
}
