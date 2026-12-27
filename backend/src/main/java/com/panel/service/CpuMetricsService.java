package com.panel.service;

import com.panel.model.DashboardModels.CpuInfo;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@ApplicationScoped
public class CpuMetricsService {

    private static final int HISTORY_LIMIT = 30;

    @ConfigProperty(name = "panel.proc-path", defaultValue = "/host/proc")
    String configuredProcPath;

    private ScheduledExecutorService scheduler;
    private CpuTimes prevTotal;
    private List<CpuTimes> prevCores = List.of();
    private double lastTotalUsage = 0.0;
    private List<Double> lastPerCoreUsage = List.of();
    private final Deque<Double> history = new ArrayDeque<>(HISTORY_LIMIT);

    private record CpuTimes(long active, long total) {}

    @PostConstruct
    void start() {
        sampleOnce();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "cpu-metrics-sampler");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(this::sampleOnce, 1, 1, TimeUnit.SECONDS);
    }

    @PreDestroy
    void stop() {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
    }

    // TODO: Avaliar envio de métricas em tempo real via SSE/WebSocket — ver backend/docs/Pendências/002-sse-ou-websocket-metricas-cpu.md
    public synchronized CpuInfo snapshot(double load1m, double load5m, double load15m) {
        int cores = !lastPerCoreUsage.isEmpty()
                ? lastPerCoreUsage.size()
                : Runtime.getRuntime().availableProcessors();
        return new CpuInfo(
                cores,
                lastTotalUsage,
                List.copyOf(lastPerCoreUsage),
                load1m,
                load5m,
                load15m,
                List.copyOf(history)
        );
    }

    private synchronized void sampleOnce() {
        Path statFile = resolveProcDir().resolve("stat");
        if (!Files.isReadable(statFile)) {
            return;
        }
        try {
            List<String> lines = Files.readAllLines(statFile);
            CpuTimes currentTotal = null;
            List<CpuTimes> currentCores = new ArrayList<>();

            for (String line : lines) {
                if (line.startsWith("cpu ")) {
                    currentTotal = parseCpuLine(line);
                } else if (line.startsWith("cpu") && line.length() > 3 && Character.isDigit(line.charAt(3))) {
                    CpuTimes ct = parseCpuLine(line);
                    if (ct != null) {
                        currentCores.add(ct);
                    }
                }
            }

            if (currentTotal != null) {
                if (prevTotal != null) {
                    lastTotalUsage = computePercent(prevTotal, currentTotal);
                    if (history.size() >= HISTORY_LIMIT) {
                        history.pollFirst();
                    }
                    history.addLast(lastTotalUsage);
                }
                prevTotal = currentTotal;
            }

            if (!currentCores.isEmpty()) {
                if (prevCores.size() == currentCores.size()) {
                    List<Double> perCore = new ArrayList<>(currentCores.size());
                    for (int i = 0; i < currentCores.size(); i++) {
                        perCore.add(computePercent(prevCores.get(i), currentCores.get(i)));
                    }
                    lastPerCoreUsage = perCore;
                } else if (lastPerCoreUsage.isEmpty()) {
                    List<Double> zeros = new ArrayList<>(currentCores.size());
                    for (int i = 0; i < currentCores.size(); i++) {
                        zeros.add(0.0);
                    }
                    lastPerCoreUsage = zeros;
                }
                prevCores = currentCores;
            }
        } catch (Exception ignored) {
        }
    }

    private Path resolveProcDir() {
        Path p = Path.of(configuredProcPath);
        if (Files.isDirectory(p) && Files.exists(p.resolve("stat"))) {
            return p;
        }
        return Path.of("/proc");
    }

    private static CpuTimes parseCpuLine(String line) {
        String[] parts = line.trim().split("\\s+");
        if (parts.length < 5) return null;
        try {
            long user = Long.parseLong(parts[1]);
            long nice = Long.parseLong(parts[2]);
            long system = Long.parseLong(parts[3]);
            long idle = Long.parseLong(parts[4]);
            long iowait = parts.length > 5 ? Long.parseLong(parts[5]) : 0L;
            long irq = parts.length > 6 ? Long.parseLong(parts[6]) : 0L;
            long softirq = parts.length > 7 ? Long.parseLong(parts[7]) : 0L;
            long steal = parts.length > 8 ? Long.parseLong(parts[8]) : 0L;

            long idleAll = idle + iowait;
            long active = user + nice + system + irq + softirq + steal;
            return new CpuTimes(active, active + idleAll);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double computePercent(CpuTimes prev, CpuTimes curr) {
        long deltaTotal = curr.total() - prev.total();
        long deltaActive = curr.active() - prev.active();
        if (deltaTotal <= 0) return 0.0;
        double pct = (deltaActive * 100.0) / deltaTotal;
        pct = Math.max(0.0, Math.min(100.0, pct));
        return Math.round(pct * 10.0) / 10.0;
    }
}
