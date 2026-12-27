package com.panel.api;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Sobe um ambiente completo e isolado para o teste E2E de API:
 * - sysfs simulado de bateria (carregando em 85%, 35.0°C, 4.21V, 650mA)
 * - procfs simulado (4 cores em /proc/stat, meminfo, loadavg, uptime)
 * - Unix Domain Socket real simulando a Docker Engine API (/version e /containers/json)
 */
public class HostTelemetryTestResource implements QuarkusTestResourceLifecycleManager {

    private Path tempRoot;
    private ServerSocketChannel dockerServer;
    private Thread serverThread;
    private volatile boolean running;

    @Override
    public Map<String, String> start() {
        try {
            tempRoot = Files.createTempDirectory("panel-e2e-");
            Path batteryDir = Files.createDirectories(tempRoot.resolve("battery"));
            Path procDir = Files.createDirectories(tempRoot.resolve("proc"));
            Path kernelDir = Files.createDirectories(procDir.resolve("sys/kernel"));

            Files.writeString(batteryDir.resolve("capacity"), "85\n");
            Files.writeString(batteryDir.resolve("status"), "Charging\n");
            Files.writeString(batteryDir.resolve("temp"), "350\n");
            Files.writeString(batteryDir.resolve("voltage_now"), "4210000\n");
            Files.writeString(batteryDir.resolve("current_now"), "650000\n");
            Files.writeString(batteryDir.resolve("health"), "Good\n");
            Files.writeString(batteryDir.resolve("technology"), "Li-ion\n");

            Files.writeString(procDir.resolve("stat"), """
                    cpu  1000 100 500 8400 0 0 0 0 0 0
                    cpu0 250 25 125 2100 0 0 0 0 0 0
                    cpu1 250 25 125 2100 0 0 0 0 0 0
                    cpu2 250 25 125 2100 0 0 0 0 0 0
                    cpu3 250 25 125 2100 0 0 0 0 0 0
                    """);
            Files.writeString(procDir.resolve("meminfo"), """
                    MemTotal:        2097152 kB
                    MemFree:         1048576 kB
                    MemAvailable:    1572864 kB
                    """);
            Files.writeString(procDir.resolve("loadavg"), "0.42 0.35 0.28 1/120 456\n");
            Files.writeString(procDir.resolve("uptime"), "7200.50 25000.00\n");
            Files.writeString(kernelDir.resolve("osrelease"), "4.19.150-docker-wifi+\n");
            Files.writeString(kernelDir.resolve("hostname"), "galaxy-a10s-test\n");

            Path socketPath = tempRoot.resolve("docker.sock");
            startMockDockerServer(socketPath);

            return Map.of(
                    "panel.device-name", "Galaxy A10s E2E Test",
                    "panel.battery-path", batteryDir.toString(),
                    "panel.proc-path", procDir.toString(),
                    "panel.storage-path", tempRoot.toString(),
                    "panel.docker-socket", socketPath.toString()
            );
        } catch (IOException e) {
            throw new RuntimeException("Falha ao preparar fixtures de teste E2E", e);
        }
    }

    private void startMockDockerServer(Path socketPath) throws IOException {
        dockerServer = ServerSocketChannel.open(StandardProtocolFamily.UNIX);
        dockerServer.bind(UnixDomainSocketAddress.of(socketPath));
        running = true;

        serverThread = new Thread(() -> {
            while (running) {
                try (SocketChannel client = dockerServer.accept()) {
                    ByteBuffer buf = ByteBuffer.allocate(2048);
                    int read = client.read(buf);
                    if (read <= 0) continue;
                    String req = new String(buf.array(), 0, read, StandardCharsets.US_ASCII);
                    String firstLine = req.split("\r\n", 2)[0];

                    String json;
                    if (firstLine.contains("/version")) {
                        json = "{\"Version\":\"29.1.3\",\"ApiVersion\":\"1.52\",\"Arch\":\"arm64\"}";
                    } else if (firstLine.contains("/containers/json")) {
                        json = """
                                [
                                  {
                                    "Id": "aaa111222333444555",
                                    "Names": ["/backup-job"],
                                    "Image": "alpine:3.19",
                                    "State": "exited",
                                    "Status": "Exited (0) 2 hours ago",
                                    "Ports": []
                                  },
                                  {
                                    "Id": "bbb999888777666555",
                                    "Names": ["/portainer"],
                                    "Image": "portainer/portainer-ce:lts",
                                    "State": "running",
                                    "Status": "Up 3 hours",
                                    "Ports": [
                                      {"IP": "0.0.0.0", "PrivatePort": 9000, "PublicPort": 9000, "Type": "tcp"},
                                      {"IP": "::", "PrivatePort": 9000, "PublicPort": 9000, "Type": "tcp"},
                                      {"IP": "0.0.0.0", "PrivatePort": 9443, "PublicPort": 9443, "Type": "tcp"}
                                    ]
                                  }
                                ]
                                """;
                    } else {
                        json = "{}";
                    }

                    byte[] body = json.getBytes(StandardCharsets.UTF_8);
                    String resp = "HTTP/1.1 200 OK\r\n"
                            + "Content-Type: application/json\r\n"
                            + "Content-Length: " + body.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    client.write(ByteBuffer.wrap(resp.getBytes(StandardCharsets.US_ASCII)));
                    client.write(ByteBuffer.wrap(body));
                } catch (IOException ignored) {
                    if (!running) break;
                }
            }
        }, "mock-docker-unix-server");
        serverThread.setDaemon(true);
        serverThread.start();
    }

    @Override
    public void stop() {
        running = false;
        try {
            if (dockerServer != null) dockerServer.close();
        } catch (IOException ignored) {
        }
        if (tempRoot != null && Files.exists(tempRoot)) {
            try (Stream<Path> walk = Files.walk(tempRoot)) {
                walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                    }
                });
            } catch (IOException ignored) {
            }
        }
    }
}
