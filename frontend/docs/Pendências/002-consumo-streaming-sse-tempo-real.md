# Pendência 002 — Consumir Streaming SSE em Tempo Real

- **Referência no código:** `frontend/src/app/services/dashboard.service.ts`
- **Status:** Aberta (efêmera)

## Contexto
Atualmente o `AppComponent` chama `DashboardService.getDashboard()` a cada 2 segundos via `setInterval`. Caso o backend exponha `/api/dashboard/stream` (ver `backend/docs/Pendências/002-sse-ou-websocket-metricas-cpu.md`), o frontend pode consumir via `EventSource` nativo do navegador.

## Ideia Inicial
- Expor método `streamDashboard(): Observable<DashboardResponse>` usando `EventSource('/api/dashboard/stream')` com reconexão automática e fallback para polling HTTP.

## Critério de Encerramento
Remover este arquivo e o `// TODO:` em `dashboard.service.ts` quando o streaming for adotado ou descartado.
