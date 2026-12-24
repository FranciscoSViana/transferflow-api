# Decisões arquiteturais — TransferFlow API

Este documento registra as principais decisões
técnicas adotadas durante o desenvolvimento.

## ADR-001 — Java 11

Status: Aceita.

Contexto:

O desafio técnico exige Java 11.

Decisão:

Utilizar JDK 11 e configurar o Maven para garantir
compatibilidade com essa versão.

Consequências:

- Atendimento ao requisito obrigatório.
- Restrição ao uso de funcionalidades introduzidas
  em versões posteriores do Java.
- Necessidade de selecionar frameworks compatíveis.

## ADR-002 — Spring Boot 2.7.18

Status: Aceita.

Contexto:

Spring Boot 3 e versões posteriores exigem
versões mais recentes do Java.

Decisão:

Utilizar Spring Boot 2.7.18.

Consequências:

- Compatibilidade com Java 11.
- Utilização das APIs javax.
- Necessidade de reconhecer o encerramento da
  manutenção comunitária regular dessa versão.

Uma aplicação destinada à produção deveria
reavaliar essa restrição e utilizar versões
com suporte de segurança adequado.

## ADR-003 — Arquitetura hexagonal

Status: Aceita.

Contexto:

As regras financeiras precisam ser testáveis
e independentes da infraestrutura.

Decisão:

Separar domínio, aplicação e infraestrutura,
utilizando portas e adaptadores.

Consequências:

- Menor acoplamento tecnológico.
- Testabilidade das regras financeiras.
- Substituição facilitada dos adaptadores.
- Maior quantidade de classes de integração
  em comparação com um CRUD convencional.

## ADR-004 — Monólito modular

Status: Aceita.

Contexto:

O desafio possui um domínio funcional delimitado.

Decisão:

Utilizar uma aplicação única organizada
por responsabilidade e funcionalidade.

Consequências:

- Execução simplificada.
- Menor complexidade operacional.
- Ausência de comunicação distribuída.
- Possibilidade de evolução futura, caso
  novos requisitos justifiquem a separação.

## ADR-005 — BigDecimal

Status: Aceita.

Contexto:

Valores financeiros exigem precisão decimal.

Decisão:

Utilizar BigDecimal e arredondamento HALF_UP.

Consequências:

- Evita imprecisões típicas de float e double.
- Exige tratamento explícito de escala.
- Garante consistência nos cálculos monetários.

## ADR-006 — Clock e LocalDate

Status: Aceita.

Contexto:

As taxas dependem da diferença entre datas.

Decisão:

Utilizar LocalDate para datas de negócio
e injetar java.time.Clock.

Fuso horário: America/Sao_Paulo.

Consequências:

- Testes determinísticos.
- Independência do relógio do sistema nos testes.
- Comportamento temporal explícito.

## ADR-007 — H2 em memória

Status: Aceita.

Contexto:

O desafio solicita um banco em memória.

Decisão:

Utilizar H2 com Spring Data JPA.

Consequências:

- Não exige instalação de banco externo.
- Facilita a execução pelo avaliador.
- Os registros são descartados após o encerramento.
- Não fornece persistência durável.

## ADR-008 — Identificador UUID

Status: Aceita.

Contexto:

O agendamento precisa de identificação única.

Decisão:

Gerar UUID no domínio e persistir sua
representação textual.

Consequências:

- Identificação independente do banco.
- Facilidade de exposição por contratos REST.
- Compatibilidade com a recuperação de registros
  pelo Hibernate e pelo H2.

## ADR-009 — Preservação da taxa histórica

Status: Aceita.

Contexto:

A taxa depende da data em que o agendamento
foi realizado.

Decisão:

Persistir a taxa calculada no cadastro.

Consequências:

- Consultas não recalculam taxas históricas.
- Alterações futuras nas regras não modificam
  automaticamente agendamentos anteriores.

## ADR-010 — Simulação independente

Status: Aceita.

Contexto:

O consumidor pode precisar visualizar o custo
antes de confirmar o agendamento.

Decisão:

Disponibilizar um endpoint de simulação
sem acesso ao repositório.

Consequências:

- Nenhum registro é criado pela simulação.
- O backend permanece responsável pelo cálculo.
- A criação recalcula a taxa definitiva.

## ADR-011 — Tratamento centralizado de erros

Status: Aceita.

Contexto:

O consumidor precisa identificar erros
de forma consistente.

Decisão:

Utilizar tratamento global de exceções e
contratos estruturados de erro.

Consequências:

- Padronização das respostas.
- Menor exposição de detalhes internos.
- Integração facilitada com o frontend.

## ADR-012 — Ausência de autenticação

Status: Aceita para o escopo do desafio.

Contexto:

O desafio não solicita autenticação,
autorização ou segregação por usuário.

Decisão:

Não introduzir Spring Security, JWT ou
gerenciamento de usuários.

Consequências:

- Execução simplificada.
- Menor complexidade.
- A API não deve ser utilizada como serviço
  financeiro real exposto publicamente.

CORS não é um mecanismo de autenticação.

## ADR-013 — Repositórios independentes

Status: Aceita.

Contexto:

Backend e frontend possuem tecnologias,
dependências e ciclos de entrega diferentes.

Decisão:

Manter transferflow-api e transferflow-web
em repositórios independentes.

Consequências:

- Históricos de commits independentes.
- Builds independentes.
- Pipelines independentes.
- Necessidade de documentar os contratos
  de integração entre as aplicações.

## ADR-014 — OpenAPI e Swagger

Status: Aceita.

Contexto:

O avaliador e o frontend precisam conhecer
os contratos REST.

Decisão:

Utilizar Springdoc OpenAPI compatível
com Spring Boot 2.7.

Consequências:

- Documentação interativa.
- Facilidade de exploração dos endpoints.
- Contratos verificáveis por testes.

## ADR-015 — Estratégia de qualidade

Status: Aceita.

Contexto:

O desafio avalia qualidade e eficiência
da implementação.

Decisão:

Utilizar testes unitários, testes de integração,
testes de contratos e homologação funcional.

Consequências:

- Maior confiança em alterações.
- Identificação antecipada de regressões.
- Evidências reproduzíveis de qualidade.

## ADR-016 — Nomenclatura

Status: Aceita.

Decisão:

Utilizar inglês nos identificadores de código,
pacotes e contratos JSON.

Utilizar português nas mensagens de negócio,
documentação e descrições de commits.

Consequências:

- Consistência com convenções de desenvolvimento.
- Facilidade de leitura para o avaliador.
- Separação entre linguagem técnica e comunicação.

## ADR-017 — Validações complementares

Status: Aceita.

Contexto:

O desafio define os dados essenciais, mas não
detalha todas as restrições de entrada.

Decisão:

Adotar as seguintes regras complementares:

- Contas com exatamente dez dígitos.
- Origem diferente do destino.
- Valores positivos.
- Até duas casas decimais.
- Rejeição de datas passadas.
- Arredondamento monetário explícito.

Consequências:

- Maior consistência dos agendamentos.
- Comportamento previsível para entradas inválidas.
- Necessidade de documentar que essas restrições
  complementam o enunciado original.

## ADR-018 — Conteinerização e integração contínua

Status: Planejada.

Decisão proposta:

Utilizar Docker para empacotamento e
GitHub Actions para integração contínua.

A implementação e homologação serão realizadas
na fase B05.

Essa decisão não representa uma funcionalidade
já entregue na fase B04.