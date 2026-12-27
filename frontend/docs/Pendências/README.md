# Pendências — Frontend (Efêmeras)

Esta pasta centraliza os detalhamentos de todos os `// TODO:` presentes no código do frontend.

## Como funciona esta convenção
1. **No código:** mantenha apenas um comentário `// TODO:` curto apontando para o arquivo correspondente aqui dentro:
   ```ts
   // TODO: Resumo curto — ver frontend/docs/Pendências/NNN-nome-da-pendencia.md
   ```
2. **Aqui em `docs/Pendências/`:** registre contexto, ideias e próximos passos sem poluir o código-fonte.
3. **Ciclo de vida efêmero:** pendências **não são eternas**. Ao resolver ou desistir de uma pendência, **apague o arquivo `.md` e remova o `// TODO:` do código**. Se ela gerar uma decisão estrutural relevante, opcionalmente crie um ADR em `docs/adrs/`.

## Pendências Abertas
- [001-seletor-de-dispositivos-homelab.md](001-seletor-de-dispositivos-homelab.md) — Seletor na barra superior para alternar/visualizar múltiplos aparelhos (A10s + Moto E4 Plus)
- [002-consumo-streaming-sse-tempo-real.md](002-consumo-streaming-sse-tempo-real.md) — Migrar polling de 2s para SSE quando o endpoint de streaming existir no backend
