# 0003. Amostragem de CPU em tempo real via `/proc/stat` com histórico em memória

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
O usuário precisa visualizar o uso real de CPU do celular em tempo real (`%` total, por núcleo e tendência recente). O valor de `loadavg` em dispositivos Android MediaTek costuma ficar inflado por threads do kernel em estado uninterruptible (`D`), não refletindo o uso real de CPU. Além disso, calcular CPU real exige comparar duas leituras de `/proc/stat` separadas no tempo.

## Decisão
Criar `CpuMetricsService` com uma única thread daemon (`ScheduledExecutorService`) que lê `/host/proc/stat` a cada **1 segundo**, calcula o delta real de CPU total e por núcleo (`cpu0..cpuN`) e mantém um buffer circular em memória com os últimos **30 pontos** (`historyPercent`), sem adicionar extensões extras de agendamento nem banco de séries temporais.

## Consequências
- **Positivas:**
  - Leitura precisa em tempo real (total + 8 núcleos no A10s) sem bloquear requisições HTTP de `/api/dashboard`.
  - Custo de CPU/RAM praticamente zero (<0,5% CPU e poucos KB de memória para 30 doubles).
- **Negativas / Trade-offs:**
  - O histórico é volátil (fica apenas em memória e limita-se aos últimos 30 segundos; reinicia ao recriar o container).
