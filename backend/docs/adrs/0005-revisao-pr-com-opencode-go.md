# 0005. Revisão Automática de Pull Requests com OpenCode Go

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
Além dos 3 Quality Gates determinísticos (lint/format/typecheck, testes unitários/API E2E e Playwright E2E), queremos uma revisão automática de código por IA em todo Pull Request usando a assinatura **OpenCode Go** do mantenedor, verificando bugs lógicos, impacto de RAM no Galaxy A10s, segurança e aderência aos ADRs.

## Decisão
Adicionar o workflow independente `.github/workflows/pr-ai-review.yml` executando o **OpenCode CLI (`opencode run`)** autenticado via GitHub Secret `OPENCODE_API_KEY` (com modelo padrão `opencode-go/deepseek-v4-pro`, configurável via Repository Variable `OPENCODE_MODEL`) e publicando/atualizando um único comentário sticky no PR via `gh`.

O workflow é restrito a PRs do próprio repositório (e comentários `/review` ou `/oc` apenas de `OWNER`/`MEMBER`/`COLLABORATOR`) para evitar vazamento de secrets em forks externos, e pula graciosamente caso `OPENCODE_API_KEY` ainda não esteja configurado.

## Consequências
- **Positivas:**
  - Feedback automático de revisão em português em todo PR (sem instalar GitHub App de terceiros).
  - Não bloqueia nem atrasa o build principal se o secret ainda não existir.
  - Modelo trocável sem mexer no código apenas mudando a variable `OPENCODE_MODEL`.
- **Negativas / Trade-offs:**
  - Consome cota da assinatura OpenCode Go proporcional ao tamanho dos diffs (lockfiles são excluídos automaticamente do diff enviado).
