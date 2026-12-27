import { Injectable, inject } from "@angular/core";
import { HttpClient } from "@angular/common/http";
import { Observable } from "rxjs";
import { DashboardResponse } from "../models/dashboard.model";

@Injectable({ providedIn: "root" })
export class DashboardService {
  private readonly http = inject(HttpClient);

  // TODO: Migrar polling de 2s para SSE quando disponível — ver frontend/docs/Pendências/002-consumo-streaming-sse-tempo-real.md
  getDashboard(): Observable<DashboardResponse> {
    return this.http.get<DashboardResponse>("/api/dashboard");
  }
}
