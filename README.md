# TransferFlow API

![Java](https://img.shields.io/badge/Java-11-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.18-green)
![Maven](https://img.shields.io/badge/Maven-3.9.11-red)
![Database](https://img.shields.io/badge/Database-H2-blue)
![Tests](https://img.shields.io/badge/Tests-467%20passed-brightgreen)
![Homologation](https://img.shields.io/badge/Homologação-480%20verificações-brightgreen)

API REST para agendamento de transferências financeiras,
desenvolvida como solução de um desafio técnico Java.

A aplicação permite cadastrar agendamentos, calcular taxas
financeiras, simular valores e consultar o extrato de
transferências agendadas.

## Tecnologias

- Java 11
- Spring Boot 2.7.18
- Spring MVC
- Spring Data JPA
- Hibernate
- Bean Validation
- H2 Database
- Maven
- Springdoc OpenAPI
- JUnit 5
- Mockito
- MockMvc
- JaCoCo

## Arquitetura

O projeto utiliza arquitetura hexagonal, organizada em
um monólito modular, com separação entre domínio,
aplicação e infraestrutura.

As regras financeiras são independentes do Spring,
do banco de dados e dos contratos HTTP.

## Pré-requisitos

- JDK 11
- Git
- Porta 8080 disponível

O Maven Wrapper está incluído no projeto.

## Executando a aplicação

Clone o repositório:

```bash
git clone https://github.com/FranciscoSViana/transferflow-api.git
cd transferflow-api
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux ou macOS:

```bash
./mvnw spring-boot:run
```

A aplicação estará disponível em:

- API: http://localhost:8080/api/v1/transfers
- Swagger: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs
- Health: http://localhost:8080/actuator/health

O profile local é utilizado por padrão.

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| POST | /api/v1/transfers | Criar agendamento |
| GET | /api/v1/transfers | Consultar extrato |
| GET | /api/v1/transfers/{id} | Consultar agendamento |
| POST | /api/v1/transfers/simulation | Simular taxa |

## Regras financeiras

| Antecedência | Taxa fixa | Percentual |
|---|---:|---:|
| Mesmo dia | R$ 3,00 | 2,5% |
| 1 a 10 dias | R$ 12,00 | 0% |
| 11 a 20 dias | R$ 0,00 | 8,2% |
| 21 a 30 dias | R$ 0,00 | 6,9% |
| 31 a 40 dias | R$ 0,00 | 4,7% |
| 41 a 50 dias | R$ 0,00 | 1,7% |

Agendamentos sem taxa aplicável são rejeitados.

## Executando os testes

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux ou macOS:

```bash
./mvnw clean verify
```

Relatório de cobertura:

`target/site/jacoco/index.html`

Relatórios dos testes:

`target/surefire-reports/`

## Qualidade

Baseline homologado em 24/12/2026:

| Indicador | Resultado |
|---|---:|
| Testes automatizados | 467 aprovados |
| Verificações funcionais do JAR | 480 aprovadas |
| Requisições HTTP reais | 68 |
| Verificações funcionais reprovadas | 0 |

As verificações funcionais são complementares aos testes
automatizados e não representam novos testes JUnit.

## Documentação complementar

- [Arquitetura](docs/ARCHITECTURE.md)
- [Contratos REST](docs/API.md)
- [Regras de negócio](docs/BUSINESS-RULES.md)
- [Estratégia de testes](docs/TESTING.md)
- [Homologação](docs/HOMOLOGATION.md)
- [Decisões arquiteturais](docs/DECISIONS.md)

## Frontend

O frontend será mantido em um repositório independente,
denominado `transferflow-web`, utilizando Angular.

## Considerações

- Java 11 é uma exigência do desafio técnico.
- Spring Boot 2.7.18 foi escolhido por sua compatibilidade.
- O banco H2 é executado em memória.
- Os registros são descartados ao encerrar a aplicação.
- Não há movimentação financeira real.
- Autenticação e autorização não fazem parte do escopo.

## Autor

Francisco Santos Viana

- [GitHub](https://github.com/FranciscoSViana)
- [LinkedIn](https://www.linkedin.com/in/franciscovianadev/)