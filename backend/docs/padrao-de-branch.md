# Padrão de Branch — Backend

Adotamos **GitHub Flow** simplificado sobre o monorepo, com a branch `main` sempre estável e deployável (todo push na `main` dispara o CI/CD que publica no GHCR).

## Nomenclatura de Branches
```text
<tipo>/<escopo>-<descricao-curta-em-kebab-case>
```

Exemplos:
- `feat/backend-cpu-temperature`
- `fix/backend-battery-current-sign`
- `refactor/backend-docker-socket-parser`
- `docs/backend-adr-sse`
- `chore/backend-bump-quarkus`

## Regras de Fluxo
1. Crie a branch a partir da `main` atualizada (`git checkout -b feat/backend-...`).
2. Antes de abrir PR, valide localmente com `mvn -B test`.
3. O Pull Request só deve ser mergeado após o job `verify` do GitHub Actions passar (verde).
4. Prefira **Squash and Merge** ou commits limpos seguindo o [Padrão de Commit](padrao-de-commit.md).
5. Apague a branch remota após o merge.
