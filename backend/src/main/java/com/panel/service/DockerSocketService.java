package com.panel.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.panel.model.DashboardModels.ContainerInfo;
import com.panel.model.DashboardModels.ContainerPort;
import com.panel.model.DashboardModels.DockerInfo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class DockerSocketService {

    @ConfigProperty(name = "panel.docker-socket", defaultValue = "/var/run/docker.sock")
    String dockerSocketPath;

    @Inject
    ObjectMapper objectMapper;

    // TODO: Avaliar ações seguras (start/stop/restart) nos containers — ver backend/docs/Pendências/003-acoes-basicas-containers-docker.md
    public DockerInfo readDocker() {
        Path socket = Path.of(dockerSocketPath);
        if (!Files.exists(socket)) {
            return new DockerInfo(false, null, null, 0, 0, List.of(), "Socket Docker não encontrado: " + dockerSocketPath);
        }

        try {
            JsonNode versionNode = objectMapper.readTree(httpGetUnix(socket, "/version"));
            String version = versionNode.path("Version").asText("unknown");
            String arch = versionNode.path("Arch").asText("unknown");

            JsonNode containersNode = objectMapper.readTree(httpGetUnix(socket, "/containers/json?all=true"));
            List<ContainerInfo> containers = new ArrayList<>();
            int running = 0;

            if (containersNode.isArray()) {
                for (JsonNode c : containersNode) {
                    String fullId = c.path("Id").asText("");
                    String shortId = fullId.length() >= 12 ? fullId.substring(0, 12) : fullId;

                    String name = shortId;
                    JsonNode names = c.path("Names");
                    if (names.isArray() && !names.isEmpty()) {
                        name = names.get(0).asText(shortId).replaceFirst("^/", "");
                    }

                    String image = c.path("Image").asText("");
                    String state = c.path("State").asText("unknown");
                    String status = c.path("Status").asText("");
                    if ("running".equalsIgnoreCase(state)) {
                        running++;
                    }

                    // Deduplica portas IPv4/IPv6 (ex.: 0.0.0.0:9000 e [::]:9000 -> 1 entrada limpa)
                    Map<String, ContainerPort> uniquePorts = new LinkedHashMap<>();
                    JsonNode portsNode = c.path("Ports");
                    if (portsNode.isArray()) {
                        for (JsonNode p : portsNode) {
                            int priv = p.path("PrivatePort").asInt(0);
                            Integer pub = p.has("PublicPort") ? p.path("PublicPort").asInt() : null;
                            String type = p.path("Type").asText("tcp");
                            String ip = p.path("IP").asText("");
                            String key = priv + ":" + (pub == null ? "" : pub) + ":" + type;
                            if (!uniquePorts.containsKey(key) || "0.0.0.0".equals(ip)) {
                                uniquePorts.put(key, new ContainerPort(ip, priv, pub, type));
                            }
                        }
                    }

                    containers.add(new ContainerInfo(
                            shortId,
                            name,
                            image,
                            state,
                            status,
                            new ArrayList<>(uniquePorts.values())
                    ));
                }
            }

            containers.sort(Comparator
                    .comparing((ContainerInfo c) -> !"running".equalsIgnoreCase(c.state()))
                    .thenComparing(ContainerInfo::name));

            return new DockerInfo(true, version, arch, running, containers.size(), containers, null);
        } catch (Exception e) {
            return new DockerInfo(false, null, null, 0, 0, List.of(), e.getMessage());
        }
    }

    private String httpGetUnix(Path socketPath, String requestPath) throws IOException {
        UnixDomainSocketAddress address = UnixDomainSocketAddress.of(socketPath);
        try (SocketChannel channel = SocketChannel.open(StandardProtocolFamily.UNIX)) {
            channel.connect(address);
            String req = "GET " + requestPath + " HTTP/1.1\r\n"
                    + "Host: localhost\r\n"
                    + "Accept: application/json\r\n"
                    + "Connection: close\r\n\r\n";

            ByteBuffer writeBuf = ByteBuffer.wrap(req.getBytes(StandardCharsets.US_ASCII));
            while (writeBuf.hasRemaining()) {
                channel.write(writeBuf);
            }

            ByteArrayOutputStream raw = new ByteArrayOutputStream();
            ByteBuffer readBuf = ByteBuffer.allocate(8192);
            int n;
            while ((n = channel.read(readBuf)) != -1) {
                raw.write(readBuf.array(), 0, n);
                readBuf.clear();
            }

            byte[] all = raw.toByteArray();
            int headerEnd = findHeaderEnd(all);
            if (headerEnd < 0) {
                throw new IOException("Resposta HTTP inválida do Docker socket");
            }

            String headers = new String(all, 0, headerEnd, StandardCharsets.ISO_8859_1);
            byte[] bodyBytes = new byte[all.length - (headerEnd + 4)];
            System.arraycopy(all, headerEnd + 4, bodyBytes, 0, bodyBytes.length);

            if (headers.toLowerCase().contains("transfer-encoding: chunked")) {
                return decodeChunked(bodyBytes);
            }
            return new String(bodyBytes, StandardCharsets.UTF_8);
        }
    }

    private static int findHeaderEnd(byte[] data) {
        for (int i = 0; i < data.length - 3; i++) {
            if (data[i] == '\r' && data[i + 1] == '\n' && data[i + 2] == '\r' && data[i + 3] == '\n') {
                return i;
            }
        }
        return -1;
    }

    private static String decodeChunked(byte[] body) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int pos = 0;
        while (pos < body.length) {
            int lineEnd = pos;
            while (lineEnd < body.length - 1 && !(body[lineEnd] == '\r' && body[lineEnd + 1] == '\n')) {
                lineEnd++;
            }
            String hexSize = new String(body, pos, lineEnd - pos, StandardCharsets.US_ASCII).trim();
            int semi = hexSize.indexOf(';');
            if (semi >= 0) hexSize = hexSize.substring(0, semi).trim();
            if (hexSize.isEmpty()) break;

            int chunkSize = Integer.parseInt(hexSize, 16);
            pos = lineEnd + 2;
            if (chunkSize == 0) break;
            int len = Math.min(chunkSize, body.length - pos);
            out.write(body, pos, len);
            pos += len + 2;
        }
        return out.toString(StandardCharsets.UTF_8);
    }
}
