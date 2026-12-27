package com.panel.model;

import java.util.List;

public final class DashboardModels {

    private DashboardModels() {}

    public record BatteryInfo(
            boolean available,
            boolean charging,
            int capacity,
            String status,
            double temperatureC,
            double voltageV,
            double currentMa,
            String health,
            String technology
    ) {}

    public record StorageInfo(
            String mountPath,
            long totalBytes,
            long usedBytes,
            long freeBytes,
            double usedPercent
    ) {}

    public record MemoryInfo(
            long totalBytes,
            long availableBytes,
            long usedBytes,
            double usedPercent
    ) {}

    public record CpuInfo(
            int cores,
            double usagePercent,
            List<Double> perCorePercent,
            double load1m,
            double load5m,
            double load15m,
            List<Double> historyPercent
    ) {}

    public record SystemInfo(
            String deviceName,
            String hostname,
            String architecture,
            String kernel,
            int cpuCores,
            double load1m,
            double load5m,
            double load15m,
            long uptimeSeconds,
            MemoryInfo memory,
            CpuInfo cpu,
            long timestampEpochMs
    ) {}

    public record ContainerPort(
            String ip,
            int privatePort,
            Integer publicPort,
            String type
    ) {}

    public record ContainerInfo(
            String id,
            String name,
            String image,
            String state,
            String status,
            List<ContainerPort> ports
    ) {}

    public record DockerInfo(
            boolean available,
            String version,
            String architecture,
            int runningCount,
            int totalCount,
            List<ContainerInfo> containers,
            String error
    ) {}

    public record DashboardResponse(
            SystemInfo system,
            BatteryInfo battery,
            StorageInfo storage,
            DockerInfo docker
    ) {}
}
