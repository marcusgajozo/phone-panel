package com.panel.service;

import com.panel.model.DashboardModels.CpuInfo;
import com.panel.model.DashboardModels.MemoryInfo;
import com.panel.model.DashboardModels.SystemInfo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@ApplicationScoped
public class SystemService {

    @ConfigProperty(name = "panel.device-name", defaultValue = "Samsung Galaxy A10s (SM-A107M)")
    String deviceName;

    @ConfigProperty(name = "panel.proc-path", defaultValue = "/host/proc")
    String configuredProcPath;

    @Inject
    CpuMetricsService cpuMetricsService;

    public SystemInfo readSystem() {
        Path procDir = resolveProcDir();
        MemoryInfo memory = readMemory(procDir.resolve("meminfo"));
        double[] loads = readLoadAvg(procDir.resolve("loadavg"));
        CpuInfo cpu = cpuMetricsService.snapshot(loads[0], loads[1], loads[2]);
        long uptimeSeconds = readUptime(procDir.resolve("uptime"));
        String kernel = readKernel(procDir.resolve("sys/kernel/osrelease"));
        String hostname = readHostname(procDir.resolve("sys/kernel/hostname"));

        return new SystemInfo(
                deviceName,
                hostname,
                System.getProperty("os.arch", "unknown"),
                kernel,
                cpu.cores(),
                loads[0],
                loads[1],
                loads[2],
                uptimeSeconds,
                memory,
                cpu,
                System.currentTimeMillis()
        );
    }

    private Path resolveProcDir() {
        Path p = Path.of(configuredProcPath);
        if (Files.isDirectory(p) && Files.exists(p.resolve("meminfo"))) {
            return p;
        }
        return Path.of("/proc");
    }

    private static MemoryInfo readMemory(Path meminfo) {
        long totalKb = 0;
        long availableKb = -1;
        long freeKb = 0;
        long buffersKb = 0;
        long cachedKb = 0;
        try {
            List<String> lines = Files.readAllLines(meminfo);
            for (String line : lines) {
                if (line.startsWith("MemTotal:")) totalKb = parseKb(line);
                else if (line.startsWith("MemAvailable:")) availableKb = parseKb(line);
                else if (line.startsWith("MemFree:")) freeKb = parseKb(line);
                else if (line.startsWith("Buffers:")) buffersKb = parseKb(line);
                else if (line.startsWith("Cached:")) cachedKb = parseKb(line);
            }
        } catch (Exception ignored) {
        }
        if (availableKb < 0) {
            availableKb = freeKb + buffersKb + cachedKb;
        }
        long totalBytes = totalKb * 1024L;
        long availBytes = Math.min(totalBytes, availableKb * 1024L);
        long usedBytes = Math.max(0L, totalBytes - availBytes);
        double pct = totalBytes > 0 ? Math.round((usedBytes * 1000.0) / totalBytes) / 10.0 : 0.0;
        return new MemoryInfo(totalBytes, availBytes, usedBytes, pct);
    }

    private static long parseKb(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length >= 2) {
            try {
                return Long.parseLong(parts[1]);
            } catch (NumberFormatException ignored) {
            }
        }
        return 0L;
    }

    private static double[] readLoadAvg(Path loadavg) {
        try {
            String[] parts = Files.readString(loadavg).trim().split("\\s+");
            if (parts.length >= 3) {
                return new double[]{
                        Double.parseDouble(parts[0]),
                        Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2])
                };
            }
        } catch (Exception ignored) {
        }
        return new double[]{0.0, 0.0, 0.0};
    }

    private static long readUptime(Path uptime) {
        try {
            String[] parts = Files.readString(uptime).trim().split("\\s+");
            if (parts.length >= 1) {
                return (long) Double.parseDouble(parts[0]);
            }
        } catch (Exception ignored) {
        }
        return 0L;
    }

    private static String readKernel(Path osrelease) {
        try {
            if (Files.isReadable(osrelease)) {
                return Files.readString(osrelease).trim();
            }
        } catch (Exception ignored) {
        }
        return System.getProperty("os.version", "Linux");
    }

    private static String readHostname(Path hostFile) {
        try {
            if (Files.isReadable(hostFile)) {
                return Files.readString(hostFile).trim();
            }
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception ignored) {
            return "android-server";
        }
    }
}
