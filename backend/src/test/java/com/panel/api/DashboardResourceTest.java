package com.panel.api;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class DashboardResourceTest {

    @Test
    void healthEndpointReturnsUp() {
        given()
                .when().get("/api/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void dashboardEndpointReturnsStructuredMetrics() {
        given()
                .when().get("/api/dashboard")
                .then()
                .statusCode(200)
                .body("system", notNullValue())
                .body("system.cpu", notNullValue())
                .body("system.cpu.cores", greaterThan(0))
                .body("battery", notNullValue())
                .body("storage", notNullValue())
                .body("docker", notNullValue());
    }
}
