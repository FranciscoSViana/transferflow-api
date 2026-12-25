
#!/usr/bin/env bash

set -euo pipefail

export TZ=America/Sao_Paulo

IMAGE_NAME="${IMAGE_NAME:-transferflow-api:ci}"
CONTAINER_NAME="transferflow-cors-ci-${GITHUB_RUN_ID:-$$}"
HOST_PORT="${CORS_HOST_PORT:-18081}"
BASE_URL="http://127.0.0.1:${HOST_PORT}"
REPORT_DIR="target/ci/cors"

CONTAINER_CREATED=false
CHECKS=0

mkdir -p "$REPORT_DIR"

exec > >(tee "$REPORT_DIR/regression.log") 2>&1

cleanup() {
    local exit_code=$?

    trap - EXIT

    if [[ "$CONTAINER_CREATED" == "true" ]]; then

        docker logs "$CONTAINER_NAME" \
            > "$REPORT_DIR/container.log" 2>&1 || true

        if ! docker container rm -f "$CONTAINER_NAME"; then
            exit_code=1
        fi
    fi

    echo "Verificacoes aprovadas: $CHECKS"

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

request() {
    local name="$1"
    local expected="$2"

    shift 2

    local status

    status="$(curl \
        --silent \
        --show-error \
        --connect-timeout 5 \
        --max-time 20 \
        --dump-header "$REPORT_DIR/${name}.headers" \
        --output "$REPORT_DIR/${name}.json" \
        --write-out '%{http_code}' \
        "$@")"

    [[ "$status" == "$expected" ]] || \
        fail "$name: esperado $expected, recebido $status"

    approve "$name: HTTP $status"
}

assert_origin() {
    local name="$1"
    local origin="$2"

    local actual

    actual="$(awk '
        tolower($1) == "access-control-allow-origin:" {
            sub(/\r$/, "", $2)
            print $2
        }
    ' "$REPORT_DIR/${name}.headers")"

    [[ "$actual" == "$origin" ]] || \
        fail "Origem CORS incorreta: $actual"

    approve "Origem autorizada: $origin"
}

assert_no_origin() {
    local name="$1"

    if grep -qi \
        '^Access-Control-Allow-Origin:' \
        "$REPORT_DIR/${name}.headers"; then

        fail "Origem indevidamente autorizada: $name"
    fi

    approve "Origem rejeitada: $name"
}

echo "========================================"
echo "TRANSFERFLOW - REGRESSAO CORS"
echo "========================================"

command -v docker > /dev/null
command -v curl > /dev/null
command -v jq > /dev/null

if docker container inspect "$CONTAINER_NAME" \
    > /dev/null 2>&1; then

    fail "Container de teste ja existente."
fi

docker run \
    --detach \
    --name "$CONTAINER_NAME" \
    --publish "127.0.0.1:${HOST_PORT}:8080" \
    --env SPRING_PROFILES_ACTIVE=docker \
    --env TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:4201 \
    --env TRANSFERFLOW_OPENAPI_ENABLED=false \
    --env TRANSFERFLOW_SWAGGER_ENABLED=false \
    --memory 768m \
    --cpus 2 \
    --pids-limit 256 \
    --read-only \
    --tmpfs /tmp:rw,nosuid,nodev,size=128m,mode=1777 \
    --cap-drop ALL \
    --security-opt no-new-privileges:true \
    --init \
    "$IMAGE_NAME"

CONTAINER_CREATED=true

healthy=false

for attempt in $(seq 1 60); do

    status="$(docker inspect \
        --format '{{.State.Health.Status}}' \
        "$CONTAINER_NAME")"

    if [[ "$status" == "healthy" ]]; then
        healthy=true
        break
    fi

    if [[ "$status" == "unhealthy" ]]; then
        fail "Container unhealthy."
    fi

    sleep 3
done

[[ "$healthy" == "true" ]] || \
    fail "Timeout de inicializacao."

approve "Container isolado saudavel."

TODAY="$(date +%F)"

SIMULATION_BODY="$(jq -n \
    --arg date "$TODAY" \
    '{
        transferAmount: 1000.00,
        transferDate: $date
    }')"

echo ""
echo "1. ORIGENS AUTORIZADAS"

for port in 4200 4201; do

    origin="http://localhost:${port}"

    request "preflight-${port}" 200 \
        --request OPTIONS \
        --header "Origin: $origin" \
        --header "Access-Control-Request-Method: POST" \
        --header "Access-Control-Request-Headers: content-type" \
        "$BASE_URL/api/v1/transfers/simulation"

    assert_origin "preflight-${port}" "$origin"

    request "simulation-${port}" 200 \
        --request POST \
        --header "Origin: $origin" \
        --header "Content-Type: application/json" \
        --data "$SIMULATION_BODY" \
        "$BASE_URL/api/v1/transfers/simulation"

    assert_origin "simulation-${port}" "$origin"

    jq -e \
        '.feeAmount == 28 and .totalAmount == 1028' \
        "$REPORT_DIR/simulation-${port}.json" \
        > /dev/null || fail "Resultado financeiro incorreto."

    approve "Resultado financeiro correto: porta $port"

done

echo ""
echo "2. ORIGENS NAO AUTORIZADAS"

origins=(
    "http://localhost:9999"
    "https://invalid.example"
    "http://localhost:4201.example"
    "null"
)

index=0

for origin in "${origins[@]}"; do

    index=$((index + 1))

    request "denied-preflight-${index}" 403 \
        --request OPTIONS \
        --header "Origin: $origin" \
        --header "Access-Control-Request-Method: POST" \
        --header "Access-Control-Request-Headers: content-type" \
        "$BASE_URL/api/v1/transfers/simulation"

    assert_no_origin "denied-preflight-${index}"

    request "denied-post-${index}" 403 \
        --request POST \
        --header "Origin: $origin" \
        --header "Content-Type: application/json" \
        --data "$SIMULATION_BODY" \
        "$BASE_URL/api/v1/transfers/simulation"

    assert_no_origin "denied-post-${index}"

done

echo ""
echo "3. INTEGRIDADE DO BANCO"

request statement 200 \
    --request GET \
    "$BASE_URL/api/v1/transfers"

jq -e \
    'type == "array" and length == 0' \
    "$REPORT_DIR/statement.json" \
    > /dev/null || fail "Simulacoes alteraram o banco."

approve "Banco de teste permanece vazio."

echo ""
echo "Regressao CORS aprovada."
