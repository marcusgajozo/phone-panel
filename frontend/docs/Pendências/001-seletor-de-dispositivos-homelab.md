# Pendência 001 — Seletor de Múltiplos Dispositivos no Homelab

- **Referência no código:** `frontend/src/app/app.component.ts`
- **Status:** Aberta (efêmera)

## Contexto
Hoje a home exibe os dados de um único aparelho (Samsung Galaxy A10s). Quando o backend passar a agregar nós remotos (ver `backend/docs/Pendências/001-monitoramento-multi-dispositivos.md`), o frontend poderá listar e alternar entre vários celulares (ex.: Galaxy A10s + Moto E4 Plus).

## Ideia Inicial
- Adicionar abas ou um `mat-select` na `mat-toolbar` para escolher o dispositivo ativo (ou visão consolidada em resumo).
- Extrair os cards de Bateria, CPU, RAM, Armazenamento e Containers para componentes standalone dedicados em `src/app/components/`.

## Critério de Encerramento
Remover este arquivo e o `// TODO:` em `app.component.ts` após implementar ou descartar a feature.
