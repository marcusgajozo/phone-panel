package com.panel.service;

import com.panel.model.DashboardModels.StorageInfo;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;

@ApplicationScoped
public class StorageService {

    @ConfigProperty(name = "panel.storage-path", defaultValue = "/host/rootfs")
    String configuredPath;

    public StorageInfo readStorage() {
        Path target = Path.of(configuredPath);
        if (!Files.exists(target)) {
            target = Path.of("/");
        }
        try {
            FileStore store = Files.getFileStore(target);
            long total = store.getTotalSpace();
            long usable = store.getUsableSpace();
            long used = Math.max(0L, total - usable);
            double pct = total > 0 ? Math.round((used * 1000.0) / total) / 10.0 : 0.0;
            return new StorageInfo(target.toString(), total, used, usable, pct);
        } catch (Exception e) {
            return new StorageInfo(target.toString(), 0, 0, 0, 0.0);
        }
    }
}
