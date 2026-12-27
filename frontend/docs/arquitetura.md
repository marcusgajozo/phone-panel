# Padrão de Arquitetura — Frontend

## Estilo Arquitetural
Arquitetura **Angular 21 moderna (Standalone + Zoneless + Signals)**, priorizando simplicidade, zero `NgModule`, reatividade granular via `signal()` / `computed()` e separação clara entre modelos de contrato, acesso HTTP e apresentação.

```text
src/app/
├── models/       # Interfaces TypeScript espelhando exatamente os DTOs Java (DashboardModels)
├── services/     # Comunicação HTTP com o backend (/api/*) via HttpClient + inject()
├── components/   # (Expansão futura) Componentes standalone reutilizáveis por domínio (battery, cpu, docker)
└── app.component.{ts,html}  # Shell principal da home + estado reativo com Signals
```

## Princípios Obrigatórios
1. **Standalone & Zoneless:** sempre usar `standalone: true` e `provideZonelessChangeDetection()` (sem `zone.js`), mantendo estado em `signal()` e derivações em `computed()`.
2. **Control Flow nativo:** usar `@if`, `@for` (com `track`) e `@else` em vez de `*ngIf` / `*ngFor`.
3. **Material para semântica + Tailwind para layout:** usar componentes do **Angular Material M3** (`mat-toolbar`, `mat-card`, `mat-progress-bar`, `mat-button-toggle`, `mat-chip`, `mat-icon`) e classes utilitárias do **Tailwind CSS v4** para grid, espaçamento e responsividade — evitando arquivos `.css` gigantes por componente.
4. **Qualidade automatizada obrigatória:** todo código deve passar por `npm run check` (`oxfmt --check && oxlint && tsgo --noEmit`) e `npm run build` antes de mergear.
