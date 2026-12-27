package com.panel.service;

import com.panel.model.DashboardModels.BatteryInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatteryServiceTest {

    @Test
    void readsSamsungMicrovoltChargingBattery(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("capacity"), "72\n");
        Files.writeString(dir.resolve("status"), "Charging\n");
        Files.writeString(dir.resolve("temp"), "345\n");
        Files.writeString(dir.resolve("voltage_now"), "4120000\n");
        Files.writeString(dir.resolve("current_now"), "810000\n");

        BatteryService svc = new BatteryService();
        svc.configuredPath = dir.toString();

        BatteryInfo info = svc.readBattery();
        assertTrue(info.available());
        assertTrue(info.charging());
        assertEquals(72, info.capacity());
        assertEquals("Charging", info.status());
        assertEquals(34.5, info.temperatureC());
        assertEquals(4.12, info.voltageV());
        assertEquals(810.0, info.currentMa());
    }

    @Test
    void readsMotorolaMillivoltDischargingBattery(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("capacity"), "48\n");
        Files.writeString(dir.resolve("status"), "Discharging\n");
        Files.writeString(dir.resolve("temp"), "310\n");
        Files.writeString(dir.resolve("batt_vol"), "3820\n");
        Files.writeString(dir.resolve("current_now"), "-320\n");

        BatteryService svc = new BatteryService();
        svc.configuredPath = dir.toString();

        BatteryInfo info = svc.readBattery();
        assertTrue(info.available());
        assertFalse(info.charging());
        assertEquals(48, info.capacity());
        assertEquals(3.82, info.voltageV());
        assertEquals(-320.0, info.currentMa());
    }
}
