package com.panel.api;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;

/**
 * Teste E2E de API (REST-Assured) validando o contrato HTTP completo
 * contra fixtures reais de sysfs, procfs e Unix Domain Socket Docker.
 */
@QuarkusTest
@QuarkusTestResource(HostTelemetryTestResource.class)
class DashboardApiE2ETest {

    @Test
    void healthEndpointReturnsUp() {
        given()
                .when().get("/api/health")
                .then()
                .statusCode(200)
                .body("status", equalTo("UP"));
    }

    @Test
    void dashboardEndpointReturnsCompleteTelemetryEndToEnd() {
        given()
                .when().get("/api/dashboard")
                .then()
                .statusCode(200)
                // Sistema & CPU
                .body("system.deviceName", equalTo("Galaxy A10s E2E Test"))
                .body("system.hostname", equalTo("galaxy-a10s-test"))
                .body("system.kernel", equalTo("4.19.150-docker-wifi+"))
                .body("system.cpu.cores", equalTo(4))
                .body("system.cpu.perCorePercent", hasSize(4))
                .body("system.uptimeSeconds", equalTo(7200))
                .body("system.memory.usedPercent", equalTo(25.0f))
                // Bateria carregando
                .body("battery.available", is(true))
                .body("battery.charging", is(true))
                .body("battery.capacity", equalTo(85))
                .body("battery.status", equalTo("Charging"))
                .body("battery.temperatureC", equalTo(35.0f))
                .body("battery.voltageV", equalTo(4.21f))
                .body("battery.currentMa", equalTo(650.0f))
                // Armazenamento
                .body("storage.totalBytes", greaterThan(0L))
                // Docker via Unix Socket (running ordenado primeiro + portas IPv4/IPv6 deduplicadas)
                .body("docker.available", is(true))
                .body("docker.version", equalTo("29.1.3"))
                .body("docker.architecture", equalTo("arm64"))
                .body("docker.runningCount", equalTo(1))
                .body("docker.totalCount", equalTo(2))
                .body("docker.containers", hasSize(2))
                .body("docker.containers[0].name", equalTo("portainer"))
                .body("docker.containers[0].state", equalTo("running"))
                .body("docker.containers[0].ports", hasSize(2))
                .body("docker.containers[1].name", equalTo("backup-job"))
                .body("docker.containers[1].state", equalTo("exited"));
    }
}
