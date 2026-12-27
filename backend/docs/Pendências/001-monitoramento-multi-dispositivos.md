# Pendência 001 — Monitoramento Multi-Dispositivos

- **Referência no código:** `backend/src/main/java/com/panel/api/DashboardResource.java`
- **Status:** Aberta (efêmera)

## Contexto
Atualmente o backend coleta apenas os dados locais do aparelho onde está rodando (Galaxy A10s). Como temos também o **Motorola Moto E4 Plus (`armhf` 32-bit)** na mesma rede local, seria útil visualizar todos os dispositivos em um único painel central.

## Ideia Inicial
- Permitir configurar via variável de ambiente (ex.: `PANEL_REMOTE_NODES`) uma lista de agentes remotos expondo `/api/dashboard` (como um micro-agente em Python/Go no Moto E4 Plus).
- Expor `GET /api/nodes` retornando o nó local + nós remotos com timeout curto (~2s) para não travar a tela caso algum celular esteja offline.

## Critério de Encerramento
Quando implementado (ou descartado), remover este arquivo e o `// TODO:` em `DashboardResource.java`. Se virar protocolo fixo entre nós, registrar um ADR.
