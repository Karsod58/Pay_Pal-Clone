package com.paypal.testautomation.observability;

import com.paypal.testautomation.base.BaseTest;
import com.paypal.testautomation.config.TestConfig;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

public class ObservabilityTests extends BaseTest {

    @BeforeClass
    public void setupGatewayAuthentication() {
        setAuthToken(createAuthToken());
    }

    @DataProvider(name = "services")
    public static Object[][] services() {
        String baseUri = TestConfig.getProperty("base.uri", "http://localhost");
        return new Object[][] {
                {"user-service", baseUri + ":" + TestConfig.getProperty("user.service.port", "8081")},
                {"transaction-service", baseUri + ":" + TestConfig.getProperty("transaction.service.port", "8082")},
                {"wallet-service", baseUri + ":" + TestConfig.getProperty("wallet.service.port", "8083")},
                {"notification-service", baseUri + ":" + TestConfig.getProperty("notification.service.port", "8084")},
                {"reward-service", baseUri + ":" + TestConfig.getProperty("reward.service.port", "8085")},
                {"api-gateway", baseUri + ":" + TestConfig.getProperty("gateway.port", "8080")}
        };
    }

    @Test(dataProvider = "services", description = "Verify health endpoint for every service")
    public void healthEndpointReportsUp(String serviceName, String serviceUri) {
        given()
                .spec("api-gateway".equals(serviceName) ? authenticatedRequestSpec() : requestSpec)
                .accept(ContentType.JSON)
        .when()
                .get(serviceUri + "/actuator/health")
        .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test(dataProvider = "services", description = "Verify Prometheus metrics are exposed by every service")
    public void prometheusEndpointExposesJvmMetrics(String serviceName, String serviceUri) {
        given()
                .spec("api-gateway".equals(serviceName) ? authenticatedRequestSpec() : requestSpec)
                .accept("text/plain")
        .when()
                .get(serviceUri + "/actuator/prometheus")
        .then()
                .statusCode(200)
                .contentType(containsString("text/plain"))
                .body(containsString("jvm_memory_used_bytes"));
    }
}
