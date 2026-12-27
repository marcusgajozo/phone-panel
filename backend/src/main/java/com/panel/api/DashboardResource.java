package com.panel.api;

import com.panel.model.DashboardModels.DashboardResponse;
import com.panel.service.BatteryService;
import com.panel.service.DockerSocketService;
import com.panel.service.StorageService;
import com.panel.service.SystemService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.Map;

@Path("/api")
@Produces(MediaType.APPLICATION_JSON)
public class DashboardResource {

    @Inject
    SystemService systemService;

    @Inject
    BatteryService batteryService;

    @Inject
    StorageService storageService;

    @Inject
    DockerSocketService dockerSocketService;

    // TODO: Suportar agregação de múltiplos aparelhos — ver backend/docs/Pendências/001-monitoramento-multi-dispositivos.md
    @GET
    @Path("/dashboard")
    public DashboardResponse dashboard() {
        return new DashboardResponse(
                systemService.readSystem(),
                batteryService.readBattery(),
                storageService.readStorage(),
                dockerSocketService.readDocker()
        );
    }

    @GET
    @Path("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
