
# Segurança — TransferFlow API

## 1. Objetivo

Este documento apresenta os controles de segurança implementados,
as limitações conhecidas e os riscos residuais do TransferFlow API.

O projeto foi desenvolvido para uma avaliação técnica de
desenvolvimento Java, com execução em ambiente local e controlado.

Não representa uma plataforma bancária autorizada a executar
transferências financeiras reais.

## 2. Contexto tecnológico

| Tecnologia | Versão |
|---|---|
| Java | 11 |
| Spring Boot | 2.7.18 |
| Spring Framework | 5.3.31 |
| Tomcat Embedded | 9.0.83 |
| Hibernate | 5.6.15.Final |
| Jackson | 2.13.5 |
| H2 | 2.1.214 |
| Springdoc OpenAPI | 1.8.0 |
| Logback | 1.2.12 |
| SnakeYAML | 1.30 |

A utilização do Java 11 é uma exigência da avaliação técnica.

O Spring Boot 2.7.18 foi escolhido pela compatibilidade com
essa versão do Java.

A linha Spring Boot 2.7 não recebe manutenção comunitária regular.
Essa limitação deve ser considerada antes de qualquer utilização
em ambiente produtivo.

## 3. Validação de entrada

A aplicação implementa:

- Validação de campos obrigatórios.
- Validação de contas com exatamente dez dígitos.
- Preservação dos zeros à esquerda.
- Rejeição de contas de origem e destino iguais.
- Validação de valores monetários positivos.
- Limitação da precisão monetária.
- Validação das datas de transferência.
- Rejeição de datas anteriores à data atual.
- Rejeição de agendamentos sem taxa aplicável.
- Rejeição de propriedades JSON desconhecidas.
- Validação dos identificadores dos agendamentos.

As validações do frontend não substituem as validações
executadas pelo backend.

## 4. Integridade financeira

O backend é responsável pelo cálculo definitivo das taxas.

Os valores financeiros utilizam BigDecimal, evitando erros
decorrentes da representação binária de números decimais.

A data de agendamento é determinada pelo servidor.

Os valores calculados são persistidos juntamente com o
agendamento, evitando recálculos históricos indevidos.

A simulação financeira não gera registros no banco de dados.

## 5. Política CORS

A aplicação utiliza uma lista explícita de origens autorizadas.

A origem padrão é:

    http://localhost:4200

Para execução integrada com o frontend Docker na porta 4201,
utilizar a variável de ambiente:

    TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:4201

Características da configuração:

- Origens HTTP e HTTPS explícitas.
- Métodos GET, POST e OPTIONS.
- Cabeçalhos Content-Type e Accept.
- Exposição do cabeçalho Location.
- Credenciais CORS desabilitadas.
- Cache de preflight de 3600 segundos.
- Ausência de autorização global por wildcard.

Origens não autorizadas devem ser rejeitadas.

CORS não constitui um mecanismo de autenticação ou autorização
de usuários e não impede chamadas realizadas por clientes
que não sejam navegadores.

## 6. Tratamento de erros

A API utiliza respostas de erro padronizadas.

As respostas não devem expor:

- Stack traces.
- Detalhes internos de exceções.
- Credenciais.
- Configurações sensíveis.
- Informações internas desnecessárias.

Erros de validação apresentam informações suficientes para
a correção da requisição pelo consumidor da API.

## 7. Persistência

O banco H2 é utilizado em memória, conforme exigência
da avaliação técnica.

O console administrativo do H2 permanece desabilitado.

A persistência utiliza Spring Data JPA e Hibernate.

Os dados são voláteis e serão perdidos quando o processo
da aplicação for encerrado ou reiniciado.

Não utilizar dados bancários reais nesse ambiente.

## 8. Monitoramento

Os endpoints Actuator disponibilizados são:

- /actuator/health
- /actuator/info

Os detalhes internos do health check não são expostos.

O registro de parâmetros SQL pelo Hibernate permanece
desabilitado.

