# Padrão de Arquitetura — Backend

## Estilo Arquitetural
Arquitetura **em camadas leves (Layered / Hexagonal simplificada)** orientada a CDI (`@ApplicationScoped`), sem banco de dados nem estado persistente, focada em **baixo footprint de RAM** e **zero dependências externas desnecessárias**.

```text
src/main/java/com/panel/
├── api/        # Camada de entrada HTTP (JAX-RS / Quarkus REST) — apenas orquestração e serialização
├── service/    # Regras de coleta/leitura de telemetria (Battery, CpuMetrics, System, Storage, DockerSocket)
└── model/      # DTOs imutáveis modelados com Java Records (DashboardModels)
```

## Princípios Obrigatórios
1. **Imutabilidade nos contratos:** todos os DTOs retornados pela API devem ser `record` em `com.panel.model`.
2. **Degradação graciosa (fail-safe):** se um recurso do host não existir (ex.: bateria ausente ao rodar no PC ou `docker.sock` não montado), o serviço retorna `available: false` em vez de lançar `500 Internal Server Error`.
3. **Somente leitura por padrão:** nenhuma rota pode alterar estado do host ou de containers sem decisão explícita documentada em ADR.
4. **Mínimo de extensões Quarkus:** evitar adicionar extensões pesadas (ORM, Hibernate, clientes HTTP extras) para manter o consumo abaixo de ~130 MB no celular.
5. **Fallback local para desenvolvimento:** todo caminho configurável (`panel.*-path`) tenta primeiro o mount `/host/...` e cai automaticamente para `/sys`, `/proc` ou `/` quando executado fora do Docker.
