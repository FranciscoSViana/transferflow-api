# Homologação — TransferFlow API

## 1. Identificação

| Informação | Valor |
|---|---|
| Projeto | TransferFlow API |
| Fase | B04.H |
| Data | 24/12/2026 |
| Versão | 0.0.1-SNAPSHOT |
| Java | 11.0.33.0.3 |
| Spring Boot | 2.7.18 |
| Profile | local |
| Porta | 18080 |
| Banco | H2 em memória |
| Resultado | APROVADA |

## 2. Objetivo

Validar o comportamento funcional do artefato
executável previamente aprovado na fase B04.6.H2.

A homologação foi realizada por requisições HTTP
reais contra o Tomcat embarcado.

Não houve recompilação do projeto.

## 3. Artefato

```text
transferflow-api-0.0.1-SNAPSHOT.jar
```

SHA-256:

```text
D8363A7CCB4EE799B3F6B30AD6A57CD48CBD2A578553631F398205058C7526C4
```

O hash foi validado antes e depois da homologação.

Esse hash identifica especificamente o artefato
utilizado nesta execução.

Uma recompilação posterior pode produzir um
artefato com hash diferente.

## 4. Resultado consolidado

| Indicador | Resultado |
|---|---:|
| Baseline automatizado | 467 |
| Requisições HTTP | 68 |
| Simulações aprovadas | 13 |
| Agendamentos aprovados | 11 |
| Consultas individuais | 11 |
| Rejeições aprovadas | 17 |
| Inicializações do JAR | 2 |
| Verificações aprovadas | 480 |
| Verificações reprovadas | 0 |
| Tempo total | 56,81 segundos |

## 5. Validação financeira

| Antecedência | Valor | Taxa | Total |
|---:|---:|---:|---:|
| 0 | 1.000,00 | 28,00 | 1.028,00 |
| 1 | 1.000,00 | 12,00 | 1.012,00 |
| 10 | 1.000,00 | 12,00 | 1.012,00 |
| 11 | 1.000,00 | 82,00 | 1.082,00 |
| 20 | 1.000,00 | 82,00 | 1.082,00 |
| 21 | 1.000,00 | 69,00 | 1.069,00 |
| 30 | 1.000,00 | 69,00 | 1.069,00 |
| 31 | 1.000,00 | 47,00 | 1.047,00 |
| 40 | 1.000,00 | 47,00 | 1.047,00 |
| 41 | 1.000,00 | 17,00 | 1.017,00 |
| 50 | 1.000,00 | 17,00 | 1.017,00 |

Valores em reais.

### Consolidação

| Indicador | Valor |
|---|---:|
| Valor agendado | R$ 11.000,00 |
| Total de taxas | R$ 482,00 |
| Total geral | R$ 11.482,00 |

## 6. Infraestrutura

| Componente | Resultado |
|---|---|
| Tomcat | Aprovado |
| Hibernate | Aprovado |
| HikariCP | Aprovado |
| H2 | Aprovado |
| Actuator health | UP |
| Actuator info | Aprovado |
| OpenAPI | Aprovado |
| Swagger UI | Aprovado |
| Recursos JavaScript do Swagger | Aprovado |
| CORS autorizado | Aprovado |
| CORS não autorizado | Aprovado |

## 7. Inicializações

| Execução | Tempo de startup |
|---|---:|
| Primeira | 15,664 segundos |
| Segunda | 12,409 segundos |

Ambas utilizaram Java 11, profile local e porta 18080.

Os processos iniciados pela homologação foram
encerrados ao término das verificações.

## 8. Rejeições funcionais

Foram validados os seguintes comportamentos:

- Ausência de taxa aplicável.
- Data passada.
- Contas iguais.
- Conta inválida.
- Valor igual a zero.
- Precisão monetária inválida.
- Campos controlados pelo servidor.
- JSON malformado.
- UUID inválido.
- UUID inexistente.
- Rota inexistente.
- Método HTTP não permitido.
- Content-Type incompatível.
- Accept incompatível.

As rejeições não produziram novos registros.

## 9. Precisão financeira

Foi confirmado o arredondamento HALF_UP.

Também foi confirmada a possibilidade de uma taxa
aplicável resultar em R$ 0,00 após arredondamento.

## 10. Persistência em memória

A primeira execução iniciou com banco vazio.

Foram criados 11 agendamentos e consultados
individualmente.

Após reiniciar a aplicação:

- O extrato voltou a ficar vazio.
- Os identificadores anteriores deixaram de existir.
- A consulta de um registro anterior retornou 404.

Esse comportamento corresponde ao requisito de
utilização de banco em memória.

## 11. Observações dos logs

Foi registrado um aviso relacionado à tentativa
intencional de acessar uma rota inexistente.

```text
No mapping for GET /api/v1/recurso-inexistente
```

O aviso corresponde ao cenário de homologação
de HTTP 404 e não representa falha funcional.

## 12. Evidências

A execução original produziu:

- homologacao.txt
- application-1.stdout.log
- application-2.stdout.log

Os resultados relevantes foram consolidados
neste documento.

Os arquivos brutos de execução não são necessários
para iniciar a aplicação e não precisam ser
versionados no repositório.

## 13. Limitações da homologação

A execução não constitui:

- Teste de carga.
- Teste de estresse.
- Auditoria completa de segurança.
- Teste de alta disponibilidade.
- Teste de graceful shutdown.
- Certificação para uso bancário real.

A homologação de containers será realizada
separadamente na fase B05.

## 14. Parecer

HOMOLOGAÇÃO FUNCIONAL APROVADA.

Todos os critérios funcionais executados na
fase B04.H foram atendidos.

O projeto está apto a prosseguir para
versionamento, conteinerização e integração contínua.