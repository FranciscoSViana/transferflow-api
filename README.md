# TransferFlow API

![Java](https://img.shields.io/badge/Java-11-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.9.11-blue)
![Database](https://img.shields.io/badge/Database-H2-blue)
![Architecture](https://img.shields.io/badge/Architecture-Hexagonal-purple)
![Tests](https://img.shields.io/badge/Tests-93%20passed-brightgreen)
![Domain Coverage](https://img.shields.io/badge/Domain%20Coverage-100%25-brightgreen)
![Status](https://img.shields.io/badge/Status-Em%20desenvolvimento-yellow)

API REST para agendamento de transferências financeiras,
desenvolvida como parte de uma avaliação técnica Java.

O projeto aplica princípios de engenharia de software,
arquitetura hexagonal, orientação a objetos, boas práticas
de desenvolvimento, testes automatizados e qualidade de código.

---

## Sumário

- [Objetivo](#objetivo)
- [Escopo funcional](#escopo-funcional)
- [Regras de negócio](#regras-de-negócio)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Decisões arquiteturais](#decisões-arquiteturais)
- [Convenções de desenvolvimento](#convenções-de-desenvolvimento)
- [Pré-requisitos](#pré-requisitos)
- [Configuração do ambiente](#configuração-do-ambiente)
- [Compilação e testes](#compilação-e-testes)
- [Execução local](#execução-local)
- [Endereços locais](#endereços-locais)
- [Contrato planejado da API](#contrato-planejado-da-api)
- [Persistência](#persistência)
- [Perfis de execução](#perfis-de-execução)
- [Estratégia de testes](#estratégia-de-testes)
- [Cobertura de código](#cobertura-de-código)
- [Homologação](#homologação)
- [Roadmap](#roadmap)
- [Versionamento](#versionamento)
- [Limitações do projeto](#limitações-do-projeto)
- [Autor](#autor)

---

## Objetivo

O TransferFlow tem como objetivo disponibilizar uma aplicação
para agendamento de transferências financeiras, permitindo
o cálculo automático das taxas aplicáveis de acordo com
o valor da transferência e o prazo de agendamento.

A solução será composta por uma API REST desenvolvida
em Java com Spring Boot e uma aplicação frontend Angular.

O projeto busca demonstrar:

- Conhecimento da linguagem Java.
- Desenvolvimento de APIs REST.
- Modelagem de domínio.
- Implementação de regras financeiras.
- Arquitetura de software.
- Separação de responsabilidades.
- Aplicação dos princípios SOLID.
- Precisão em operações monetárias.
- Persistência de dados.
- Testes automatizados.
- Qualidade e manutenção de código.
- Documentação técnica.
- Versionamento incremental.

A aplicação não realiza movimentações bancárias reais.

---

## Escopo funcional

### Requisitos principais

- Informar a conta de origem.
- Informar a conta de destino.
- Informar o valor da transferência.
- Informar a data desejada para transferência.
- Determinar automaticamente a data de agendamento.
- Calcular automaticamente a taxa financeira.
- Impedir agendamentos sem taxa aplicável.
- Persistir os agendamentos realizados.
- Disponibilizar o extrato de agendamentos.

### Funcionalidades complementares planejadas

- Simulação da taxa financeira.
- Consulta individual de agendamentos.
- Apresentação do valor total da operação.
- Documentação interativa da API.
- Monitoramento da saúde da aplicação.
- Tratamento padronizado de erros.
- Interface web responsiva.
- Automação de build e testes.
- Empacotamento utilizando Docker.

### Organização dos repositórios

O projeto será organizado em dois repositórios independentes:

| Repositório | Responsabilidade |
|---|---|
| transferflow-api | Backend Java e Spring Boot |
| transferflow-web | Frontend Angular |

Cada repositório possuirá seu próprio código-fonte,
documentação, testes, histórico de commits e processo de build.

---

## Regras de negócio

### Dados do agendamento

Cada agendamento financeiro será composto pelos seguintes dados:

| Atributo | Descrição |
|---|---|
| id | Identificador único do agendamento |
| sourceAccount | Conta de origem |
| destinationAccount | Conta de destino |
| transferAmount | Valor da transferência |
| feeAmount | Valor da taxa financeira |
| transferDate | Data desejada para transferência |
| scheduleDate | Data de realização do agendamento |
| totalAmount | Soma do valor da transferência e da taxa |

O valor total é calculado a partir dos valores da transferência
e da taxa, não sendo necessário armazená-lo de forma redundante.

### Tabela de taxas financeiras

As taxas são determinadas pela diferença, em dias corridos,
entre a data de agendamento e a data da transferência.

| Prazo em dias | Taxa fixa | Taxa percentual |
|---|---:|---:|
| 0 | R$ 3,00 | 2,5% |
| 1 a 10 | R$ 12,00 | 0% |
| 11 a 20 | R$ 0,00 | 8,2% |
| 21 a 30 | R$ 0,00 | 6,9% |
| 31 a 40 | R$ 0,00 | 4,7% |
| 41 a 50 | R$ 0,00 | 1,7% |

Os limites inferiores e superiores de cada faixa são inclusivos.

### Fórmula de cálculo

```text
Prazo = Data da transferência - Data do agendamento

Taxa = Taxa fixa + (Valor da transferência × Taxa percentual)

Valor total = Valor da transferência + Taxa
```

### Exemplos de cálculo

Considerando uma transferência de R$ 1.000,00:

| Prazo | Valor da transferência | Taxa | Valor total |
|---|---:|---:|---:|
| 0 dias | R$ 1.000,00 | R$ 28,00 | R$ 1.028,00 |
| 5 dias | R$ 1.000,00 | R$ 12,00 | R$ 1.012,00 |
| 15 dias | R$ 1.000,00 | R$ 82,00 | R$ 1.082,00 |
| 25 dias | R$ 1.000,00 | R$ 69,00 | R$ 1.069,00 |
| 35 dias | R$ 1.000,00 | R$ 47,00 | R$ 1.047,00 |
| 45 dias | R$ 1.000,00 | R$ 17,00 | R$ 1.017,00 |
| 51 dias | R$ 1.000,00 | Não aplicável | Operação rejeitada |

### Validações de negócio

Além das regras financeiras estabelecidas no enunciado,
foram adotadas validações complementares para garantir
a consistência dos agendamentos:

- A conta de origem é obrigatória.
- A conta de destino é obrigatória.
- As contas devem possuir exatamente dez dígitos numéricos.
- Os zeros à esquerda das contas devem ser preservados.
- As contas de origem e destino devem ser diferentes.
- O valor da transferência é obrigatório.
- O valor da transferência deve ser maior que zero.
- O valor deve possuir no máximo duas casas decimais.
- O valor máximo permitido é R$ 99.999.999.999.999.999,99.
- A data da transferência é obrigatória.
- A data da transferência não pode ser anterior ao agendamento.
- A data de agendamento é determinada pela aplicação.
- O prazo deve possuir uma regra financeira aplicável.
- Agendamentos superiores a 50 dias devem ser rejeitados.
- O cálculo monetário deve utilizar BigDecimal.
- O arredondamento monetário deve utilizar HALF_UP.

Uma taxa calculada igual a zero não representa,
necessariamente, ausência de uma regra financeira aplicável.

A ausência de uma regra e o resultado monetário do cálculo
são tratados como situações distintas.

---

## Tecnologias

### Backend

| Tecnologia | Versão ou referência |
|---|---|
| Java | 11 |
| Spring Boot | 2.7.18 |
| Spring Framework | Gerenciada pelo Spring Boot |
| Spring Web | Gerenciada pelo Spring Boot |
| Spring Data JPA | Gerenciada pelo Spring Boot |
| Hibernate | Gerenciada pelo Spring Boot |
| Bean Validation | Gerenciada pelo Spring Boot |
| Spring Boot Actuator | 2.7.18 |
| Springdoc OpenAPI | 1.8.0 |
| H2 Database | Gerenciada pelo Spring Boot |

### Build e qualidade

| Tecnologia | Versão ou referência |
|---|---|
| Apache Maven | 3.9.11 |
| Maven Enforcer Plugin | 3.5.0 |
| Maven Compiler Plugin | Gerenciada pelo Spring Boot |
| Maven Surefire Plugin | Gerenciada pelo Spring Boot |
| JaCoCo | 0.8.13 |
| JUnit | 5 |
| Mockito | Gerenciada pelo Spring Boot |
| MockMvc | Gerenciada pelo Spring Boot |

### Ferramentas de desenvolvimento

- IntelliJ IDEA.
- Git.
- GitHub.
- Windows PowerShell.
- Swagger UI.

### Tecnologias planejadas

- Angular.
- TypeScript.
- Angular Material.
- Docker.
- Docker Compose.
- GitHub Actions.

---

## Arquitetura

O TransferFlow adota uma arquitetura hexagonal simplificada,
também conhecida como Ports and Adapters.

A arquitetura foi escolhida para manter as regras financeiras
independentes de frameworks, bancos de dados e mecanismos
de comunicação externos.

A organização do código segue a abordagem Package by Feature,
agrupando os componentes de acordo com suas funcionalidades
e responsabilidades.

### Visão arquitetural

```mermaid
flowchart TD
    FRONTEND["Frontend Angular"]
    REST["REST API - Input Adapter"]
    INPUT["Input Ports"]
    APPLICATION["Application Layer"]
    DOMAIN["Domain Layer"]
    OUTPUT["Output Ports"]
    PERSISTENCE["Persistence Adapter"]
    DATABASE[("H2 Database")]

    FRONTEND --> REST
    REST --> INPUT
    INPUT --> APPLICATION
    APPLICATION --> DOMAIN
    APPLICATION --> OUTPUT
    PERSISTENCE -. Implementa .-> OUTPUT
    PERSISTENCE --> DATABASE
```

O diagrama representa a arquitetura planejada da solução.

### Domain Layer

Camada responsável pelas regras fundamentais do negócio.

Contém:

- Modelos de domínio.
- Objetos de valor.
- Regras financeiras.
- Serviços de domínio.
- Exceções de domínio.

O domínio não possui dependências do Spring Framework,
Hibernate, JPA ou mecanismos de comunicação HTTP.

### Application Layer

Camada responsável pela orquestração dos casos de uso.

Será responsável por:

- Receber comandos da aplicação.
- Coordenar operações de negócio.
- Utilizar os serviços de domínio.
- Acionar as portas de persistência.
- Retornar os resultados das operações.

### Infrastructure Layer

Camada responsável pela integração com tecnologias externas.

Será composta por:

- Controladores REST.
- DTOs de requisição e resposta.
- Adaptadores de persistência.
- Entidades JPA.
- Repositórios Spring Data.
- Mapeadores.
- Configurações Spring.
- Tratamento de exceções HTTP.

### Dependency Rule

As dependências devem respeitar a direção arquitetural:

```text
Infrastructure → Application → Domain
```

O domínio não deve depender das camadas externas.

A comunicação com mecanismos de persistência será realizada
por meio de interfaces definidas na camada de aplicação.

Os adaptadores de infraestrutura serão responsáveis
por implementar essas interfaces.

---

## Estrutura do projeto

Estrutura atual após a homologação da fase B02:

```text
transferflow-api/
├── .mvn/
│   └── jvm.config
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── transferflowapi/
│   │   │           ├── TransferflowApiApplication.java
│   │   │           └── transfer/
│   │   │               └── domain/
│   │   │                   ├── exception/
│   │   │                   │   ├── FeeNotApplicableException.java
│   │   │                   │   └── InvalidTransferException.java
│   │   │                   ├── model/
│   │   │                   │   └── TransferSchedule.java
│   │   │                   ├── rule/
│   │   │                   │   └── TransferFeeRule.java
│   │   │                   ├── service/
│   │   │                   │   └── TransferFeeCalculator.java
│   │   │                   └── valueobject/
│   │   │                       ├── AccountNumber.java
│   │   │                       └── TransferAmount.java
│   │   └── resources/
│   │       ├── application.yml
│   │       └── application-local.yml
│   └── test/
│       ├── java/
│       │   └── com/
│       │       └── transferflowapi/
│       │           ├── SaudeAplicacaoIntegracaoTest.java
│       │           ├── TransferflowApiApplicationTests.java
│       │           └── transfer/
│       │               └── domain/
│       │                   ├── model/
│       │                   │   └── TransferScheduleTest.java
│       │                   ├── rule/
│       │                   │   └── TransferFeeRuleTest.java
│       │                   ├── service/
│       │                   │   └── TransferFeeCalculatorTest.java
│       │                   └── valueobject/
│       │                       ├── AccountNumberTest.java
│       │                       └── TransferAmountTest.java
│       └── resources/
│           └── application-teste.yml
├── .gitignore
├── pom.xml
└── README.md
```

### Componentes do domínio

| Componente | Responsabilidade |
|---|---|
| TransferSchedule | Modelo principal do agendamento |
| AccountNumber | Representação e validação de contas |
| TransferAmount | Representação e validação monetária |
| TransferFeeRule | Centralização das regras financeiras |
| TransferFeeCalculator | Cálculo das taxas financeiras |
| InvalidTransferException | Violação de regras de negócio |
| FeeNotApplicableException | Ausência de taxa aplicável |

### Relacionamento entre componentes

```mermaid
classDiagram
    class TransferSchedule {
        -UUID id
        -AccountNumber sourceAccount
        -AccountNumber destinationAccount
        -TransferAmount transferAmount
        -BigDecimal feeAmount
        -LocalDate transferDate
        -LocalDate scheduleDate
        +create() TransferSchedule
        +getTotalAmount() BigDecimal
    }

    class AccountNumber {
        -String number
        +getNumber() String
    }

    class TransferAmount {
        -BigDecimal amount
        +getAmount() BigDecimal
    }

    class TransferFeeCalculator {
        +calculate() BigDecimal
    }

    class TransferFeeRule {
        <<enumeration>>
        SAME_DAY
        ONE_TO_TEN_DAYS
        ELEVEN_TO_TWENTY_DAYS
        TWENTY_ONE_TO_THIRTY_DAYS
        THIRTY_ONE_TO_FORTY_DAYS
        FORTY_ONE_TO_FIFTY_DAYS
        +isApplicable() boolean
        +calculateFee() BigDecimal
        +findApplicableRule() TransferFeeRule
    }

    TransferSchedule *-- AccountNumber
    TransferSchedule *-- TransferAmount
    TransferSchedule ..> TransferFeeCalculator
    TransferFeeCalculator ..> TransferFeeRule
    TransferFeeRule ..> TransferAmount
```

---

## Decisões arquiteturais

### ADR-001 — Utilização do Java 11

**Status:** Aceita.

O Java 11 foi adotado por exigência da avaliação técnica.

O projeto mantém compatibilidade com essa versão,
evitando recursos introduzidos em versões posteriores.

O Maven Enforcer Plugin impede a execução do build
com versões incompatíveis do Java.

### ADR-002 — Utilização do Spring Boot 2.7.18

**Status:** Aceita.

O Spring Boot 2.7.18 foi escolhido por sua compatibilidade
com Java 11.

As versões principais posteriores do Spring Boot
exigem versões mais recentes do Java.

A manutenção comunitária regular da linha Spring Boot 2.7
foi encerrada.

Sua utilização está restrita ao contexto da avaliação técnica.

Para uma aplicação financeira real em produção,
seria necessário utilizar uma plataforma com suporte
de segurança ativo.

### ADR-003 — Arquitetura hexagonal simplificada

**Status:** Aceita.

A arquitetura hexagonal permite:

- Isolar as regras de negócio.
- Reduzir o acoplamento com frameworks.
- Facilitar testes unitários.
- Substituir mecanismos de persistência.
- Melhorar a manutenção e evolução do código.
- Organizar responsabilidades de forma explícita.

A arquitetura foi dimensionada de acordo com a complexidade
do desafio, evitando a introdução de componentes desnecessários.

### ADR-004 — Monólito organizado por funcionalidade

**Status:** Aceita.

O backend será implementado como uma única aplicação,
organizada internamente por funcionalidade.

Não serão introduzidos microsserviços, mensageria,
cache distribuído ou mecanismos de comunicação distribuída,
pois não são necessários para atender ao escopo da avaliação.

Essa decisão reduz a complexidade operacional e permite
concentrar esforços nas regras financeiras e na qualidade
da implementação.

### ADR-005 — Utilização de BigDecimal

**Status:** Aceita.

Valores monetários são representados utilizando BigDecimal.

Tipos de ponto flutuante, como float e double,
não são utilizados para cálculos financeiros.

A precisão monetária utiliza:

```java
RoundingMode.HALF_UP
```

Os valores monetários são normalizados para duas casas decimais.

### ADR-006 — Centralização das regras financeiras

**Status:** Aceita.

As seis regras financeiras são representadas pelo enum:

```java
TransferFeeRule
```

Cada regra possui:

- Prazo mínimo.
- Prazo máximo.
- Taxa fixa.
- Taxa percentual.

O serviço TransferFeeCalculator identifica a regra aplicável
e realiza o cálculo correspondente.

Como todas as faixas compartilham a mesma fórmula de cálculo,
a utilização de um enum evita a criação de múltiplas classes
com comportamentos essencialmente iguais.

### ADR-007 — Utilização de Value Objects

**Status:** Aceita.

Os objetos AccountNumber e TransferAmount encapsulam
suas respectivas regras de validação.

Esses objetos são imutáveis e possuem igualdade baseada
em seus valores.

Essa abordagem reduz a possibilidade de criação de estados
inválidos dentro do domínio.

### ADR-008 — Controle temporal utilizando Clock

**Status:** Aceita.

O domínio utiliza java.time.Clock para determinar
a data de agendamento.

A utilização de Clock permite:

- Controlar a referência temporal.
- Evitar dependência direta do relógio do sistema.
- Criar testes determinísticos.
- Validar diferentes fusos horários.
- Testar mudanças de mês e ano.
- Testar anos bissextos.

A referência de fuso horário adotada é:

```text
America/Sao_Paulo
```

A configuração do Clock como componente da aplicação
será realizada nas próximas etapas.

### ADR-009 — Identificação utilizando UUID

**Status:** Aceita.

Os agendamentos são identificados por UUID.

A identidade é criada pelo domínio, sem depender
da geração de identificadores pelo banco de dados.

A igualdade entre agendamentos é determinada
pelo identificador da entidade.

### ADR-010 — Banco de dados H2 em memória

**Status:** Aceita.

O H2 foi escolhido conforme o requisito da avaliação técnica
de utilização de um banco de dados em memória.

Essa escolha permite:

- Simplificar a execução local.
- Evitar dependências externas.
- Facilitar testes de integração.
- Reduzir a configuração necessária para avaliação.

Os dados armazenados em memória não serão preservados
após o encerramento do processo da aplicação.

### ADR-011 — Persistência do valor histórico da taxa

**Status:** Aceita, com implementação planejada.

O valor da taxa calculada no momento do agendamento
será armazenado junto aos dados da transferência.

Consultas posteriores não deverão recalcular a taxa.

Essa decisão preserva o valor histórico da operação,
mesmo que as regras financeiras sejam alteradas futuramente.

### ADR-012 — Separação dos repositórios

**Status:** Aceita.

O backend e o frontend serão mantidos em repositórios
independentes.

Essa abordagem permite:

- Versionamento independente.
- Separação de responsabilidades.
- Processos de build específicos.
- Pipelines independentes.
- Evolução isolada de cada aplicação.

---

## Convenções de desenvolvimento

### Nomenclatura

O código-fonte utiliza nomenclatura em inglês.

| Elemento | Convenção | Exemplo |
|---|---|---|
| Pacotes | lowercase | transfer.domain.model |
| Classes | PascalCase | TransferSchedule |
| Interfaces | PascalCase | TransferRepository |
| Atributos | camelCase | transferAmount |
| Métodos | camelCase | calculateFee |
| Constantes | UPPER_SNAKE_CASE | MONETARY_SCALE |
| Testes | PascalCase | TransferFeeCalculatorTest |
| Métodos de teste | camelCase | shouldCalculateFee |
| Endpoints | lowercase | /api/v1/transfers |
| Tabelas SQL | snake_case | transfer_schedules |
| Colunas SQL | snake_case | source_account |

A documentação, as mensagens de negócio,
as descrições dos testes e as mensagens de commit
utilizam português brasileiro.

Os arquivos homologados na fundação do projeto
podem manter suas nomenclaturas originais.

### Princípios de desenvolvimento

- Single Responsibility Principle.
- Dependency Inversion Principle.
- Encapsulamento.
- Imutabilidade quando aplicável.
- Separação de responsabilidades.
- Composição de componentes.
- Baixo acoplamento.
- Alta coesão.
- Fail Fast.
- KISS.
- YAGNI.
- DRY.

### Codificação

Todos os arquivos de código-fonte e documentação
devem utilizar UTF-8.

---

## Pré-requisitos

Para executar o backend, é necessário possuir:

- JDK 11.
- Apache Maven 3.8.6 ou superior.
- Git, para obtenção e versionamento do código.

O ambiente utilizado na homologação foi:

| Componente | Versão |
|---|---|
| Sistema operacional | Windows 11 |
| Java | 11.0.33.0.3 |
| Distribuição Java | Oracle |
| Maven | 3.9.11 |
| Spring Boot | 2.7.18 |
| Codificação | UTF-8 |

Não é necessário instalar um servidor de banco de dados,
pois a aplicação utiliza H2 em memória.

---

## Configuração do ambiente

### Verificar a instalação do Java

```bash
java -version
```

### Verificar a instalação do Maven

```bash
mvn -version
```

O Maven deve utilizar obrigatoriamente Java 11.

### Configuração no Windows PowerShell

Caso existam diferentes versões do Java instaladas,
é possível configurar o JDK 11 somente para a sessão
atual do terminal.

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-11.0.33.0.3"

$env:Path = "$env:JAVA_HOME\bin;$env:Path"

java -version

mvn -version
```

O caminho do JDK deve ser ajustado de acordo
com a instalação existente na máquina.

Essa configuração não altera permanentemente
as variáveis de ambiente do sistema operacional.

### Configuração de codificação

O arquivo:

```text
.mvn/jvm.config
```

Contém:

```text
-Dfile.encoding=UTF-8
```

Essa configuração padroniza a codificação
utilizada pela JVM durante a execução do Maven.

---

## Compilação e testes

### Compilação

```bash
mvn clean compile
```

### Execução dos testes

```bash
mvn clean test
```

### Build completo

```bash
mvn clean verify
```

O build completo realiza:

1. Limpeza dos artefatos anteriores.
2. Validação das versões do Java e Maven.
3. Compilação do código-fonte.
4. Compilação dos testes.
5. Execução dos testes automatizados.
6. Empacotamento da aplicação.
7. Geração do relatório de cobertura.

### Artefato gerado

```text
target/transferflow-api-0.0.1-SNAPSHOT.jar
```

---

## Execução local

### Executar utilizando Maven

```bash
mvn spring-boot:run
```

### Executar utilizando o artefato JAR

Primeiramente, gerar o artefato:

```bash
mvn clean verify
```

Em seguida, executar:

```bash
java -jar target/transferflow-api-0.0.1-SNAPSHOT.jar
```

### Executar pelo IntelliJ IDEA

1. Abrir o projeto Maven.
2. Configurar o Project SDK para Java 11.
3. Configurar o Project Language Level para Java 11.
4. Configurar o Maven Runner para utilizar Java 11.
5. Aguardar a resolução das dependências.
6. Localizar a classe TransferflowApiApplication.
7. Executar o método main.

A aplicação utiliza, por padrão, a porta 8080.

A porta pode ser alterada por meio da variável
de ambiente PORT.

---

## Endereços locais

| Recurso | Endereço |
|---|---|
| Endereço base | http://localhost:8080 |
| Health Check | http://localhost:8080/actuator/health |
| Informações | http://localhost:8080/actuator/info |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI | http://localhost:8080/v3/api-docs |

A documentação OpenAPI e o Swagger UI são habilitados
no perfil local.

O endereço base não representa uma página web
implementada pelo backend.

### Health Check

Requisição:

```http
GET /actuator/health
```

Resposta esperada:

```json
{
  "status": "UP"
}
```

O endpoint de saúde possui teste automatizado
utilizando Spring Boot Test e MockMvc.

---

## Contrato planejado da API

Os endpoints de negócio serão implementados na fase B04.

Os contratos apresentados nesta seção representam
a especificação inicial e ainda não estão disponíveis
para consumo.

### Endpoints

| Método | Endpoint | Responsabilidade |
|---|---|---|
| POST | /api/v1/transfers | Criar agendamento |
| GET | /api/v1/transfers | Consultar extrato |
| GET | /api/v1/transfers/{id} | Consultar agendamento |
| POST | /api/v1/transfers/simulation | Simular taxa |

### Exemplo de criação de agendamento

```http
POST /api/v1/transfers
Content-Type: application/json
```

```json
{
  "sourceAccount": "0001234567",
  "destinationAccount": "9876543210",
  "transferAmount": 1000.00,
  "transferDate": "2026-12-23"
}
```

### Exemplo de resposta

Considerando um agendamento realizado em 23/12/2026:

```http
HTTP/1.1 201 Created
```

```json
{
  "id": "67e44982-9fa7-4dd7-bab2-46dd81d42bd0",
  "sourceAccount": "0001234567",
  "destinationAccount": "9876543210",
  "transferAmount": 1000.00,
  "feeAmount": 28.00,
  "totalAmount": 1028.00,
  "transferDate": "2026-12-23",
  "scheduleDate": "2026-12-23"
}
```

A taxa financeira, o identificador e a data de agendamento
serão determinados pelo backend.

Esses atributos não deverão ser controlados pelo cliente.

### Códigos HTTP planejados

| Código | Descrição |
|---|---|
| 200 OK | Consulta ou simulação realizada |
| 201 Created | Agendamento criado |
| 400 Bad Request | Dados inválidos |
| 404 Not Found | Agendamento não encontrado |
| 422 Unprocessable Entity | Ausência de taxa aplicável |
| 500 Internal Server Error | Erro interno inesperado |

### Tratamento de erros

O tratamento de erros será centralizado na infraestrutura
por meio de um componente RestControllerAdvice.

As exceções de domínio serão convertidas em respostas HTTP
padronizadas, sem expor detalhes internos da aplicação.

---

## Persistência

O projeto utiliza H2 Database em memória.

A infraestrutura de conexão já está configurada.

O mapeamento das entidades, os repositórios e os adaptadores
de persistência serão implementados na fase B04.

### Modelo de dados planejado

Tabela:

```text
transfer_schedules
```

| Coluna | Tipo | Obrigatório |
|---|---|---|
| id | UUID | Sim |
| source_account | VARCHAR(10) | Sim |
| destination_account | VARCHAR(10) | Sim |
| transfer_amount | DECIMAL(19,2) | Sim |
| fee_amount | DECIMAL(19,2) | Sim |
| transfer_date | DATE | Sim |
| schedule_date | DATE | Sim |

### Modelo entidade-relacionamento

```mermaid
erDiagram
    TRANSFER_SCHEDULES {
        UUID id PK
        VARCHAR source_account
        VARCHAR destination_account
        DECIMAL transfer_amount
        DECIMAL fee_amount
        DATE transfer_date
        DATE schedule_date
    }
```

### Configuração do banco local

```text
JDBC URL: jdbc:h2:mem:transferflow
Usuário: sa
Senha: vazia
```

A URL apresentada representa o identificador básico
do banco de dados.

As propriedades adicionais de conexão estão definidas
nos arquivos de configuração da aplicação.

O console web do H2 permanece desabilitado.

---

## Perfis de execução

### Perfil local

Arquivo:

```text
src/main/resources/application-local.yml
```

Responsável pelas configurações de desenvolvimento local.

Características:

- Banco H2 em memória.
- Swagger UI habilitado.
- OpenAPI habilitado.
- Configurações específicas de logging.
- Gerenciamento local do esquema pelo Hibernate.

### Perfil teste

Arquivo:

```text
src/test/resources/application-teste.yml
```

Responsável pelas configurações utilizadas durante
a execução dos testes automatizados.

Características:

- Banco H2 isolado.
- Configuração específica de persistência.
- Swagger UI desabilitado.
- OpenAPI desabilitado.
- Recursos de teste separados dos recursos de produção.

O arquivo de configuração de testes não é incluído
no artefato executável de produção.

### Perfil padrão

O perfil local é utilizado por padrão.

É possível selecionar explicitamente o perfil
por meio da variável:

```text
SPRING_PROFILES_ACTIVE
```

Exemplo no Windows PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "local"

mvn spring-boot:run
```

---

## Estratégia de testes

A estratégia de testes busca garantir a confiabilidade
das regras financeiras e prevenir regressões.

### Testes unitários

Responsáveis pela validação isolada dos componentes
de domínio.

São executados sem inicializar o contexto Spring
e sem depender de banco de dados.

Cenários contemplados:

- Validação de contas bancárias.
- Preservação de zeros à esquerda.
- Validação de valores monetários.
- Normalização de casas decimais.
- Comparação de objetos de valor.
- Validação das seis regras financeiras.
- Validação dos limites inferiores e superiores.
- Verificação de ausência de lacunas nas regras.
- Verificação de ausência de sobreposição das regras.
- Cálculo de taxas fixas.
- Cálculo de taxas percentuais.
- Arredondamento monetário.
- Rejeição de datas inválidas.
- Rejeição de prazos sem taxa aplicável.
- Criação de agendamentos.
- Geração de identificadores.
- Controle temporal.
- Validação de fusos horários.
- Mudança de mês e ano.
- Anos bissextos.

### Testes de integração

Responsáveis por verificar a integração
dos componentes da aplicação.

Atualmente contemplam:

- Inicialização do contexto Spring.
- Disponibilidade do endpoint de saúde.

Nas próximas fases serão adicionados testes
de persistência, contratos HTTP e fluxos completos.

### Testes parametrizados

As regras financeiras utilizam testes parametrizados
para verificar diferentes entradas e resultados esperados.

Essa abordagem reduz duplicações e facilita
a identificação de cenários não contemplados.

### Testes determinísticos

O controle temporal utiliza Clock.fixed nos testes.

Dessa forma, os resultados não dependem
da data ou horário de execução.

### Suítes implementadas

| Suíte | Testes aprovados |
|---|---:|
| AccountNumberTest | 13 |
| TransferAmountTest | 13 |
| TransferFeeRuleTest | 19 |
| TransferFeeCalculatorTest | 32 |
| TransferScheduleTest | 14 |
| SaudeAplicacaoIntegracaoTest | 1 |
| TransferflowApiApplicationTests | 1 |
| **Total** | **93** |

---

## Cobertura de código

O projeto utiliza JaCoCo para geração
dos relatórios de cobertura.

Para gerar os relatórios:

```bash
mvn clean verify
```

### Relatório HTML

```text
target/site/jacoco/index.html
```

### Relatório XML

```text
target/site/jacoco/jacoco.xml
```

### Metas de cobertura do domínio

| Indicador | Meta | Resultado B02 |
|---|---:|---:|
| Cobertura de linhas | 95% | 100% |
| Cobertura de ramificações | 90% | 100% |

### Resultado detalhado

| Indicador | Cobertos | Não cobertos |
|---|---:|---:|
| Linhas do domínio | 126 | 0 |
| Ramificações do domínio | 48 | 0 |

As metas são critérios internos de qualidade
adotados para o desenvolvimento do projeto.

Os resultados correspondem exclusivamente
à camada de domínio homologada na fase B02.

Os indicadores não representam a cobertura
de toda a aplicação.

Cobertura de código não substitui a qualidade
dos cenários de teste e não garante ausência de defeitos.

---

## Homologação

### B01 — Fundação do backend

**Status:** Aprovada.

Implementações realizadas:

- Inicialização do projeto Maven.
- Configuração do Java 11.
- Configuração do Spring Boot.
- Configuração do Maven Enforcer.
- Configuração do H2 Database.
- Configuração dos perfis.
- Configuração do Spring Boot Actuator.
- Configuração do OpenAPI.
- Configuração do JaCoCo.
- Configuração de codificação UTF-8.
- Teste de inicialização da aplicação.
- Teste de disponibilidade do endpoint de saúde.

Resultado:

| Indicador | Resultado |
|---|---:|
| Testes aprovados | 2 |
| Falhas | 0 |
| Erros | 0 |
| Ignorados | 0 |

### B02 — Domínio e cálculo financeiro

**Data:** 23/12/2026.

**Status:** Aprovada.

Implementações realizadas:

- Modelo de domínio TransferSchedule.
- Objeto de valor AccountNumber.
- Objeto de valor TransferAmount.
- Enum TransferFeeRule.
- Serviço TransferFeeCalculator.
- Exceções de domínio.
- Validações financeiras.
- Controle de identidade utilizando UUID.
- Controle temporal utilizando Clock.
- Padronização da nomenclatura em inglês.
- Testes unitários e parametrizados.
- Regressão dos testes da fase B01.

Resultado consolidado:

| Indicador | Resultado |
|---|---:|
| Classes de produção | 8 |
| Classes de domínio | 7 |
| Classes de teste | 7 |
| Suítes executadas | 7 |
| Novos testes de domínio | 91 |
| Testes de regressão | 2 |
| Total de testes aprovados | 93 |
| Falhas | 0 |
| Erros | 0 |
| Ignorados | 0 |
| Arquivos Java vazios | 0 |
| Implementações antigas duplicadas | 0 |
| Cobertura de linhas do domínio | 100% |
| Cobertura de ramificações do domínio | 100% |
| Tempo de build | 25,160 segundos |

Validações adicionais:

| Critério | Resultado |
|---|---|
| Java 11 | Aprovado |
| Maven | Aprovado |
| Codificação UTF-8 | Aprovado |
| Compilação | Aprovado |
| Independência do domínio por imports | Aprovado |
| Isolamento dos recursos de teste | Aprovado |
| Geração do artefato JAR | Aprovado |
| Geração do relatório JaCoCo | Aprovado |
| Metas de cobertura | Aprovado |

Resultado final:

```text
BUILD SUCCESS

Tests run: 93
Failures: 0
Errors: 0
Skipped: 0

Domain Line Coverage: 100%
Domain Branch Coverage: 100%

HomologacaoTecnica: APROVADA
```

---

## Roadmap

### Backend

- [x] B01 - Fundação do backend.
- [x] B02 - Domínio e cálculo financeiro.
- [ ] B03 - Casos de uso e camada de aplicação.
- [ ] B04 - Persistência, API REST e tratamento de erros.
- [ ] B05 - Homologação, documentação, Docker e CI.

### Frontend

- [ ] F01 - Fundação do projeto Angular.
- [ ] F02 - Agendamento de transferências.
- [ ] F03 - Extrato de agendamentos.
- [ ] F04 - Integração, homologação, Docker e CI.

### Situação atual

| Fase | Situação |
|---|---|
| B01 | Concluída |
| B02 | Concluída |
| B03 | Próxima fase |
| B04 | Pendente |
| B05 | Pendente |
| F01 | Pendente |
| F02 | Pendente |
| F03 | Pendente |
| F04 | Pendente |

O roadmap será atualizado conforme a implementação,
homologação e versionamento de cada fase.

---

## Versionamento

O projeto utiliza Git e GitHub para controle de versão.

As mensagens de commit seguem a convenção Conventional Commits,
com descrições em português brasileiro.

### Tipos de commit

| Tipo | Finalidade |
|---|---|
| feat | Nova funcionalidade |
| fix | Correção de defeito |
| docs | Alteração de documentação |
| test | Criação ou alteração de testes |
| refactor | Refatoração de código |
| chore | Configurações e manutenção |
| build | Alterações no processo de build |
| ci | Alterações de integração contínua |
| perf | Melhorias de desempenho |
| style | Alterações de formatação |

### Exemplos

```text
chore: inicializa estrutura do backend TransferFlow

feat: implementa dominio e regras de taxas financeiras

docs: atualiza documentacao tecnica do backend

feat: implementa casos de uso de transferencias

test: adiciona testes de integracao da API
```

### Processo de desenvolvimento

Cada fase segue o fluxo:

```mermaid
flowchart TD
    A["Definição da fase"]
    B["Implementação"]
    C["Compilação"]
    D["Testes automatizados"]
    E{"Homologação aprovada?"}
    F["Correções"]
    G["Atualização da documentação"]
    H["Commit"]
    I["Push para o GitHub"]
    J["Próxima fase"]

    A --> B
    B --> C
    C --> D
    D --> E
    E -->|Não| F
    F --> C
    E -->|Sim| G
    G --> H
    H --> I
    I --> J
```

O versionamento incremental permite acompanhar
a evolução da arquitetura, das funcionalidades
e da qualidade do código.

As fases são versionadas após sua homologação técnica.

---

## Limitações do projeto

O TransferFlow foi desenvolvido para atender
ao escopo de uma avaliação técnica.

A solução não representa uma plataforma bancária
pronta para utilização em produção.

As seguintes funcionalidades não fazem parte
do escopo obrigatório:

- Movimentações financeiras reais.
- Integração com instituições financeiras.
- Integração com PIX, TED ou sistemas de compensação.
- Validação da existência real de contas bancárias.
- Consulta de saldo.
- Autenticação de clientes.
- Autorização baseada em perfis.
- Processamento assíncrono de transferências.
- Prevenção de fraudes.
- Conciliação financeira.
- Liquidação financeira.
- Auditoria regulatória.
- Alta disponibilidade distribuída.

Além disso:

- O banco de dados é executado em memória.
- Os dados não são preservados após o encerramento da aplicação.
- O Spring Boot 2.7.18 não possui manutenção comunitária regular.
- Os contratos REST de negócio ainda serão implementados.
- O frontend Angular ainda será desenvolvido.

Essas limitações são decisões de escopo e não devem
ser interpretadas como características adequadas
para um sistema financeiro real em produção.

---

## Autor

**Francisco Viana**

Desenvolvedor de Software

- GitHub: https://github.com/FranciscoSViana
- LinkedIn: https://www.linkedin.com/in/franciscovianadev/

---

Projeto desenvolvido para avaliação técnica Java,
com foco em arquitetura de software, qualidade de código,
regras financeiras e testes automatizados.