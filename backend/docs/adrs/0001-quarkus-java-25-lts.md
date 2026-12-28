# 0001. Adotar Quarkus 3 com Java 25 LTS em modo JVM

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
O painel precisa rodar 24/7 em um **Samsung Galaxy A10s (`SM-A107M`)** com **1,7 GiB de RAM total** (~1,3 GiB livres em modo headless com Portainer ativo) e CPU ARM64 (`8x Cortex-A53`). Queríamos manter o ecossistema Java com build rápido no GitHub Actions para `linux/arm64` e `linux/amd64`.

Spring Boot (JVM) consome ~180–280 MB de RAM e exige ~6–12s de boot no Cortex-A53. Já a compilação GraalVM Native para `linux/arm64` exige emulação QEMU lenta ou runners dedicados.

## Decisão
Adotar **Quarkus 3.40.2** rodando sobre **Java 25 LTS (`eclipse-temurin:25-jre-alpine`)** em modo JVM (`fast-jar`), com flags de baixo consumo (`-XX:+UseSerialGC -Xms32m -Xmx128m`) e build multi-stage no `Dockerfile` executando o Maven em `$BUILDPLATFORM`.

## Consequências
- **Positivas:**
  - Consumo real medido no A10s de apenas **~105 MB de RAM** e startup em ~2s.
  - Build multi-arch (`arm64` + `amd64`) rápido no GitHub Actions sem emulação QEMU na etapa de compilação.
  - Uso dos recursos mais modernos da última LTS do Java (records, pattern matching, UnixDomainSocketAddress).
- **Negativas / Trade-offs:**
  - A imagem oficial `eclipse-temurin:25-jre-alpine` não suporta 32-bit `linux/arm/v7` (Moto E4 Plus). Para suportar `linux/arm/v7` mantendo Java 25 LTS na mesma imagem multi-arch, o `Dockerfile` usa um estágio `runtime-arm` baseado em `ubuntu:24.04` com `openjdk-25-jre-headless` (`armhf`), mantendo `eclipse-temurin:25-jre-alpine` para `arm64` e `amd64`.
