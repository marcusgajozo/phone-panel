# ADRs — Backend (Padrão Michael Nygard)

Os **Architecture Decision Records (ADRs)** registram decisões arquiteturais relevantes e duradouras do backend, seguindo o formato clássico de **Michael Nygard**:

- **Título:** `NNNN. Título curto da decisão`
- **Data:** `YYYY-MM-DD`
- **Status:** `Proposto` | `Aceito` | `Depreciado` | `Substituído por ADR-XXXX`
- **Contexto:** forças técnicas, restrições de hardware e problema que motivou a decisão
- **Decisão:** o que foi decidido de forma direta e verificável
- **Consequências:** impactos positivos, negativos e trade-offs aceitos

## Índice de ADRs
| # | Título | Status |
|---|---|---|
| [0001](0001-quarkus-java-25-lts.md) | Adotar Quarkus 3 com Java 25 LTS em modo JVM | Aceito |
| [0002](0002-docker-unix-socket-nativo-jdk25.md) | Consultar Docker Engine API via Unix Domain Socket nativo do JDK | Aceito |
| [0003](0003-coleta-cpu-tempo-real-proc-stat.md) | Amostragem de CPU em tempo real via `/proc/stat` com histórico em memória | Aceito |
| [0004](0004-estrategia-testes-e-quality-gates.md) | Estratégia de Testes e Quality Gates (API E2E, Testing Library e Playwright) | Aceito |
| [0005](0005-revisao-pr-com-opencode-go.md) | Revisão Automática de Pull Requests com OpenCode Go | Aceito |
