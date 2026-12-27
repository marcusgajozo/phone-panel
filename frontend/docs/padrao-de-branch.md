# Padrão de Branch — Frontend

Adotamos **GitHub Flow** simplificado sobre o monorepo, mantendo `main` sempre verde e pronta para publicação automática no GHCR.

## Nomenclatura de Branches
```text
<tipo>/<escopo>-<descricao-curta-em-kebab-case>
```

Exemplos:
- `feat/frontend-device-switcher`
- `fix/frontend-mobile-toolbar-overflow`
- `refactor/frontend-split-metric-cards`
- `docs/frontend-adr-material-tailwind`
- `chore/frontend-upgrade-oxlint`

## Regras de Fluxo
1. Crie a branch a partir da `main` atualizada (`git checkout -b feat/frontend-...`).
2. Rode `npm run format && npm run check && npm run build` antes do push.
3. Merge na `main` somente com o workflow `verify` do GitHub Actions aprovado.
4. Apague a branch remota após o merge.
