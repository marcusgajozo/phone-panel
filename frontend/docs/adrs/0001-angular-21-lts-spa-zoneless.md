# 0001. Adotar Angular 21 LTS como SPA zoneless (sem SSR) embutida no Quarkus

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
Inicialmente avaliamos usar Angular com SSR (Server-Side Rendering) para o painel. Contudo, o aplicativo roda em um celular com **1,7 GiB de RAM** servindo um dashboard privado na rede local (sem necessidade de SEO). Manter um processo Node.js para SSR consumiria ~100–200 MB extras de RAM e duplicaria a complexidade de deploy.

## Decisão
Usar **Angular 21 LTS (`21.2.x`)** compilado como **SPA estática** com `provideZonelessChangeDetection()` e **Signals**, copiando `dist/phone-panel/browser/` para `META-INF/resources/` do Quarkus durante o build do `Dockerfile`.

## Consequências
- **Positivas:**
  - Zero processo Node.js em runtime no celular (economia direta de ~150 MB de RAM).
  - Deploy unificado em 1 único container Docker sem necessidade de Nginx nem configuração de CORS em produção.
  - Bundle inicial enxuto (~87 kB transferidos) e renderização instantânea sem `zone.js`.
- **Negativas / Trade-offs:**
  - Não há renderização HTML no servidor (aceitável por ser um painel interno autenticado pela LAN, sem requisitos de indexação).
