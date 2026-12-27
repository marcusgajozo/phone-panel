# Visão Geral — Frontend (`phone-panel-frontend`)

## Objetivo
Interface web responsiva estilo *home lab dashboard* para visualização rápida e em tempo real das métricas do celular servidor (bateria + indicador `Carregando`, CPU em tempo real com sparkline e uso por núcleo, memória RAM, armazenamento e containers Docker com links diretos para portas publicadas).

## Stack Tecnológica
- **Framework:** Angular 21 LTS (`21.2.x`, standalone components, zoneless change detection + Signals)
- **Design System / Componentes:** Angular Material 21 LTS (`21.2.14`, Material 3 dark theme `cyan-orange`)
- **Estilização / Layout:** Tailwind CSS v4 (`4.3.5` via `@tailwindcss/postcss`)
- **Qualidade & Typecheck:**
  - `oxfmt` (`npm run format` / `npm run format:check`)
  - `oxlint` (`npm run lint`)
  - `tsgo` (`@typescript/native-preview`, TypeScript em Go — `npm run typecheck`)
- **Entrega em Produção:** bundle estático (~87 kB transferidos) copiado para `backend/src/main/resources/META-INF/resources/` e servido diretamente pelo Quarkus (sem servidor Node.js em runtime).
