# 0002. Combinar Angular Material 21 (M3) com Tailwind CSS v4

**Data:** 2026-12-27  
**Status:** Aceito

## Contexto
Precisávamos de componentes de UI consistentes, acessíveis e prontos para uso (toolbar, cards, barras de progresso, chips, spinner, botões com ícones e toggle group), mas com agilidade para montar grids responsivos e ajustes finos de espaçamento e cores sem manter centenas de linhas de CSS manual.

## Decisão
Adotar **Angular Material 21 LTS (`21.2.14`)** com tema Material 3 escuro (`@angular/material/prebuilt-themes/cyan-orange.css`) para componentes interativos e semânticos, combinado com **Tailwind CSS v4 (`@tailwindcss/postcss`)** para layout, espaçamento e utilitários.

## Consequências
- **Positivas:**
  - UI limpa, acessível e responsiva sem arquivo `app.component.css` manual.
  - Componentes padronizados do ecossistema oficial Angular com tema escuro nativo.
- **Negativas / Trade-offs:**
  - Pequeno acréscimo no bundle inicial (~40 kB gzipped extras vs CSS puro) e necessidade pontual de prefixo `!` em classes Tailwind ao sobrescrever tokens de superfície do Material.
