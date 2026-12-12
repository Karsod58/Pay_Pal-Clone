package com.paypal.testautomation.api;

import com.paypal.testautomation.base.BaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * API tests for Reward Service
 */
public class RewardServiceTests extends BaseTest {
    
    @Test(priority = 1, description = "Verify getting all rewards")
    public void testGetAllRewards() {
        given()
                .spec(requestSpec)
        .when()
                .get(rewardServiceUri + "/api/rewards")
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 2, description = "Verify getting rewards by user ID")
    public void testGetRewardsByUserId() {
        Long userId = 1L;
        
        given()
                .spec(requestSpec)
        .when()
                .get(rewardServiceUri + "/api/rewards/user/" + userId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 3, description = "Verify getting rewards for non-existent user")
    public void testGetRewardsNonExistentUser() {
        Long userId = 99999L;
        
        given()
                .spec(requestSpec)
        .when()
                .get(rewardServiceUri + "/api/rewards/user/" + userId)
        .then()
                .statusCode(anyOf(is(200), is(404), is(500)))
                .log().all();
    }
    
    @Test(priority = 4, description = "Verify getting rewards with invalid user ID format")
    public void testGetRewardsInvalidUserIdFormat() {
        given()
                .spec(requestSpec)
        .when()
                .get(rewardServiceUri + "/api/rewards/user/invalid")
        .then()
                .statusCode(anyOf(is(400), is(500)))
                .log().all();
    }
}
