# Padrão de Commit — Frontend

Seguimos o padrão **Conventional Commits** (`<tipo>(<escopo>): <descrição curta no imperativo>`).

## Estrutura
```text
<tipo>(frontend): <resumo objetivo em até 72 caracteres>

[corpo opcional explicando o "porquê" da mudança]
```

## Tipos Permitidos
| Tipo | Quando usar |
|---|---|
| `feat` | Novo card, gráfico, filtro ou funcionalidade visual |
| `fix` | Correção de bug de UI, estado, responsividade ou integração HTTP |
| `style` | Ajustes visuais/Tailwind ou formatação `oxfmt` sem mudança de lógica |
| `refactor` | Quebra em componentes standalone ou simplificação interna |
| `perf` | Redução de bundle, otimização de renderização/Signals |
| `docs` | Documentação, ADRs e pendências |
| `build` | Dependências (`package.json`), `angular.json`, `.postcssrc.json` ou CI |
| `chore` | Atualização de lint/config (`oxlint`, `oxfmt`, `tsgo`) |

## Exemplos
- `feat(frontend): add real-time CPU sparkline and per-core bars`
- `fix(frontend): show Charging badge when battery status is Full on USB`
- `docs(frontend): add ADR-0002 for Angular Material M3 and Tailwind v4`
