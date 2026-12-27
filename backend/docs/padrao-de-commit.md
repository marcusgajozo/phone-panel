# Padrão de Commit — Backend

Seguimos o padrão **Conventional Commits** (`<tipo>(<escopo>): <descrição curta no imperativo>`).

## Estrutura
```text
<tipo>(backend): <resumo objetivo em até 72 caracteres>

[corpo opcional explicando o "porquê" da mudança]
```

## Tipos Permitidos
| Tipo | Quando usar |
|---|---|
| `feat` | Nova métrica, endpoint ou funcionalidade visível na API |
| `fix` | Correção de bug de coleta, parsing, socket ou serialização |
| `perf` | Otimização de RAM, GC, CPU ou latência |
| `refactor` | Reestruturação interna sem alterar o contrato da API |
| `test` | Adição ou ajuste de testes JUnit/REST-Assured |
| `docs` | Documentação, ADRs e pendências |
| `build` | Alterações no `pom.xml`, dependências ou `Dockerfile` |
| `chore` | Manutenção geral que não afeta código de produção |

## Exemplos
- `feat(backend): add per-core CPU metrics from /proc/stat`
- `fix(backend): handle chunked transfer-encoding on docker unix socket`
- `docs(backend): add ADR-0003 for real-time CPU sampling`
