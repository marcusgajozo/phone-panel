# Visão Geral — Backend (`phone-panel-backend`)

## Objetivo
Fornecer uma API REST enxuta e de baixíssimo consumo de memória (**~80–115 MB RSS**) para coletar telemetria em tempo real de um celular Android rodando Ubuntu/Docker (inicialmente o **Samsung Galaxy A10s `SM-A107M`**, `linux/arm64`) e servir estaticamente o frontend Angular SPA.

## Stack Tecnológica
- **Linguagem:** Java 25 LTS (`eclipse-temurin:25-jre-alpine`)
- **Framework:** Quarkus 3.40.2 (`quarkus-rest`, `quarkus-rest-jackson`, `quarkus-arc`)
- **Build & Testes:** Maven 3.9 + JUnit 5 + REST-Assured
- **Runtime JVM otimizado para celular:** `-XX:+UseSerialGC -Xms32m -Xmx128m`

## Endpoints Principais
| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/dashboard` | Snapshot consolidado: sistema, CPU em tempo real (total, por núcleo e histórico de 30s), RAM, bateria, armazenamento e containers Docker |
| `GET` | `/api/health` | Healthcheck leve (`{"status":"UP"}`) usado pelo Docker `HEALTHCHECK` |
| `GET` | `/` | Serve o bundle estático do Angular embutido em `META-INF/resources/` |

## Fontes de Dados no Host (volumes `:ro`)
- `/host/sys/battery` → `/sys/class/power_supply/battery` (nível, status/carregamento, temperatura, tensão, corrente, saúde)
- `/host/proc` → `/proc` (`stat` para CPU real, `meminfo`, `loadavg`, `uptime`, `sys/kernel/osrelease`)
- `/host/rootfs` → `/` (espaço total, usado e livre via `Files.getFileStore`)
- `/var/run/docker.sock` → Docker Engine API via Unix Domain Socket nativo do JDK 25
