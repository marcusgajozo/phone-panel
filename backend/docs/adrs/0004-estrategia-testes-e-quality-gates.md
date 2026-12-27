# 0004. Estratégia de Testes e Quality Gates (API E2E, Testing Library e Playwright)

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
Precisamos garantir entregas confiáveis antes de publicar uma nova imagem Docker no GHCR para o celular servidor. Como o backend não usa banco de dados relacional (logo não requer H2), suas fronteiras externas reais são o sistema de arquivos (`/sys/class/power_supply/battery`, `/proc/*`) e o Unix Domain Socket (`/var/run/docker.sock`).

## Decisão
Estruturar **3 Quality Gates obrigatórios** no GitHub Actions (`.github/workflows/build-and-publish.yml`) bloqueando o job `publish`:
1. **Quality Gate 1 (Frontend):** `oxfmt --check`, `oxlint`, `tsgo --noEmit`, testes de componente com **Angular Testing Library + Vitest** (`frontend/src/app/app.component.spec.ts`) e `ng build`.
2. **Quality Gate 2 (Backend):** testes unitários (`BatteryServiceTest`) + **API E2E com Quarkus + REST-Assured** (`DashboardApiE2ETest`) rodando contra fixtures reais temporárias de sysfs/procfs e um servidor real de Unix Domain Socket Docker (`HostTelemetryTestResource`).
3. **Quality Gate 3 (Full-Stack E2E):** **Playwright (Chromium)** em `e2e/` abrindo a aplicação Angular real servida pelo `quarkus-run.jar` real e validando a integração ponta a ponta (UI ↔ API ↔ fixtures do host) sem erros de console.

## Consequências
- **Positivas:**
  - Nenhuma imagem quebrada chega ao GHCR ou ao celular.
  - Testa cada camada no nível certo (rápido nos unitários/componentes, realista no API E2E e no Playwright full-stack) sem precisar subir banco de dados artificial.
- **Negativas / Trade-offs:**
  - Acrescenta ~45–60 segundos ao tempo total da pipeline no GitHub Actions (compensado pela segurança nas entregas).
