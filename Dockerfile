# syntax=docker/dockerfile:1

# ==================================================
# TRANSFERFLOW API
# Estagio 1 - Compilacao e testes
# ==================================================

FROM eclipse-temurin:11-jdk-jammy AS build

WORKDIR /workspace

ENV MAVEN_USER_HOME=/root/.m2

COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

RUN chmod +x mvnw

RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -ntp dependency:go-offline

COPY src/ src/

RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -ntp clean verify

RUN test -s target/transferflow-api-0.0.1-SNAPSHOT.jar

# ==================================================
# Estagio 2 - Ambiente de execucao
# ==================================================

FROM eclipse-temurin:11-jre-jammy AS runtime

LABEL org.opencontainers.image.title="TransferFlow API" \
      org.opencontainers.image.description="API para agendamento de transferencias financeiras" \
      org.opencontainers.image.version="0.0.1-SNAPSHOT" \
      org.opencontainers.image.source="https://github.com/FranciscoSViana/transferflow-api"

ENV TZ=America/Sao_Paulo \
    LANG=C.UTF-8 \
    LC_ALL=C.UTF-8 \
    PORT=8080 \
    SPRING_PROFILES_ACTIVE=docker \
    JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Duser.timezone=America/Sao_Paulo -XX:MaxRAMPercentage=70.0 -XX:+ExitOnOutOfMemoryError"

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl tzdata \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --gid 10001 transferflow \
    && useradd \
        --uid 10001 \
        --gid 10001 \
        --no-create-home \
        --shell /usr/sbin/nologin \
        transferflow

WORKDIR /app

COPY --from=build \
    --chown=10001:10001 \
    /workspace/target/transferflow-api-0.0.1-SNAPSHOT.jar \
    /app/transferflow-api.jar

USER 10001:10001

EXPOSE 8080

HEALTHCHECK \
    --interval=15s \
    --timeout=5s \
    --start-period=60s \
    --retries=5 \
    CMD curl --fail --silent --show-error \
        "http://127.0.0.1:${PORT}/actuator/health" \
        || exit 1

STOPSIGNAL SIGTERM

ENTRYPOINT ["java", "-jar", "/app/transferflow-api.jar"]
