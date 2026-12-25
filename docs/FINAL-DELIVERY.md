
# Entrega final — TransferFlow API

## 1. Identificação

- Projeto: TransferFlow.
- Componente: Backend.
- Repositório: transferflow-api.
- Linguagem: Java 11.
- Framework: Spring Boot 2.7.18.
- Arquitetura: Hexagonal simplificada.
- Banco de dados: H2 em memória.
- Data de referência da homologação: 24/12/2026.

## 2. Objetivo

Disponibilizar uma API REST para agendamento de transferências
financeiras, cálculo de taxas e consulta dos agendamentos.

O sistema não executa movimentações financeiras reais.

## 3. Repositórios

Backend:

https://github.com/FranciscoSViana/transferflow-api

Frontend:

https://github.com/FranciscoSViana/transferflow-web

Os componentes possuem ciclos de build, testes, documentação
e integração contínua independentes.

## 4. Atendimento aos requisitos

| Requisito | Implementação |
|---|---|
| Java 11 | Implementado |
| API REST Spring Boot | Implementado |
| Conta de origem | Implementado |
| Conta de destino | Implementado |
| Valor da transferência | Implementado |
| Data da transferência | Implementado |
| Data do agendamento | Implementado |
| Cálculo automático da taxa | Implementado |
| Rejeição de taxa inaplicável | Implementado |
| Extrato dos agendamentos | Implementado |
| Banco H2 em memória | Implementado |
| Interface Angular | Implementado |
| Documentação README | Implementado |
| Histórico Git | Implementado |

## 5. Funcionalidades complementares

- Simulação financeira sem persistência.
- Consulta individual de agendamentos.
- Respostas de erro padronizadas.
- Documentação OpenAPI.
- Swagger UI.
- Health check.
- Validação de entrada.
- Infraestrutura Docker.
- Integração contínua.
- Interface responsiva.
- Comprovante de agendamento.

## 6. Regras financeiras

| Antecedência | Taxa fixa | Percentual |
|---|---:|---:|
| 0 dias | R$ 3,00 | 2,5% |
| 1 a 10 dias | R$ 12,00 | 0% |
| 11 a 20 dias | R$ 0,00 | 8,2% |
| 21 a 30 dias | R$ 0,00 | 6,9% |
| 31 a 40 dias | R$ 0,00 | 4,7% |
| 41 a 50 dias | R$ 0,00 | 1,7% |

Os limites das faixas são inclusivos.

Datas anteriores à data atual ou superiores a cinquenta
dias de antecedência não são aceitas.

O cálculo utiliza BigDecimal e arredondamento HALF_UP
para duas casas decimais.

## 7. Contrato REST

| Método | Endpoint | Finalidade |
|---|---|---|
| POST | /api/v1/transfers | Criar agendamento |
| POST | /api/v1/transfers/simulation | Simular transferência |
| GET | /api/v1/transfers | Consultar extrato |
| GET | /api/v1/transfers/{id} | Consultar agendamento |

A documentação detalhada está disponível em API.md.

## 8. Baseline de qualidade

| Componente | Suítes | Testes aprovados |
|---|---:|---:|
| Backend | 26 | 467 |
| Frontend | 27 | 521 |
| Total | 53 | 988 |

Os números correspondem à baseline homologada durante
o desenvolvimento e a integração Docker.

Os testes do backend abrangem:

- Objetos de valor.
- Regras financeiras.
- Casos de uso.
- Persistência.
- Contrato REST.
- Validação.
- Tratamento de erros.
- Configuração CORS.
- Integração Spring Boot.

Os testes do frontend abrangem:

- Serviços.
- Validações.
- Precisão monetária.
- Integração HTTP.
- Componentes.
- Rotas.
- Agendamento.
- Extrato.
- Detalhes.
- Apresentação responsiva.

## 9. Homologação financeira integrada

Durante a homologação integrada foram criados seis
agendamentos de R$ 1.000,00 cada.

| Antecedência | Transferência | Taxa | Total |
|---|---:|---:|---:|
| 0 dias | R$ 1.000,00 | R$ 28,00 | R$ 1.028,00 |
| 10 dias | R$ 1.000,00 | R$ 12,00 | R$ 1.012,00 |
| 20 dias | R$ 1.000,00 | R$ 82,00 | R$ 1.082,00 |
| 30 dias | R$ 1.000,00 | R$ 69,00 | R$ 1.069,00 |
| 40 dias | R$ 1.000,00 | R$ 47,00 | R$ 1.047,00 |
| 50 dias | R$ 1.000,00 | R$ 17,00 | R$ 1.017,00 |
| Total | R$ 6.000,00 | R$ 255,00 | R$ 6.255,00 |

