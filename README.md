# TransferFlow API

![Java](https://img.shields.io/badge/Java-11-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green)
![Maven](https://img.shields.io/badge/Build-Maven-red)
![H2](https://img.shields.io/badge/Database-H2-blue)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)
![Tests](https://img.shields.io/badge/Tests-467%20passed-brightgreen)
![Coverage](https://img.shields.io/badge/Critical%20coverage-100%25-brightgreen)
[![Backend CI](https://github.com/FranciscoSViana/transferflow-api/actions/workflows/backend-ci.yml/badge.svg)](https://github.com/FranciscoSViana/transferflow-api/actions/workflows/backend-ci.yml)

API REST para agendamento de transferências financeiras,
simulação de taxas e consulta de agendamentos.

O projeto foi desenvolvido como solução para um desafio
técnico de desenvolvimento Java, com foco em qualidade,
precisão financeira, arquitetura, testes automatizados
e facilidade de execução.

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Arquitetura](#arquitetura)
- [Execução local](#execução-local)
- [Execução com Docker](#execução-com-docker)
- [Endpoints](#endpoints)
- [Regras financeiras](#regras-financeiras)
- [Exemplo de utilização](#exemplo-de-utilização)
- [Testes automatizados](#testes-automatizados)
- [Qualidade e homologação](#qualidade-e-homologação)
- [Integração contínua](#integração-contínua)
- [Documentação complementar](#documentação-complementar)
- [Limitações e decisões](#limitações-e-decisões)
- [Autor](#autor)

## Funcionalidades

- Criar agendamentos de transferências financeiras.
- Calcular automaticamente a taxa de transferência.
- Simular taxas sem persistir agendamentos.
- Consultar todos os agendamentos.
- Consultar um agendamento pelo identificador.
- Validar contas, valores e datas.
- Impedir agendamentos sem taxa aplicável.
- Preservar os valores financeiros originalmente calculados.
- Padronizar respostas de erro.
- Disponibilizar documentação interativa da API.

## Tecnologias

| Tecnologia | Versão ou finalidade |
|---|---|
| Java | 11 |
| Spring Boot | 2.7.18 |
| Maven | Build e gerenciamento de dependências |
| Maven Wrapper | 3.3.4 |
| Spring Web | API REST |
| Spring Data JPA | Persistência |
| Hibernate | ORM |
| Bean Validation | Validação de entrada |
| H2 | Banco relacional em memória |
| Spring Boot Actuator | Monitoramento |
| Springdoc OpenAPI | 1.8.0 |
| JUnit 5 | Testes automatizados |
| Mockito | Testes unitários |
| MockMvc | Testes HTTP |
| JaCoCo | 0.8.13 |
| Docker | Conteinerização |
| GitHub Actions | Integração contínua |

O ambiente local de homologação utilizou Java 11 e
Maven 3.9.11 instalado.

A versão da distribuição utilizada pelo Maven Wrapper
está definida em:

`.mvn/wrapper/maven-wrapper.properties`

## Arquitetura

O projeto utiliza uma arquitetura hexagonal organizada
por funcionalidade, implementada como monólito modular.

```mermaid
flowchart LR
    Client[Frontend / Cliente HTTP]
    REST[Adaptador REST]
    Input[Portas de entrada]
    Application[Casos de uso]
    Domain[Domínio financeiro]
    Output[Porta de persistência]
    Persistence[Adaptador JPA]
    Database[(H2)]

    Client --> REST
    REST --> Input
    Input --> Application
    Application --> Domain
    Application --> Output
    Output --> Persistence
    Persistence --> Database
```

### Organização principal

```text
src/main/java/com/transferflowapi/
├── TransferflowApiApplication.java
├── transfer/
│   ├── domain/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── rule/
│   │   ├── service/
│   │   └── valueobject/
│   ├── application/
│   │   ├── command/
│   │   ├── exception/
│   │   ├── port/
│   │   ├── result/
│   │   └── usecase/
│   └── infrastructure/
│       ├── adapter/
│       └── configuration/
└── shared/
    ├── configuration/
    └── exception/
```

O domínio financeiro não depende de Spring, JPA
ou componentes HTTP.

As regras de negócio permanecem independentes
dos mecanismos de entrada e persistência.

## Execução local

### Pré-requisitos

- JDK 11.
- Git.
- Acesso à internet para resolução inicial das dependências.

O Maven Wrapper está incluído no projeto.

Não é necessário instalar um banco de dados externo.

### Clonar o repositório

```bash
git clone https://github.com/FranciscoSViana/transferflow-api.git
cd transferflow-api
```

### Verificar o ambiente

Windows:

```powershell
java -version
.\mvnw.cmd --version
```

Linux ou macOS:

```bash
java -version
./mvnw --version
```

### Iniciar no Windows

```powershell
.\mvnw.cmd spring-boot:run
```

### Iniciar no Linux ou macOS

```bash
./mvnw spring-boot:run
```

O perfil padrão é `local`.

A aplicação estará disponível em:

http://localhost:8080

### Endereços úteis

| Recurso | Endereço |
|---|---|
| API | http://localhost:8080/api/v1/transfers |
| Swagger | http://localhost:8080/swagger-ui/index.html |
| OpenAPI | http://localhost:8080/v3/api-docs |
| Health | http://localhost:8080/actuator/health |
| Info | http://localhost:8080/actuator/info |

### Executar o JAR

Windows:

```powershell
.\mvnw.cmd clean verify

java -jar target/transferflow-api-0.0.1-SNAPSHOT.jar
```

Linux ou macOS:

```bash
./mvnw clean verify

java -jar target/transferflow-api-0.0.1-SNAPSHOT.jar
```

## Execução com Docker

O projeto possui um Dockerfile multi-stage.

A imagem é compilada utilizando Java 11 e Maven Wrapper.
Os testes são executados durante o estágio de build.

### Construir a imagem

```bash
docker build -t transferflow-api:local .
```

### Executar o container

```bash
docker run --detach --name transferflow-api --publish 127.0.0.1:8080:8080 --read-only --tmpfs /tmp:rw,nosuid,nodev,size=128m,mode=1777 --cap-drop ALL --security-opt no-new-privileges:true --memory 768m --cpus 2 --pids-limit 256 --init transferflow-api:local
```

### Consultar o estado

```bash
docker ps
docker logs transferflow-api
```

### Encerrar a aplicação

```bash
docker stop transferflow-api
docker rm transferflow-api
```

Docker Compose não é necessário para executar
ou homologar o projeto.

Consulte [Execução com Docker](docs/DOCKER.md)
para informações adicionais.

## Endpoints

Base URL:

`/api/v1/transfers`

| Método | Endpoint | Finalidade |
|---|---|---|
| POST | `/api/v1/transfers` | Criar agendamento |
| GET | `/api/v1/transfers` | Consultar extrato |
| GET | `/api/v1/transfers/{id}` | Consultar agendamento |
| POST | `/api/v1/transfers/simulation` | Simular taxa |

### Respostas HTTP

| Status | Significado |
|---|---|
| 200 | Consulta ou simulação realizada |
| 201 | Agendamento criado |
| 400 | Requisição inválida |
| 404 | Recurso não encontrado |
| 405 | Método HTTP não permitido |
| 406 | Formato de resposta não aceito |
| 415 | Formato de requisição não suportado |
| 422 | Taxa não aplicável |
| 500 | Erro interno |

Os erros tratados pela API utilizam um contrato
padronizado baseado em Problem Details.

O status 406 pode retornar uma resposta sem corpo.

## Regras financeiras

A taxa é calculada de acordo com a quantidade de dias
entre a data do agendamento e a data da transferência.

| Antecedência | Taxa fixa | Taxa percentual |
|---|---:|---:|
| 0 dias | R$ 3,00 | 2,5% |
| 1 a 10 dias | R$ 12,00 | 0% |
| 11 a 20 dias | R$ 0,00 | 8,2% |
| 21 a 30 dias | R$ 0,00 | 6,9% |
| 31 a 40 dias | R$ 0,00 | 4,7% |
| 41 a 50 dias | R$ 0,00 | 1,7% |

Fórmula:

```text
Taxa = Taxa fixa + (Valor da transferência × Percentual)

Valor total = Valor da transferência + Taxa
```

São utilizados `BigDecimal` e arredondamento `HALF_UP`
com duas casas decimais.

Datas anteriores à data do agendamento são rejeitadas.

Transferências com antecedência superior a 50 dias
não possuem taxa aplicável e não são persistidas.

## Exemplo de utilização

### Criar agendamento

`POST /api/v1/transfers`

```json
{
  "sourceAccount": "0000000001",
  "destinationAccount": "0000000002",
  "transferAmount": 1000.00,
  "transferDate": "2026-12-24"
}
```

A data acima é ilustrativa. Utilize uma data válida
em relação ao dia em que executar a aplicação.

### Resposta ilustrativa

HTTP 201 Created

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440000",
  "sourceAccount": "0000000001",
  "destinationAccount": "0000000002",
  "transferAmount": 1000.00,
  "feeAmount": 28.00,
  "totalAmount": 1028.00,
  "transferDate": "2026-12-24",
  "scheduleDate": "2026-12-24"
}
```

O exemplo representa uma transferência agendada
para o mesmo dia.

A taxa, o identificador, a data do agendamento
e o valor total são definidos pelo backend.

## Testes automatizados

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux ou macOS:

```bash
./mvnw clean verify
```

### Relatórios

```text
target/
├── surefire-reports/
├── site/
│   └── jacoco/
│       ├── index.html
│       └── jacoco.xml
└── transferflow-api-0.0.1-SNAPSHOT.jar
```

## Qualidade e homologação

Baseline local homologado em 24/12/2026:

| Indicador | Resultado |
|---|---:|
| Classes Java de produção | 39 |
| Classes Java de teste | 26 |
| Suítes automatizadas | 26 |
| Testes aprovados | 467 |
| Falhas | 0 |
| Erros | 0 |
| Testes ignorados | 0 |
| Linhas dos pacotes críticos cobertas | 633/633 |
| Branches dos pacotes críticos cobertos | 96/96 |
| Requisições HTTP na homologação do JAR | 68 |
| Verificações funcionais do JAR | 480/480 |
| Verificações preventivas do CI | 41/41 |
| Arquivos Java vazios | 0 |

A cobertura de 100% refere-se aos pacotes críticos
homologados, não à totalidade do projeto.

O JaCoCo gera relatórios de cobertura.
Não existe uma regra automática de cobertura mínima
configurada no Maven.

A homologação inclui testes de domínio, aplicação,
persistência, REST, configuração, integração,
precisão financeira e segurança das respostas.

## Integração contínua

O GitHub Actions está configurado para executar:

1. Checkout do código-fonte.
2. Configuração do Java 11.
3. Validação estrutural.
4. Build Maven.
5. Testes automatizados.
6. Validação do baseline mínimo.
7. Publicação de relatórios Surefire e JaCoCo.
8. Publicação do JAR.
9. Construção da imagem Docker.
10. Smoke tests.
11. Publicação das evidências.

O workflow está disponível em:

`.github/workflows/backend-ci.yml`

O resultado das execuções remotas pode ser consultado
na aba Actions do repositório.

O pipeline não realiza deploy externo nem publicação
de imagens em registries.

## Documentação complementar

| Documento | Descrição |
|---|---|
| [Arquitetura](docs/ARCHITECTURE.md) | Estrutura e responsabilidades |
| [Contratos REST](docs/API.md) | Endpoints e contratos JSON |
| [Regras de negócio](docs/BUSINESS-RULES.md) | Validações e cálculos financeiros |
| [Testes](docs/TESTING.md) | Estratégia e execução dos testes |
| [Homologação](docs/HOMOLOGATION.md) | Evidências e resultados |
| [Decisões arquiteturais](docs/DECISIONS.md) | Registro das decisões técnicas |
| [Docker](docs/DOCKER.md) | Construção e execução da imagem |
| [CI/CD](docs/CI-CD.md) | Integração contínua |

## Frontend

O frontend será mantido em um repositório independente:

`transferflow-web`

A comunicação será realizada por meio da API REST.

A origem padrão autorizada pelo CORS é:

`http://localhost:4200`

## Limitações e decisões

- O sistema realiza agendamentos, não movimentações
  financeiras reais.
- O banco H2 é volátil e perde os registros quando
  o processo da aplicação é encerrado.
- Não existe integração com instituições financeiras.
- Autenticação e autorização não fazem parte
  do escopo do desafio.
- CORS não substitui autenticação.
- O Java 11 é uma exigência do desafio.
- O Spring Boot 2.7.18 foi escolhido pela
  compatibilidade com Java 11.
- A linha Spring Boot 2.7 não possui manutenção
  comunitária regular.
- Para uma aplicação financeira real, seria necessária
  uma revisão de segurança, persistência, autenticação
  e atualização da plataforma tecnológica.

## Autor

**Francisco Santos Viana**

- GitHub: https://github.com/FranciscoSViana
- LinkedIn: https://www.linkedin.com/in/franciscovianadev/

## Consolidação da entrega

A baseline integrada do TransferFlow contempla:

| Componente | Testes aprovados |
|---|---:|
| Backend | 467 |
| Frontend | 521 |
| Total | 988 |

Para execução integrada com o frontend Docker na porta 4201,
configurar a variável de ambiente:

    TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:4201

Documentação complementar:

- [Entrega final](docs/FINAL-DELIVERY.md)
- [Segurança e riscos residuais](docs/SECURITY.md)

O projeto destina-se à avaliação técnica em ambiente controlado.
A homologação funcional não constitui certificação de segurança.
