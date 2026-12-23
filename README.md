# TransferFlow API

API REST para agendamento de transferências financeiras,
desenvolvida como parte de uma avaliação técnica Java.

## Objetivo

Permitir o agendamento de transferências financeiras,
calcular automaticamente as taxas aplicáveis e disponibilizar
o extrato dos agendamentos cadastrados.

A aplicação não realiza movimentações bancárias reais.

## Tecnologias

- Java 11
- Spring Boot 2.7.18
- Maven
- Spring Data JPA
- Hibernate
- H2 Database
- Bean Validation
- Spring Boot Actuator
- OpenAPI e Swagger
- JUnit 5
- Mockito
- MockMvc
- JaCoCo

## Decisões arquiteturais

O projeto utilizará arquitetura hexagonal simplificada,
separando domínio, aplicação e infraestrutura.

As regras financeiras serão independentes do framework
Spring e dos mecanismos de persistência.

O Java 11 foi escolhido por exigência da avaliação técnica.

O Spring Boot 2.7.18 foi escolhido por sua compatibilidade
com Java 11. A sua manutenção comunitária regular foi encerrada,
portanto, esta configuração é destinada ao desafio técnico.

O banco H2 será utilizado em memória, conforme solicitado
no enunciado da avaliação.

## Pré-requisitos

- JDK 11
- Maven 3.8.6 ou superior

## Compilação e testes

```bash
mvn clean verify
```

## Execução local

```bash
mvn spring-boot:run
```

## Endereços locais

- Aplicação: http://localhost:8080
- Saúde: http://localhost:8080/actuator/health
- Swagger: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/v3/api-docs

## Relatório de cobertura

Após executar a fase verify do Maven:

target/site/jacoco/index.html

## Perfis

- local: desenvolvimento local.
- teste: execução dos testes automatizados.

## Roadmap

- [ ] B01 - Fundação do backend.
- [ ] B02 - Domínio e cálculo financeiro.
- [ ] B03 - Casos de uso e camada de aplicação.
- [ ] B04 - Persistência, API REST e tratamento de erros.
- [ ] B05 - Homologação, documentação, Docker e CI.

## Versionamento

O projeto utiliza Conventional Commits com descrições
em português brasileiro.

Cada fase será versionada após a sua homologação.

## Autor

Francisco Viana