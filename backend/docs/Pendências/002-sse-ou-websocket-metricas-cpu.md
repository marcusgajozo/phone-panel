# Pendência 002 — Envio de Métricas em Tempo Real via SSE ou WebSocket

- **Referência no código:** `backend/src/main/java/com/panel/service/CpuMetricsService.java`
- **Status:** Aberta (efêmera)

## Contexto
Hoje o frontend faz polling HTTP em `/api/dashboard` a cada 2 segundos, o que já é bem leve na rede local. Caso a frequência de atualização aumente (ex.: 1s ou gráficos detalhados por container), **Server-Sent Events (SSE)** com `RestStreamElementType` do Quarkus evitaria overhead de novas conexões HTTP repetidas.

## Ideia Inicial
- Expor `GET /api/dashboard/stream` com `MediaType.SERVER_SENT_EVENTS` emitindo snapshots a cada 1–2s.
- Manter `/api/dashboard` como fallback simples para health/integrações.

## Critério de Encerramento
Remover este arquivo e o `// TODO:` ao adotar SSE/WebSocket ou ao decidir manter polling indefinidamente.
