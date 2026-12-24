# Arquitetura do TransferFlow API

## 1. Visão geral

O TransferFlow API é uma aplicação de agendamento de
transferências financeiras.

Foi adotada uma arquitetura hexagonal, também conhecida
como Ports and Adapters, em um monólito modular.

O objetivo é manter as regras financeiras independentes
dos mecanismos de entrada, persistência e frameworks.

## 2. Visão arquitetural

```mermaid
flowchart TB
    CLIENT[Cliente HTTP / Angular]
    CONTROLLER[REST Controller]
    MAPPER[REST Mapper]
    INPUT[Input Ports]
    USECASE[Use Cases]
    DOMAIN[Domain]
    OUTPUT[Output Ports]
    ADAPTER[Persistence Adapter]
    JPA[JPA Repository]
    DB[(H2 Database)]

    CLIENT --> CONTROLLER
    CONTROLLER --> MAPPER
    CONTROLLER --> INPUT
    INPUT --> USECASE
    USECASE --> DOMAIN
    USECASE --> OUTPUT
    ADAPTER -. implementa .-> OUTPUT
    ADAPTER --> JPA
    JPA --> DB
```

## 3. Organização dos pacotes

```text
com.transferflowapi
├── TransferflowApiApplication
├── transfer
│   ├── domain
│   │   ├── exception
│   │   ├── model
│   │   ├── rule
│   │   ├── service
│   │   └── valueobject
│   ├── application
│   │   ├── command
│   │   ├── exception
│   │   ├── port
│   │   │   ├── input
│   │   │   └── output
│   │   ├── result
│   │   └── usecase
│   └── infrastructure
│       ├── configuration
│       └── adapter
│           ├── input
│           │   └── rest
│           │       ├── controller
│           │       ├── mapper
│           │       ├── request
│           │       └── response
│           └── output
│               └── persistence
│                   ├── entity
│                   ├── mapper
│                   └── repository
└── shared
    ├── configuration
    └── exception
```

## 4. Camada de domínio

Contém os conceitos e regras financeiras fundamentais.

| Classe | Responsabilidade |
|---|---|
| TransferSchedule | Representar o agendamento |
| AccountNumber | Validar e representar uma conta |
| TransferAmount | Validar e representar valores |
| TransferFeeRule | Representar as faixas de cobrança |
| TransferFeeCalculator | Calcular taxas financeiras |
| InvalidTransferException | Representar violações de negócio |
| FeeNotApplicableException | Representar ausência de taxa |

O domínio não depende de Spring, JPA, HTTP ou H2.

Os valores monetários são representados por BigDecimal.

As datas de negócio são representadas por LocalDate.

O agendamento é identificado por UUID.

## 5. Camada de aplicação

Orquestra os casos de uso por meio de portas de entrada
e saída.

### Casos de uso

| Caso de uso | Responsabilidade |
|---|---|
| CreateTransferUseCase | Criar agendamento |
| ListTransfersUseCase | Consultar extrato |
| FindTransferUseCase | Consultar agendamento por UUID |
| SimulateTransferFeeUseCase | Simular taxa |

### Portas de entrada

- CreateTransferInputPort
- ListTransfersInputPort
- FindTransferInputPort
- SimulateTransferFeeInputPort

### Porta de saída

TransferRepository abstrai as operações de persistência.

A aplicação não conhece a implementação JPA utilizada
pela infraestrutura.

## 6. Infraestrutura

A infraestrutura contém os detalhes tecnológicos.

### Adaptador REST

Responsável por:

- Receber requisições HTTP.
- Validar os contratos de entrada.
- Converter requests em commands.
- Executar os casos de uso.
- Converter results em responses.
- Retornar códigos HTTP apropriados.

### Adaptador de persistência

Responsável por:

- Converter objetos de domínio em entidades JPA.
- Persistir agendamentos.
- Recuperar registros.
- Restaurar objetos de domínio.
- Controlar transações de persistência.

A entidade JPA não é exposta diretamente pelo controller.

## 7. Fluxo de criação

```mermaid
sequenceDiagram
    participant C as Cliente
    participant R as TransferController
    participant U as CreateTransferUseCase
    participant D as Domain
    participant P as TransferPersistenceAdapter
    participant H as H2

    C->>R: POST /api/v1/transfers
    R->>R: Validar request
    R->>U: CreateTransferCommand
    U->>D: Criar agendamento e calcular taxa
    D-->>U: TransferSchedule
    U->>P: save(TransferSchedule)
    P->>H: INSERT
    H-->>P: Registro persistido
    P-->>U: TransferSchedule
    U-->>R: TransferResult
    R-->>C: HTTP 201 + Location
```

## 8. Fluxo de simulação

```mermaid
sequenceDiagram
    participant C as Cliente
    participant R as TransferController
    participant U as SimulateTransferFeeUseCase
    participant D as TransferFeeCalculator

    C->>R: POST /api/v1/transfers/simulation
    R->>U: SimulateTransferFeeCommand
    U->>D: Calcular taxa
    D-->>U: Valor calculado
    U-->>R: TransferFeeSimulationResult
    R-->>C: HTTP 200
```

A simulação não utiliza o repositório e não produz
registros no banco de dados.

## 9. Persistência

O banco utilizado é H2 em memória.

### Tabela transfer_schedules

| Coluna | Tipo lógico |
|---|---|
| id | VARCHAR(36) |
| source_account | VARCHAR(10) |
| destination_account | VARCHAR(10) |
| transfer_amount | DECIMAL(19,2) |
| fee_amount | DECIMAL(19,2) |
| transfer_date | DATE |
| schedule_date | DATE |

O identificador UUID é armazenado em representação
textual para garantir a recuperação consistente pelo
Hibernate e pelo H2.

Existe um índice sobre schedule_date.

O valor total é derivado da soma entre transfer_amount
e fee_amount.

A taxa histórica é armazenada e não é recalculada
durante as consultas.

## 10. Tratamento de exceções

O tratamento HTTP é centralizado em GlobalExceptionHandler.

Os erros de negócio e validação são convertidos em
respostas estruturadas, utilizando Problem Details
nos cenários aplicáveis.

O contrato de erro não expõe stack traces nem valores
rejeitados dos campos de entrada.

## 11. Controle temporal

O relógio da aplicação é fornecido por java.time.Clock.

O fuso horário de negócio é America/Sao_Paulo.

A injeção do relógio permite testes determinísticos,
sem dependência da data de execução.

## 12. Limites arquiteturais

Não foram introduzidos microsserviços, mensageria,
cache distribuído ou infraestrutura externa.

Esses componentes aumentariam a complexidade sem
benefício proporcional ao escopo do desafio.

A aplicação não é uma plataforma bancária de produção.