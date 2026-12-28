# Multi-stage Dockerfile multi-arch (linux/arm64, linux/amd64 e linux/arm/v7).
# Stages 1 e 2 rodam nativamente em $BUILDPLATFORM (sem lentidão de QEMU), pois tanto
# o bundle Angular quanto o bytecode Java 25 (Quarkus fast-jar) são independentes de CPU.
# Stage 3 escolhe automaticamente o runtime Java 25 LTS ideal por arquitetura:
# - arm64 / amd64 -> eclipse-temurin:25-jre-alpine (Galaxy A10s e PCs)
# - arm/v7 (32-bit) -> ubuntu:24.04 + openjdk-25-jre-headless (Motorola Moto E4 Plus)

# === STAGE 1: Build Frontend Angular 21 LTS ===
FROM --platform=$BUILDPLATFORM node:22-alpine AS frontend-build
WORKDIR /src/frontend
COPY frontend/package*.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# === STAGE 2: Build Backend Quarkus 3 + Java 25 LTS (com Angular embutido) ===
FROM --platform=$BUILDPLATFORM maven:3.9-eclipse-temurin-25-alpine AS backend-build
WORKDIR /src/backend
COPY backend/pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY backend/src ./src
COPY --from=frontend-build /src/frontend/dist/phone-panel/browser/ ./src/main/resources/META-INF/resources/
RUN mvn -B package -DskipTests

# === STAGE 3: Runtime Java 25 LTS por arquitetura ===
FROM eclipse-temurin:25-jre-alpine AS runtime-amd64
FROM eclipse-temurin:25-jre-alpine AS runtime-arm64

FROM ubuntu:24.04 AS runtime-arm
RUN apt-get update && \
    DEBIAN_FRONTEND=noninteractive apt-get install -y --no-install-recommends \
      openjdk-25-jre-headless ca-certificates wget && \
    rm -rf /var/lib/apt/lists/*

FROM runtime-${TARGETARCH} AS final
WORKDIR /app

COPY --from=backend-build /src/backend/target/quarkus-app/lib/ /app/lib/
COPY --from=backend-build /src/backend/target/quarkus-app/*.jar /app/
COPY --from=backend-build /src/backend/target/quarkus-app/app/ /app/app/
COPY --from=backend-build /src/backend/target/quarkus-app/quarkus/ /app/quarkus/

EXPOSE 8080

# JVM afinada para baixo consumo de RAM em celular (~80-115 MB)
ENV JAVA_OPTS="-XX:+UseSerialGC -Xms32m -Xmx128m -Djava.net.preferIPv4Stack=true"

HEALTHCHECK --interval=30s --timeout=5s --start-period=20s --retries=3 \
  CMD wget -qO- http://127.0.0.1:8080/api/health >/dev/null 2>&1 || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/quarkus-run.jar"]
