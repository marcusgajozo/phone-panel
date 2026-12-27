# Pendências — Backend (Efêmeras)

Esta pasta centraliza os detalhamentos de todos os `// TODO:` existentes no código do backend.

## Como funciona esta convenção
1. **No código:** escreva apenas um `// TODO:` curto de 1 linha apontando para o arquivo aqui dentro, evitando comentários longos no meio da lógica:
   ```java
   // TODO: Resumo curto — ver backend/docs/Pendências/NNN-nome-da-pendencia.md
   ```
2. **Aqui em `docs/Pendências/`:** cada arquivo descreve o contexto, motivação e ideias de implementação.
3. **Ciclo de vida efêmero:** pendências **não são permanentes**. Quando uma pendência for resolvida ou descartada, **apague o arquivo `.md` e remova o `// TODO:` do código**. Se a solução envolver uma decisão arquitetural duradoura, promova-a para um ADR em `docs/adrs/` (opcional).

## Pendências Abertas
- [001-monitoramento-multi-dispositivos.md](001-monitoramento-multi-dispositivos.md) — Agregar telemetria de múltiplos celulares (ex.: A10s + Moto E4 Plus)
- [002-sse-ou-websocket-metricas-cpu.md](002-sse-ou-websocket-metricas-cpu.md) — Avaliar envio de métricas em tempo real via SSE/WebSocket
- [003-acoes-basicas-containers-docker.md](003-acoes-basicas-containers-docker.md) — Avaliar ações seguras (`start`/`stop`/`restart`) nos containers
