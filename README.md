# Phone Panel — Dashboard Home Server (Quarkus + Java 25 LTS + Angular 21 LTS)

Monorepo leve feito sob medida para rodar no **Samsung Galaxy A10s (`linux/arm64`)** (ou qualquer servidor Linux/Android com Docker) exibindo em uma página inicial limpa:

- **Bateria em tempo real:** `%`, status (`Carregando` / `Na bateria`), temperatura (°C), voltagem (V), corrente (mA) e saúde
- **Armazenamento:** espaço livre, usado e total da partição `/data`
- **Memória RAM & Sistema:** uso de RAM, uptime, núcleos, arquitetura e versão do kernel
- **Containers Docker:** status (`running` / `exited`), imagem, ID curto, filtro rápido e **botões clicáveis para abrir portas publicadas** (como o Portainer na `:9000`)

---

## Stack (Últimas Versões LTS)

| Camada | Tecnologia | Versão |
|---|---|---|
| **Backend** | Java LTS + Quarkus | **Java 25 LTS** (`eclipse-temurin:25-jre-alpine`) + **Quarkus 3.40.2** |
| **Frontend** | Angular LTS + Angular Material + Tailwind 4 | **Angular 21 LTS (`21.2.x`)** + **Angular Material 21 LTS** (M3) + **Tailwind CSS 4** |
| **Qualidade / DX (Frontend)** | Oxc + TypeScript Go | **`oxlint`** (lint), **`oxfmt`** (formatação) e **`tsgo`** (`@typescript/native-preview`, TypeScript em Go) |
| **Docker API** | Unix Domain Socket nativo do JDK 25 | `SocketChannel.open(StandardProtocolFamily.UNIX)` (zero libs pesadas) |
| **CI/CD** | GitHub Actions → GHCR | Multi-arch **`linux/arm64` + `linux/amd64`** |

> **Consumo estimado no Galaxy A10s:** ~**75–110 MB de RAM** rodando em 1 único container (`-XX:+UseSerialGC -Xms32m -Xmx128m`), sem precisar de servidor Node.js rodando em produção.

---

## Estrutura do Monorepo

```text
phone-panel/
├── .github/workflows/
│   ├── build-and-publish.yml                # 3 Quality Gates (Front, Back API E2E, Playwright E2E) + Release GHCR
│   └── pr-ai-review.yml                     # Revisão automática de PR com IA via OpenCode Go
├── backend/                                 # API REST Java 25 + Quarkus (/api/dashboard, /api/health)
│   └── docs/                                # Visão geral, arquitetura, commits, branches, ADRs (Nygard) e Pendências
├── frontend/                                # SPA Angular 21 LTS + Material M3 + Tailwind 4
│   └── docs/                                # Visão geral, arquitetura, commits, branches, ADRs (Nygard) e Pendências
├── e2e/                                     # Testes Full-Stack E2E (Playwright Chromium <-> Angular + Quarkus)
├── deploy/docker-compose.yml                # Pronto para colar como Stack no Portainer do Galaxy A10s
└── Dockerfile                               # Multi-stage rápido (--platform=$BUILDPLATFORM nos builds)
```

## Documentação dos Projetos
- **Backend:** [backend/docs/README.md](backend/docs/README.md) (inclui [ADRs](backend/docs/adrs/README.md) e [Pendências](backend/docs/Pendências/README.md))
- **Frontend:** [frontend/docs/README.md](frontend/docs/README.md) (inclui [ADRs](frontend/docs/adrs/README.md) e [Pendências](frontend/docs/Pendências/README.md))

---

## Como Publicar via GitHub Actions (GHCR)

1. Crie um repositório no GitHub chamado `phone-panel` (ex.: `github.com/marcusgajozo/phone-panel`) e faça push:
   ```bash
   git remote add origin git@github.com:marcusgajozo/phone-panel.git
   git push -u origin main
   ```
2. O workflow `.github/workflows/build-and-publish.yml` vai rodar automaticamente:
   - Compila o **Angular 21 LTS**;
   - Embute o `dist/` no **Quarkus** e roda os testes com **Java 25 LTS**;
   - Gera e publica a imagem multi-arch em `ghcr.io/marcusgajozo/phone-panel:latest`.
3. *(Opcional)* Nas configurações do pacote no GitHub (**Packages → phone-panel → Package settings**), deixe a visibilidade como **Public** (ou faça `docker login ghcr.io` no celular se quiser manter privado).

---

## Deploy no Samsung Galaxy A10s (via Portainer ou SSH)

No **Portainer** (`http://192.168.100.134:9000` → **Stacks → Add stack**), cole o conteúdo de [`deploy/docker-compose.yml`](deploy/docker-compose.yml) e clique em **Deploy**.

Ou via SSH no celular:
```bash
mkdir -p /root/phone-panel && cd /root/phone-panel
# copie deploy/docker-compose.yml para cá e rode:
docker compose up -d
```

Depois basta abrir no navegador:
**`http://192.168.100.134:8080`**

---

## Desenvolvimento Local (no PC)

```bash
# Terminal 1 — Backend Quarkus em modo dev (porta 8080)
cd backend
mvn quarkus:dev

# Terminal 2 — Frontend Angular com proxy /api -> localhost:8080 (porta 4200)
cd frontend
npm ci
npm run check   # oxfmt --check + oxlint + tsgo (TypeScript em Go)
npm start
```
