package com.panel.service;

import com.panel.model.DashboardModels.BatteryInfo;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class BatteryService {

    @ConfigProperty(name = "panel.battery-path", defaultValue = "/host/sys/battery")
    String configuredPath;

    public BatteryInfo readBattery() {
        Path base = resolveBatteryDir();
        if (base == null) {
            return new BatteryInfo(false, false, 0, "Unavailable", 0.0, 0.0, 0.0, "Unknown", "Unknown");
        }

        int capacity = parseInt(readText(base.resolve("capacity")), 0);
        String status = readText(base.resolve("status"));
        if (status == null || status.isBlank()) {
            status = "Unknown";
        }

        // Android/MediaTek reporta temperatura em décimos de °C (ex.: 360 -> 36.0 °C)
        double tempRaw = parseDouble(readText(base.resolve("temp")), 0.0);
        double temperatureC = tempRaw > 100.0 ? Math.round(tempRaw) / 10.0 : tempRaw;

        // voltage_now em µV (ex.: 4388000 -> 4.39 V) ou batt_vol em mV
        double voltRaw = parseDouble(readText(base.resolve("voltage_now")), -1.0);
        if (voltRaw < 0) {
            voltRaw = parseDouble(readText(base.resolve("batt_vol")), 0.0);
        }
        double voltageV = voltRaw > 100_000 ? voltRaw / 1_000_000.0 : voltRaw / 1_000.0;
        voltageV = Math.round(voltageV * 100.0) / 100.0;

        // current_now em µA (ex.: 976300 -> 976 mA)
        double currRaw = parseDouble(readText(base.resolve("current_now")), 0.0);
        double currentMa = Math.abs(currRaw) > 10_000 ? Math.round(currRaw / 1000.0) : Math.round(currRaw);

        boolean charging = "charging".equalsIgnoreCase(status) || "full".equalsIgnoreCase(status);
        String health = defaultString(readText(base.resolve("health")), "Unknown");
        String technology = defaultString(readText(base.resolve("technology")), "Li-ion");

        return new BatteryInfo(true, charging, capacity, status, temperatureC, voltageV, currentMa, health, technology);
    }

    private Path resolveBatteryDir() {
        Path p = Path.of(configuredPath);
        if (Files.isDirectory(p) && Files.exists(p.resolve("capacity"))) {
            return p;
        }
        Path fallback = Path.of("/sys/class/power_supply/battery");
        if (Files.isDirectory(fallback) && Files.exists(fallback.resolve("capacity"))) {
            return fallback;
        }
        return null;
    }

    private static String readText(Path file) {
        try {
            if (Files.isReadable(file)) {
                return Files.readString(file).trim();
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private static int parseInt(String value, int def) {
        try {
            return value == null ? def : Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static double parseDouble(String value, double def) {
        try {
            return value == null ? def : Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static String defaultString(String value, String def) {
        return (value == null || value.isBlank()) ? def : value;
    }
}
