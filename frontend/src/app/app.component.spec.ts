import { provideZonelessChangeDetection } from "@angular/core";
import { fireEvent, render, screen } from "@testing-library/angular";
import { of, throwError } from "rxjs";
import { describe, expect, it, vi } from "vitest";
import { AppComponent } from "./app.component";
import { DashboardResponse } from "./models/dashboard.model";
import { DashboardService } from "./services/dashboard.service";

const MOCK_DASHBOARD: DashboardResponse = {
  system: {
    deviceName: "Samsung Galaxy A10s (SM-A107M)",
    hostname: "galaxy-a10s",
    architecture: "aarch64",
    kernel: "4.19.150-docker-wifi+",
    cpuCores: 4,
    load1m: 0.45,
    load5m: 0.32,
    load15m: 0.25,
    uptimeSeconds: 7320,
    memory: {
      totalBytes: 2 * 1024 * 1024 * 1024,
      availableBytes: 1.5 * 1024 * 1024 * 1024,
      usedBytes: 512 * 1024 * 1024,
      usedPercent: 25.0,
    },
    cpu: {
      cores: 4,
      usagePercent: 24.5,
      perCorePercent: [30.0, 20.0, 28.0, 20.0],
      load1m: 0.45,
      load5m: 0.32,
      load15m: 0.25,
      historyPercent: [10.0, 18.0, 24.5],
    },
    timestampEpochMs: Date.now(),
  },
  battery: {
    available: true,
    charging: true,
    capacity: 85,
    status: "Charging",
    temperatureC: 35.0,
    voltageV: 4.21,
    currentMa: 650,
    health: "Good",
    technology: "Li-ion",
  },
  storage: {
    mountPath: "/host/rootfs",
    totalBytes: 24 * 1024 * 1024 * 1024,
    usedBytes: 4 * 1024 * 1024 * 1024,
    freeBytes: 20 * 1024 * 1024 * 1024,
    usedPercent: 16.7,
  },
  docker: {
    available: true,
    version: "29.1.3",
    architecture: "arm64",
    runningCount: 1,
    totalCount: 2,
    containers: [
      {
        id: "bbb999888777",
        name: "portainer",
        image: "portainer/portainer-ce:lts",
        state: "running",
        status: "Up 3 hours",
        ports: [{ ip: "0.0.0.0", privatePort: 9000, publicPort: 9000, type: "tcp" }],
      },
      {
        id: "aaa111222333",
        name: "backup-job",
        image: "alpine:3.19",
        state: "exited",
        status: "Exited (0) 2 hours ago",
        ports: [],
      },
    ],
    error: null,
  },
};

describe("AppComponent (Angular Testing Library)", () => {
  it("renderiza bateria carregando, CPU em tempo real, armazenamento e containers Docker", async () => {
    const mockService = { getDashboard: vi.fn(() => of(MOCK_DASHBOARD)) };

    await render(AppComponent, {
      providers: [
        provideZonelessChangeDetection(),
        { provide: DashboardService, useValue: mockService },
      ],
    });

    expect(screen.getByText("Samsung Galaxy A10s (SM-A107M)")).toBeTruthy();
    expect(screen.getAllByText(/Carregando/i).length).toBeGreaterThan(0);
    expect(screen.getByText("CPU em Tempo Real")).toBeTruthy();
    expect(screen.getByText("24.5")).toBeTruthy();
    expect(screen.getByText("portainer")).toBeTruthy();
    expect(screen.getByText("backup-job")).toBeTruthy();
  });

  it("filtra apenas containers rodando ao clicar no toggle Rodando", async () => {
    const mockService = { getDashboard: vi.fn(() => of(MOCK_DASHBOARD)) };

    await render(AppComponent, {
      providers: [
        provideZonelessChangeDetection(),
        { provide: DashboardService, useValue: mockService },
      ],
    });

    expect(screen.getByText("backup-job")).toBeTruthy();

    fireEvent.click(screen.getByRole("radio", { name: /Rodando \(1\)/i }));

    expect(screen.getByText("portainer")).toBeTruthy();
    expect(screen.queryByText("backup-job")).toBeNull();
  });

  it("exibe mensagem de erro quando a API /api/dashboard falha", async () => {
    const mockService = {
      getDashboard: vi.fn(() => throwError(() => new Error("Network down"))),
    };

    await render(AppComponent, {
      providers: [
        provideZonelessChangeDetection(),
        { provide: DashboardService, useValue: mockService },
      ],
    });

    expect(screen.getByText(/Não foi possível conectar à API \/api\/dashboard/i)).toBeTruthy();
  });
});