## 9. OpenAPI e Swagger

A documentação interativa é disponibilizada nos ambientes
de desenvolvimento e avaliação.

No perfil Docker, sua disponibilidade pode ser controlada por:

    TRANSFERFLOW_OPENAPI_ENABLED
    TRANSFERFLOW_SWAGGER_ENABLED

Para ambientes com exposição externa, a documentação deve
ser protegida ou desabilitada conforme a política adotada.

## 10. Segurança Docker

A imagem utiliza build multi-stage.

O container de execução utiliza:

- Java Runtime Environment 11.
- Usuário não privilegiado UID 10001.
- Health check HTTP.
- Encerramento controlado por SIGTERM.
- Configuração explícita de timezone.
- Limitação percentual da memória utilizada pela JVM.

Os procedimentos de homologação também aplicam:

- Filesystem raiz somente leitura.
- Diretório temporário em tmpfs.
- Remoção das capacidades Linux.
- no-new-privileges.
- Limitação de memória.
- Limitação de CPU.
- Limitação de processos.
- Publicação de portas em loopback.

Essas proteções reduzem a superfície de exposição, mas não
substituem uma análise de vulnerabilidades das imagens.

## 11. Segurança da integração contínua

O GitHub Actions utiliza:

- Permissão contents: read.
- Checkout sem persistência de credenciais.
- Validação da versão do Java.
- Compilação e testes automatizados.
- Validação da quantidade mínima de testes.
- Geração de relatórios Surefire e JaCoCo.
- Build Docker.
- Smoke tests em containers isolados.
- Remoção dos containers temporários.

O pipeline não realiza deploy externo.

## 12. Auditoria de dependências

Em 24/12/2026 foi realizada a extração da árvore completa
de dependências Maven.

Resultado:

- Resolução de dependências concluída.
- Build da consulta Maven aprovado.
- Dependências diretas e transitivas identificadas.
- Java 11 preservado.
- Nenhuma atualização indiscriminada realizada.

A execução de dependency:tree não constitui uma auditoria
de vulnerabilidades.

Não foi realizada, nessa etapa, uma varredura completa
de CVEs das dependências Java ou das imagens Docker.

Portanto, não é possível declarar ausência de vulnerabilidades.

## 13. Riscos residuais

| Risco | Tratamento |
|---|---|
| Spring Boot 2.7 sem manutenção comunitária regular | Restrição tecnológica da avaliação |
| Dependências transitivas legadas | Auditoria e atualização controlada futura |
| Ausência de autenticação | Execução local e controlada |
| Ausência de autorização por titularidade | Fora do escopo da avaliação |
| Ausência de idempotência | Não realizar retries automáticos de criação |
| Banco H2 volátil | Requisito explícito da avaliação |
| Ausência de auditoria completa de CVEs | Não autorizar exposição produtiva |
| Imagens base com tags mutáveis | Fixação por digest em evolução futura |
| Ausência de rate limiting | Necessário antes de exposição pública |

## 14. Recomendações para evolução produtiva

Antes de uma eventual implantação real, considerar:

1. Migração para uma versão suportada do Java e Spring Boot.
2. Análise de composição de software — SCA.
3. Varredura de vulnerabilidades das imagens Docker.
4. Geração de SBOM.
5. Autenticação e autorização.
6. Controle de titularidade das contas.
7. Persistência em banco de dados durável.
8. Idempotência das operações.
9. Rate limiting.
10. TLS e gerenciamento seguro de credenciais.
11. Auditoria de operações financeiras.
12. Monitoramento e resposta a incidentes.
13. Testes de segurança e análise de ameaças.

## 15. Conclusão

O TransferFlow implementa controles de segurança proporcionais
ao escopo da avaliação técnica.

A aprovação funcional e dos testes automatizados não equivale
a uma certificação de segurança.

A aplicação deve permanecer restrita a ambientes de
desenvolvimento, demonstração e avaliação até que os riscos
residuais sejam devidamente tratados.
