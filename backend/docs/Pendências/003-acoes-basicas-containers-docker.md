# Pendência 003 — Ações Básicas nos Containers Docker (`start` / `stop` / `restart`)

- **Referência no código:** `backend/src/main/java/com/panel/service/DockerSocketService.java`
- **Status:** Aberta (efêmera)

## Contexto
Por segurança, o painel monta `/var/run/docker.sock` em modo somente leitura (`:ro`) e não exige autenticação. Para reiniciar ou parar containers hoje usamos o Portainer (`:9000`).

## Ideia Inicial
- Avaliar se vale adicionar botões rápidos de `restart` / `stop` / `start` diretamente no painel.
- **Pré-requisito de segurança:** se for habilitado, será necessário trocar o volume do socket para leitura/escrita e adicionar proteção (ex.: token/PIN ou Basic Auth) — isso deverá gerar um ADR antes de ir para produção.

## Critério de Encerramento
Remover este arquivo e o `// TODO:` caso decidamos manter o painel 100% read-only ou ao implementar com autenticação.