Os seis registros foram preservados durante a substituição
do container frontend.

A atualização frontend não exigiu reinicialização do backend.

Esses registros são dados temporários de homologação,
não dados permanentes distribuídos com o projeto.

## 10. Execução local

Pré-requisitos:

- JDK 11.
- Maven 3.8.6 ou superior, ou Maven Wrapper.
- Porta 8080 disponível.

No IntelliJ IDEA:

1. Abrir o projeto backend pelo pom.xml.
2. Configurar o Project SDK como Java 11.
3. Aguardar a resolução das dependências.
4. Executar TransferflowApiApplication.
5. Acessar o endpoint de health check.

Endereços:

- API: http://localhost:8080/api/v1/transfers
- Health: http://localhost:8080/actuator/health
- Swagger: http://localhost:8080/swagger-ui/index.html
- OpenAPI: http://localhost:8080/v3/api-docs

## 11. Execução integrada com Docker

Os componentes podem ser executados individualmente,
sem obrigatoriedade de Docker Compose.

Para uma instalação nova, criar a rede:

    docker network create transferflow-network

Construir a imagem backend na raiz do repositório:

    docker build -t transferflow-api:local .

Executar o backend:

    docker run -d \
      --name transferflow-api \
      --network transferflow-network \
      -p 127.0.0.1:8080:8080 \
      -e SPRING_PROFILES_ACTIVE=docker \
      -e TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:4201 \
      --memory 768m \
      --cpus 2 \
      --pids-limit 256 \
      --read-only \
      --tmpfs /tmp:rw,nosuid,nodev,size=128m,mode=1777 \
      --cap-drop ALL \
      --security-opt no-new-privileges:true \
      --init \
      transferflow-api:local

Na raiz do repositório frontend:

    docker build -t transferflow-web:local .

Executar o frontend:

    docker run -d \
      --name transferflow-web \
      --network transferflow-network \
      -p 127.0.0.1:4201:8080 \
      -e BACKEND_URL=http://transferflow-api:8080 \
      --memory 128m \
      --cpus 1 \
      --pids-limit 128 \
      --read-only \
      --tmpfs /tmp:rw,nosuid,nodev,size=64m,mode=1777 \
      --cap-drop ALL \
      --security-opt no-new-privileges:true \
      --init \
      transferflow-web:local

Os exemplos acima utilizam sintaxe Bash.

Para PowerShell, executar os comandos em uma única linha
ou utilizar o caractere de continuação correspondente.

Esses comandos destinam-se a uma instalação nova.
Não devem substituir containers existentes com dados
de homologação que precisem ser preservados.

Interface integrada:

http://localhost:4201

## 12. Integração contínua

O pipeline backend executa:

1. Checkout.
2. Configuração do Java 11.
3. Validação estrutural.
4. Build Maven.
5. Testes automatizados.
6. Validação da baseline mínima de 467 testes.
7. Geração de relatórios JaCoCo.
8. Publicação de artefatos.
9. Build Docker.
10. Smoke tests.
11. Limpeza dos containers temporários.

Não existe dependência de infraestrutura cloud para
a execução da avaliação.

## 13. Limitações conhecidas

- Banco de dados volátil.
- Ausência de autenticação.
- Ausência de autorização por titularidade.
- Ausência de idempotência de criação.
- Ausência de execução financeira real.
- Dependências legadas relacionadas à exigência do Java 11.
- Auditoria completa de CVEs não realizada.

A documentação SECURITY.md detalha os controles e
riscos residuais.

## 14. Documentação complementar

- [Arquitetura](ARCHITECTURE.md)
- [Contrato REST](API.md)
- [Regras financeiras](BUSINESS-RULES.md)
- [Decisões arquiteturais](DECISIONS.md)
- [Testes](TESTING.md)
- [Homologação](HOMOLOGATION.md)
- [Docker](DOCKER.md)
- [Integração contínua](CI-CD.md)
- [Segurança](SECURITY.md)

## 15. Critérios de encerramento

- Requisitos funcionais implementados.
- Baseline automatizada preservada.
- Integração backend e frontend homologada.
- Documentação de execução disponível.
- Riscos residuais registrados.
- Últimas alterações publicadas nos repositórios.
- Pipelines finais aprovados.
- Acesso disponibilizado ao avaliador.

A publicação final e a aprovação dos pipelines devem ser
confirmadas após os últimos commits.

## 16. Autor

Francisco Viana

GitHub:

https://github.com/FranciscoSViana

LinkedIn:

https://www.linkedin.com/in/franciscovianadev/
