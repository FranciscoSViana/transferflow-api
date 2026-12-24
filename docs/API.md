# Contratos REST — TransferFlow API

## 1. Informações gerais

Base URL local:

`http://localhost:8080`

Versão:

`/api/v1`

Formato das requisições:

`application/json`

Formato das respostas de sucesso:

`application/json`

Formato dos erros estruturados:

`application/problem+json`

As datas utilizam o padrão ISO 8601: yyyy-MM-dd.

Os exemplos de datas são ilustrativos. Para executar
as requisições, utilize datas válidas considerando
o dia atual no fuso America/Sao_Paulo.

## 2. Criar agendamento

### Endpoint

`POST /api/v1/transfers`

### Request

```json
{
  "sourceAccount": "0001234567",
  "destinationAccount": "9876543210",
  "transferAmount": 1000.00,
  "transferDate": "2026-12-24"
}
```

### Campos

| Campo | Tipo | Obrigatório | Regra |
|---|---|---|---|
| sourceAccount | string | Sim | 10 dígitos |
| destinationAccount | string | Sim | 10 dígitos |
| transferAmount | number | Sim | Positivo, até 2 casas decimais |
| transferDate | string | Sim | Data ISO válida |

As contas devem ser diferentes.

Os campos id, feeAmount, totalAmount e scheduleDate
são controlados exclusivamente pelo backend.

### Response

HTTP 201 Created

Header:

```http
Location: http://localhost:8080/api/v1/transfers/550e8400-e29b-41d4-a716-446655440000
```

Body:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "sourceAccount": "0001234567",
  "destinationAccount": "9876543210",
  "transferAmount": 1000.00,
  "feeAmount": 28.00,
  "totalAmount": 1028.00,
  "transferDate": "2026-12-24",
  "scheduleDate": "2026-12-24"
}
```

## 3. Consultar extrato

### Endpoint

`GET /api/v1/transfers`

### Response

HTTP 200 OK

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "sourceAccount": "0001234567",
    "destinationAccount": "9876543210",
    "transferAmount": 1000.00,
    "feeAmount": 28.00,
    "totalAmount": 1028.00,
    "transferDate": "2026-12-24",
    "scheduleDate": "2026-12-24"
  }
]
```

Quando não existirem registros:

```json
[]
```

O extrato é ordenado pela data de agendamento
decrescente, com UUID como critério de desempate.

O UUID fornece ordenação determinística, mas não
representa ordem cronológica dentro do mesmo dia.

## 4. Consultar agendamento

### Endpoint

`GET /api/v1/transfers/{id}`

O parâmetro id deve possuir formato UUID válido.

### Response

HTTP 200 OK

O corpo possui a mesma estrutura da resposta de
criação do agendamento.

Um UUID válido que não corresponda a um registro
retorna HTTP 404.

Um identificador com formato inválido retorna
HTTP 400.

## 5. Simular taxa

### Endpoint

`POST /api/v1/transfers/simulation`

### Request

```json
{
  "transferAmount": 1000.00,
  "transferDate": "2026-12-24"
}
```

### Response

HTTP 200 OK

```json
{
  "transferAmount": 1000.00,
  "feeAmount": 28.00,
  "totalAmount": 1028.00,
  "fixedFee": 3.00,
  "percentageRate": 0.025,
  "daysInAdvance": 0,
  "transferDate": "2026-12-24",
  "scheduleDate": "2026-12-24"
}
```

percentageRate representa uma fração decimal.

Exemplos:

- 0.025 corresponde a 2,5%.
- 0.082 corresponde a 8,2%.
- 0.017 corresponde a 1,7%.

A simulação não cria agendamentos.

O valor definitivo da taxa é calculado novamente
durante a criação do agendamento.

## 6. Contrato de erro

Exemplo de resposta para ausência de taxa aplicável:

HTTP 422 Unprocessable Entity

```json
{
  "type": "urn:transferflow:error:fee-not-applicable",
  "title": "Taxa não aplicável",
  "status": 422,
  "detail": "Não existe taxa aplicável para o prazo de 51 dias.",
  "instance": "/api/v1/transfers",
  "code": "FEE_NOT_APPLICABLE"
}
```

### Campos

| Campo | Descrição |
|---|---|
| type | Identificador do tipo de erro |
| title | Título do erro |
| status | Código HTTP |
| detail | Descrição da ocorrência |
| instance | Caminho da requisição |
| code | Código utilizado pelo consumidor |
| errors | Erros de campos, quando aplicável |

Cada elemento de errors possui os campos field
e message.

O frontend deve utilizar code e errors para
identificar os erros, evitando depender da
comparação textual das mensagens.

## 7. Códigos HTTP

| HTTP | Código ou comportamento |
|---|---|
| 200 | Operação concluída |
| 201 | Agendamento criado |
| 400 | VALIDATION_ERROR |
| 400 | INVALID_TRANSFER |
| 400 | INVALID_REQUEST_BODY |
| 400 | INVALID_PARAMETER |
| 403 | Requisição CORS rejeitada |
| 404 | TRANSFER_NOT_FOUND |
| 404 | RESOURCE_NOT_FOUND |
| 405 | METHOD_NOT_ALLOWED |
| 406 | Representação não aceitável |
| 415 | UNSUPPORTED_MEDIA_TYPE |
| 422 | FEE_NOT_APPLICABLE |
| 500 | Erro interno do servidor |

Respostas 406 podem não possuir corpo quando
o formato solicitado pelo consumidor é incompatível.

A rejeição CORS é tratada pela infraestrutura web.

O header Allow é preservado nas respostas 405.

O header Accept é preservado nas respostas 415.

## 8. CORS

Origem local autorizada:

`http://localhost:4200`

Métodos permitidos:

- GET
- POST
- OPTIONS

Headers de entrada autorizados:

- Content-Type
- Accept

Header exposto:

- Location

Credenciais CORS não são habilitadas.

A configuração pode ser alterada pela variável:

`TRANSFERFLOW_CORS_ALLOWED_ORIGINS`

CORS não substitui autenticação ou autorização.

## 9. Documentação interativa

Swagger:

`http://localhost:8080/swagger-ui.html`

OpenAPI:

`http://localhost:8080/v3/api-docs`

A documentação interativa está habilitada no
profile local.

## 10. Considerações para o frontend

O backend é a fonte definitiva das regras financeiras.

O frontend não deve enviar taxas calculadas
como parte do cadastro.

Números de conta devem permanecer como strings,
preservando zeros à esquerda.

Valores monetários não devem ser submetidos a
cálculos imprecisos de ponto flutuante.

A integração deve considerar a diferença entre
a precisão decimal do BigDecimal e a representação
numérica padrão do JavaScript.

A estratégia de precisão monetária do frontend
será validada durante sua implementação.