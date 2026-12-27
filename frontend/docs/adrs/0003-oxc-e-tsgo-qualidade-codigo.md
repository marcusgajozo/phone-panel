# 0003. Adotar `oxfmt`, `oxlint` e `tsgo` (TypeScript em Go) para qualidade e CI

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
Queríamos feedback quase instantâneo de formatação, linting e checagem de tipos tanto localmente quanto no GitHub Actions, usando a nova geração de ferramentas nativas em Rust/Go.

## Decisão
Configurar no `frontend/package.json` e no workflow `build-and-publish.yml`:
- **`oxfmt`** para formatação (`npm run format` / `npm run format:check`);
- **`oxlint`** com plugins `typescript`, `unicorn` e `oxc` (`.oxlintrc.json`) para linting (`npm run lint`);
- **`tsgo`** (`@typescript/native-preview`, compilador TypeScript portado para Go) para checagem de tipos (`npm run typecheck`);
- Manter o pacote `typescript` apenas como `devDependency` exigida internamente pelo `@angular/compiler-cli` durante o `ng build`.

## Consequências
- **Positivas:**
  - `oxfmt` e `oxlint` executam em **<10 ms**; `tsgo` verifica tipos em fração de segundo, acelerando o CI e o fluxo local.
  - Configuração mínima (sem dezenas de plugins ESLint/Prettier conflitando entre si).
- **Negativas / Trade-offs:**
  - `@typescript/native-preview` ainda está em preview (`7.0.0-dev`); caso alguma sintaxe nova dê divergência pontual, o `ng build` continua validando a compilação final com o `typescript` estável.
  - `oxlint` não executa regras específicas de templates HTML do Angular (como `angular-eslint`).
