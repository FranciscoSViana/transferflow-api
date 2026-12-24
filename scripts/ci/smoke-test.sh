#!/usr/bin/env bash

set -euo pipefail

export TZ=America/Sao_Paulo

IMAGE_NAME="${IMAGE_NAME:-transferflow-api:ci}"
CONTAINER_NAME="transferflow-api-ci-${GITHUB_RUN_ID:-$$}"
HOST_PORT="${HOST_PORT:-18080}"
BASE_URL="http://127.0.0.1:${HOST_PORT}"
REPORT_DIR="target/ci"

CONTAINER_CREATED=false
CHECKS=0

mkdir -p "$REPORT_DIR"

exec > >(tee "$REPORT_DIR/smoke-test.log") 2>&1

cleanup() {
    local exit_code=$?

    trap - EXIT

    if [[ "$CONTAINER_CREATED" == "true" ]]; then

        docker logs "$CONTAINER_NAME" \
            > "$REPORT_DIR/container.log" 2>&1 || true

        docker container inspect "$CONTAINER_NAME" \
            > "$REPORT_DIR/container-inspect.json" || true

        if ! docker container rm -f "$CONTAINER_NAME"; then
            echo "[ERRO] Falha ao remover container."
            exit_code=1
        fi
    fi

    echo ""
    echo "Verificações aprovadas: $CHECKS"

    if [[ "$exit_code" -eq 0 ]]; then
        echo "Homologação: APROVADA"
    else
        echo "Homologação: REPROVADA"
    fi

    exit "$exit_code"
}

trap cleanup EXIT

fail() {
    echo "[REPROVADO] $1"
    exit 1
}

approve() {
    CHECKS=$((CHECKS + 1))
    echo "[APROVADO] $1"
}

assert_equals() {
    local actual="$1"
    local expected="$2"
    local message="$3"

    if [[ "$actual" != "$expected" ]]; then
        fail "$message | Esperado: $expected | Obtido: $actual"
    fi

    approve "$message"
}

wait_healthy() {
    local health
    local running

    for attempt in $(seq 1 60); do

        running="$(docker inspect \
            --format '{{.State.Running}}' \
            "$CONTAINER_NAME")"

        if [[ "$running" != "true" ]]; then
            fail "Container encerrou inesperadamente."
        fi

        health="$(docker inspect \
            --format '{{.State.Health.Status}}' \
            "$CONTAINER_NAME")"

        echo "Health status: $health"

        if [[ "$health" == "healthy" ]]; then
            approve "Container healthy."
            return
        fi

        if [[ "$health" == "unhealthy" ]]; then
            fail "Container unhealthy."
        fi

        sleep 3
    done

    fail "Timeout aguardando inicialização."
}

request() {
    local method="$1"
    local path="$2"
    local expected_status="$3"
    local name="$4"

    shift 4

    local status

    status="$(curl \
        --silent \
        --show-error \
        --connect-timeout 5 \
        --max-time 20 \
        --request "$method" \
        --dump-header "$REPORT_DIR/${name}.headers" \
        --output "$REPORT_DIR/${name}.json" \
        --write-out '%{http_code}' \
        "$@" \
        "${BASE_URL}${path}")"

    assert_equals \
        "$status" \
        "$expected_status" \
        "$method $path"
}

assert_json() {
    local file="$1"
    local expression="$2"
    local message="$3"

    if ! jq -e "$expression" "$file" > /dev/null; then
        fail "$message"
    fi

    approve "$message"
}

echo "========================================"
echo "TRANSFERFLOW - BACKEND CI"
echo "========================================"

command -v docker > /dev/null
command -v curl > /dev/null
command -v jq > /dev/null

docker image inspect "$IMAGE_NAME" > /dev/null

approve "Imagem Docker disponível."

if docker container inspect "$CONTAINER_NAME" \
    > /dev/null 2>&1; then

    fail "Já existe um container com o nome reservado."
fi

echo ""
echo "1. INICIALIZAÇÃO"

