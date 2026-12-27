import { Component, OnDestroy, OnInit, computed, inject, signal } from "@angular/core";
import { MatToolbarModule } from "@angular/material/toolbar";
import { MatCardModule } from "@angular/material/card";
import { MatButtonModule } from "@angular/material/button";
import { MatButtonToggleModule } from "@angular/material/button-toggle";
import { MatIconModule } from "@angular/material/icon";
import { MatProgressBarModule } from "@angular/material/progress-bar";
import { MatProgressSpinnerModule } from "@angular/material/progress-spinner";
import { MatChipsModule } from "@angular/material/chips";
import { DashboardService } from "./services/dashboard.service";
import { ContainerInfo, DashboardResponse } from "./models/dashboard.model";

@Component({
  selector: "app-root",
  standalone: true,
  imports: [
    MatToolbarModule,
    MatCardModule,
    MatButtonModule,
    MatButtonToggleModule,
    MatIconModule,
    MatProgressBarModule,
    MatProgressSpinnerModule,
    MatChipsModule,
  ],
  templateUrl: "./app.component.html",
})
export class AppComponent implements OnInit, OnDestroy {
  private readonly dashboardService = inject(DashboardService);
  private timer: ReturnType<typeof setInterval> | null = null;

  readonly data = signal<DashboardResponse | null>(null);
  readonly loading = signal<boolean>(true);
  readonly error = signal<string | null>(null);
  readonly lastUpdated = signal<string>("");
  readonly filterMode = signal<"all" | "running">("all");
  readonly hostAddress = window.location.hostname || "localhost";

  readonly filteredContainers = computed<ContainerInfo[]>(() => {
    const docker = this.data()?.docker;
    if (!docker) return [];
    return this.filterMode() === "running"
      ? docker.containers.filter((c) => c.state.toLowerCase() === "running")
      : docker.containers;
  });

  ngOnInit(): void {
    this.refresh();
    this.timer = setInterval(() => this.refresh(), 5000);
  }

  ngOnDestroy(): void {
    if (this.timer) {
      clearInterval(this.timer);
    }
  }

  refresh(): void {
    this.dashboardService.getDashboard().subscribe({
      next: (res) => {
        this.data.set(res);
        this.error.set(null);
        this.loading.set(false);
        this.lastUpdated.set(new Date().toLocaleTimeString("pt-BR"));
      },
      error: () => {
        this.error.set("Não foi possível conectar à API /api/dashboard");
        this.loading.set(false);
      },
    });
  }

  setFilter(mode: "all" | "running"): void {
    this.filterMode.set(mode);
  }

  batteryIcon(status: string, capacity: number): string {
    if (status.toLowerCase() === "charging") return "battery_charging_full";
    if (capacity >= 90) return "battery_full";
    if (capacity >= 60) return "battery_5_bar";
    if (capacity >= 30) return "battery_3_bar";
    return "battery_alert";
  }

  batteryToneClass(capacity: number): string {
    if (capacity >= 50) return "text-emerald-400";
    if (capacity >= 20) return "text-amber-400";
    return "text-rose-400";
  }

  usageToneClass(percent: number): string {
    if (percent < 70) return "text-emerald-400";
    if (percent < 88) return "text-amber-400";
    return "text-rose-400";
  }

  formatBytes(bytes: number): string {
    if (!bytes || bytes <= 0) return "0 B";
    const units = ["B", "KB", "MB", "GB", "TB"];
    const exp = Math.min(Math.floor(Math.log(bytes) / Math.log(1024)), units.length - 1);
    const val = bytes / Math.pow(1024, exp);
    return `${val.toFixed(exp >= 3 ? 1 : 0)} ${units[exp]}`;
  }

  formatUptime(seconds: number): string {
    if (!seconds || seconds < 0) return "0m";
    const d = Math.floor(seconds / 86400);
    const h = Math.floor((seconds % 86400) / 3600);
    const m = Math.floor((seconds % 3600) / 60);
    if (d > 0) return `${d}d ${h}h ${m}m`;
    if (h > 0) return `${h}h ${m}m`;
    return `${m}m`;
  }

  portUrl(port: number): string {
    const protocol = port === 9443 || port === 443 ? "https" : "http";
    return `${protocol}://${this.hostAddress}:${port}`;
  }

  translateBatteryStatus(status: string): string {
    switch (status.toLowerCase()) {
      case "charging":
        return "Carregando";
      case "discharging":
        return "Na bateria";
      case "full":
        return "Carga completa";
      case "not charging":
        return "Conectado (sem carga)";
      default:
        return status;
    }
  }
}
