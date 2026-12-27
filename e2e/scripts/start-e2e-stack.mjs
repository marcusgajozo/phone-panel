#!/usr/bin/env node
/**
 * Sobe o backend Quarkus REAL (target/quarkus-app/quarkus-run.jar com o Angular embutido)
 * acoplado a fixtures reais de bateria + Unix Domain Socket Docker para o teste E2E full-stack.
 */
import { spawn } from "node:child_process";
import fs from "node:fs";
import net from "node:net";
import os from "node:os";
import path from "node:path";
import { fileURLToPath } from "node:url";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const repoRoot = path.resolve(__dirname, "..", "..");
const jarPath = path.join(repoRoot, "backend", "target", "quarkus-app", "quarkus-run.jar");

if (!fs.existsSync(jarPath)) {
  console.error(`ERRO: JAR não encontrado em ${jarPath}. Compile o frontend + backend antes.`);
  process.exit(1);
}

const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), "phone-panel-e2e-"));
const batteryDir = path.join(tmpDir, "battery");
fs.mkdirSync(batteryDir, { recursive: true });
fs.writeFileSync(path.join(batteryDir, "capacity"), "88\n");
fs.writeFileSync(path.join(batteryDir, "status"), "Charging\n");
fs.writeFileSync(path.join(batteryDir, "temp"), "345\n");
fs.writeFileSync(path.join(batteryDir, "voltage_now"), "4250000\n");
fs.writeFileSync(path.join(batteryDir, "current_now"), "720000\n");
fs.writeFileSync(path.join(batteryDir, "health"), "Good\n");
fs.writeFileSync(path.join(batteryDir, "technology"), "Li-ion\n");

const sockPath = path.join(tmpDir, "docker.sock");
const dockerServer = net.createServer((conn) => {
  conn.once("data", (chunk) => {
    const firstLine = chunk.toString("ascii").split("\r\n")[0] || "";
    let body = "{}";
    if (firstLine.includes("/version")) {
      body = JSON.stringify({ Version: "29.1.3", ApiVersion: "1.52", Arch: "arm64" });
    } else if (firstLine.includes("/containers/json")) {
      body = JSON.stringify([
        {
          Id: "e2e111222333444",
          Names: ["/portainer"],
          Image: "portainer/portainer-ce:lts",
          State: "running",
          Status: "Up 2 hours",
          Ports: [{ IP: "0.0.0.0", PrivatePort: 9000, PublicPort: 9000, Type: "tcp" }],
        },
        {
          Id: "e2e999888777666",
          Names: ["/nightly-backup"],
          Image: "alpine:3.19",
          State: "exited",
          Status: "Exited (0) 1 hour ago",
          Ports: [],
        },
      ]);
    }
    const resp =
      `HTTP/1.1 200 OK\r\nContent-Type: application/json\r\nContent-Length: ${Buffer.byteLength(body)}\r\nConnection: close\r\n\r\n` +
      body;
    conn.end(resp);
  });
});

dockerServer.listen(sockPath);

const child = spawn("java", ["-XX:+UseSerialGC", "-Xms32m", "-Xmx128m", "-jar", jarPath], {
  stdio: "inherit",
  env: {
    ...process.env,
    PORT: "18080",
    PANEL_DEVICE_NAME: "Galaxy A10s (Full-Stack E2E)",
    PANEL_BATTERY_PATH: batteryDir,
    PANEL_DOCKER_SOCKET: sockPath,
  },
});

const cleanup = () => {
  child.kill("SIGTERM");
  dockerServer.close();
  fs.rmSync(tmpDir, { recursive: true, force: true });
};

process.on("SIGINT", () => {
  cleanup();
  process.exit(0);
});
process.on("SIGTERM", () => {
  cleanup();
  process.exit(0);
});
child.on("exit", (code) => {
  dockerServer.close();
  fs.rmSync(tmpDir, { recursive: true, force: true });
  process.exit(code ?? 0);
});