docker run \
    --detach \
    --name "$CONTAINER_NAME" \
    --publish "127.0.0.1:${HOST_PORT}:8080" \
    --env SPRING_PROFILES_ACTIVE=docker \
    --env TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200 \
    --env TRANSFERFLOW_OPENAPI_ENABLED=true \
    --env TRANSFERFLOW_SWAGGER_ENABLED=true \
    --memory 768m \
    --cpus 2 \
    --pids-limit 256 \
    --read-only \
    --tmpfs /tmp:rw,nosuid,nodev,size=128m,mode=1777 \
    --cap-drop ALL \
    --security-opt no-new-privileges:true \
    --init \
    --stop-timeout 30 \
    --log-driver json-file \
    --log-opt max-size=10m \
    --log-opt max-file=3 \
    "$IMAGE_NAME"

CONTAINER_CREATED=true

wait_healthy

echo ""
echo "2. SEGURANÇA"

assert_equals \
    "$(docker exec "$CONTAINER_NAME" id -u)" \
    "10001" \
    "Usuário não root."

assert_equals \
    "$(docker inspect \
        --format '{{.HostConfig.ReadonlyRootfs}}' \
        "$CONTAINER_NAME")" \
    "true" \
    "Filesystem somente leitura."

assert_equals \
    "$(docker inspect \
        --format '{{.HostConfig.Privileged}}' \
        "$CONTAINER_NAME")" \
    "false" \
    "Modo privilegiado desabilitado."

assert_equals \
    "$(docker inspect \
        --format '{{json .HostConfig.CapDrop}}' \
        "$CONTAINER_NAME")" \
    '["ALL"]' \
    "Capacidades Linux removidas."

docker exec "$CONTAINER_NAME" \
    /bin/sh -c 'test -w /tmp && test ! -w /app'

approve "Permissões de escrita validadas."

echo ""
echo "3. ACTUATOR E OPENAPI"

request GET \
    "/actuator/health" \
    200 \
    health

assert_json \
    "$REPORT_DIR/health.json" \
    '.status == "UP"' \
    "Actuator Health UP."

request GET \
    "/actuator/info" \
    200 \
    info

request GET \
    "/v3/api-docs" \
    200 \
    openapi

assert_json \
    "$REPORT_DIR/openapi.json" \
    '.info.title == "TransferFlow API"' \
    "Contrato OpenAPI disponível."

assert_json \
    "$REPORT_DIR/openapi.json" \
    '.paths["/api/v1/transfers"].post != null' \
    "Endpoint de criação documentado."

assert_json \
    "$REPORT_DIR/openapi.json" \
    '.paths["/api/v1/transfers/simulation"].post != null' \
    "Endpoint de simulação documentado."

request GET \
    "/swagger-ui/index.html" \
    200 \
    swagger

echo ""
echo "4. BANCO H2"

request GET \
    "/api/v1/transfers" \
    200 \
    initial-statement

assert_json \
    "$REPORT_DIR/initial-statement.json" \
    'type == "array" and length == 0' \
    "Banco inicialmente vazio."

TODAY="$(date +%F)"
FUTURE_DATE="$(date -d "$TODAY + 51 days" +%F)"

echo ""
echo "5. SIMULAÇÃO FINANCEIRA"

SIMULATION_BODY="$(jq -n \
    --arg date "$TODAY" \
    '{
        transferAmount: 1000.00,
        transferDate: $date
    }')"

request POST \
    "/api/v1/transfers/simulation" \
    200 \
    simulation \
    --header "Content-Type: application/json" \
    --data "$SIMULATION_BODY"

assert_json \
    "$REPORT_DIR/simulation.json" \
    '.feeAmount == 28 and .totalAmount == 1028' \
    "Taxa e total calculados corretamente."

assert_json \
    "$REPORT_DIR/simulation.json" \
    '.daysInAdvance == 0' \
    "Antecedência correta."

request GET \
    "/api/v1/transfers" \
    200 \
    statement-after-simulation

assert_json \
    "$REPORT_DIR/statement-after-simulation.json" \
    'length == 0' \
    "Simulação não gera persistência."

echo ""
echo "6. CRIAÇÃO DE AGENDAMENTO"

TRANSFER_BODY="$(jq -n \
    --arg date "$TODAY" \
    '{
        sourceAccount: "0000000001",
        destinationAccount: "0000000002",
        transferAmount: 1000.00,
        transferDate: $date
    }')"

