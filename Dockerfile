# Multi-stage Dockerfile otimizado para build multi-arch rápido (linux/arm64 + linux/amd64).
# Stages 1 e 2 rodam nativamente em $BUILDPLATFORM (sem lentidão de QEMU), pois tanto
# o bundle Angular quanto o bytecode Java 25 (Quarkus fast-jar) são independentes de CPU.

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
# Copia o build de produção do Angular para META-INF/resources (servido estaticamente pelo Quarkus)
COPY --from=frontend-build /src/frontend/dist/phone-panel/browser/ ./src/main/resources/META-INF/resources/
RUN mvn -B package -DskipTests

# === STAGE 3: Runtime mínimo Java 25 LTS (linux/arm64 e linux/amd64) ===
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=backend-build /src/backend/target/quarkus-app/lib/ /app/lib/
COPY --from=backend-build /src/backend/target/quarkus-app/*.jar /app/
COPY --from=backend-build /src/backend/target/quarkus-app/app/ /app/app/
COPY --from=backend-build /src/backend/target/quarkus-app/quarkus/ /app/quarkus/

EXPOSE 8080

# JVM afinada para baixo consumo de RAM em celular (~75-100 MB)
ENV JAVA_OPTS="-XX:+UseSerialGC -Xms32m -Xmx128m -Djava.net.preferIPv4Stack=true"

HEALTHCHECK --interval=30s --timeout=5s --start-period=15s --retries=3 \
  CMD wget -qO- http://127.0.0.1:8080/api/health >/dev/null 2>&1 || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/quarkus-run.jar"]