request POST \
    "/api/v1/transfers" \
    201 \
    transfer-created \
    --header "Content-Type: application/json" \
    --data "$TRANSFER_BODY"

assert_json \
    "$REPORT_DIR/transfer-created.json" \
    '.feeAmount == 28 and .totalAmount == 1028' \
    "Valores financeiros persistidos corretamente."

assert_json \
    "$REPORT_DIR/transfer-created.json" \
    '.sourceAccount == "0000000001"' \
    "Zeros iniciais preservados."

TRANSFER_ID="$(jq -er \
    '.id | select(type == "string" and length > 0)' \
    "$REPORT_DIR/transfer-created.json")"

if ! grep -qiE \
    "^Location: .*/api/v1/transfers/${TRANSFER_ID}" \
    "$REPORT_DIR/transfer-created.headers"; then

    fail "Header Location inválido."
fi

approve "Header Location correto."

echo ""
echo "7. CONSULTA E EXTRATO"

request GET \
    "/api/v1/transfers/${TRANSFER_ID}" \
    200 \
    transfer-found

assert_json \
    "$REPORT_DIR/transfer-found.json" \
    '.transferAmount == 1000 and .feeAmount == 28' \
    "Agendamento recuperado corretamente."

request GET \
    "/api/v1/transfers" \
    200 \
    statement

assert_json \
    "$REPORT_DIR/statement.json" \
    'length == 1' \
    "Extrato contém um agendamento."

echo ""
echo "8. REJEIÇÃO DE TAXA INAPLICÁVEL"

INVALID_BODY="$(jq -n \
    --arg date "$FUTURE_DATE" \
    '{
        sourceAccount: "0000000001",
        destinationAccount: "0000000002",
        transferAmount: 1000.00,
        transferDate: $date
    }')"

request POST \
    "/api/v1/transfers" \
    422 \
    invalid-fee \
    --header "Content-Type: application/json" \
    --data "$INVALID_BODY"

assert_json \
    "$REPORT_DIR/invalid-fee.json" \
    '.status == 422 and .code == "FEE_NOT_APPLICABLE"' \
    "Erro financeiro padronizado."

request GET \
    "/api/v1/transfers" \
    200 \
    statement-after-rejection

assert_json \
    "$REPORT_DIR/statement-after-rejection.json" \
    'length == 1' \
    "Rejeição não alterou o banco."

echo ""
echo "9. CORS"

request OPTIONS \
    "/api/v1/transfers" \
    200 \
    cors-allowed \
    --header "Origin: http://localhost:4200" \
    --header "Access-Control-Request-Method: POST" \
    --header "Access-Control-Request-Headers: content-type"

if ! grep -qi \
    '^Access-Control-Allow-Origin: http://localhost:4200' \
    "$REPORT_DIR/cors-allowed.headers"; then

    fail "Origem Angular não autorizada."
fi

approve "Origem Angular autorizada."

request OPTIONS \
    "/api/v1/transfers" \
    403 \
    cors-denied \
    --header "Origin: https://invalid.example" \
    --header "Access-Control-Request-Method: POST"

echo ""
echo "10. REINICIALIZAÇÃO"

docker restart \
    --timeout 30 \
    "$CONTAINER_NAME"

wait_healthy

request GET \
    "/api/v1/transfers" \
    200 \
    statement-after-restart

assert_json \
    "$REPORT_DIR/statement-after-restart.json" \
    'type == "array" and length == 0' \
    "Volatilidade do H2 confirmada."

request GET \
    "/api/v1/transfers/${TRANSFER_ID}" \
    404 \
    transfer-after-restart

assert_json \
    "$REPORT_DIR/transfer-after-restart.json" \
    '.status == 404 and .code == "TRANSFER_NOT_FOUND"' \
    "Agendamento anterior não existe após restart."

echo ""
echo "11. CONSUMO DE RECURSOS"

docker stats \
    --no-stream \
    --format '{{json .}}' \
    "$CONTAINER_NAME" \
    > "$REPORT_DIR/container-stats.json"

cat "$REPORT_DIR/container-stats.json"

echo ""
echo "Smoke tests concluídos com sucesso."
