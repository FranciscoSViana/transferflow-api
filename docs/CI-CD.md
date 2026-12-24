# Integração contínua — TransferFlow API

## 1. Objetivo

Automatizar a validação do backend a cada alteração
publicada no repositório.

O pipeline garante a execução dos testes,
a geração dos artefatos e a verificação funcional
da aplicação conteinerizada.

O projeto implementa integração contínua (CI).

Não existe entrega automatizada para um ambiente
externo nem deploy em produção.

## 2. Workflow

Arquivo:

`.github/workflows/backend-ci.yml`

Nome:

`TransferFlow Backend CI`

## 3. Gatilhos

| Evento | Configuração |
|---|---|
| Push | Branch main |
| Pull Request | Destino main |
| Execução manual | workflow_dispatch |

## 4. Ambiente

| Configuração | Valor |
|---|---|
| Runner | Ubuntu 24.04 |
| Java | 11 |
| Distribuição | Eclipse Temurin |
| Build | Maven Wrapper |
| Cache | Maven |
| Timeout | 20 minutos |
| Permissões | contents: read |
| Baseline mínimo | 467 testes |
| Retenção de artefatos | 14 dias |
| Fuso horário | America/Sao_Paulo |

Execuções concorrentes obsoletas do mesmo
workflow e referência são canceladas.

## 5. Fluxo de execução

```mermaid
flowchart TD
    Trigger[Push / Pull Request / Manual]
    Checkout[Checkout]
    Environment[Java 11 e Maven Wrapper]
    Structure[Validação estrutural]
    Build[Maven clean verify]
    Tests{Testes aprovados?}
    Reports[Publicação de relatórios e JAR]
    Docker[Build Docker]
    Smoke[Smoke tests]
    Validation{Homologação aprovada?}
    Success[Pipeline aprovado]
    Failure[Pipeline reprovado]

    Trigger --> Checkout
    Checkout --> Environment
    Environment --> Structure
    Structure --> Build
    Build --> Tests
    Tests -->|Sim| Reports
    Tests -->|Não| Failure
    Reports --> Docker
    Docker --> Smoke
    Smoke --> Validation
    Validation -->|Sim| Success
    Validation -->|Não| Failure
```

## 6. Validação estrutural

O workflow verifica:

- Existência dos arquivos obrigatórios.
- Ausência de arquivos Java vazios.
- Final de linha LF no Maven Wrapper Linux.
- Sintaxe do script Bash.
- Disponibilidade do ambiente Java.

## 7. Build e testes

Comando:

```bash
./mvnw --batch-mode --no-transfer-progress clean verify
```

Após a execução, os relatórios XML do Surefire
são analisados automaticamente.

Critérios:

- Pelo menos 467 testes executados.
- Nenhuma falha.
- Nenhum erro.
- Nenhum teste ignorado.
- Existência dos relatórios de cobertura.
- Existência do JAR executável.

O pipeline não exige uma porcentagem mínima
de cobertura JaCoCo por configuração automática.

## 8. Construção Docker

A imagem utilizada no pipeline é:

`transferflow-api:ci`

O Dockerfile realiza uma compilação independente
com Java 11.

Os testes são executados novamente durante
o estágio de build quando a camada correspondente
não é reutilizada pelo cache.

O objetivo é validar tanto o ambiente do runner
quanto a construção da imagem.

## 9. Smoke tests

Arquivo:

`scripts/ci/smoke-test.sh`

O script executa a imagem sem Docker Compose.

Dependências do runner:

- Docker.
- Bash.
- curl.
- jq.
- GNU date.

### Inicialização

- Criação de container isolado.
- Publicação da porta em loopback.
- Verificação do healthcheck.
- Limites de recursos.

### Segurança

- Usuário não root.
- Filesystem somente leitura.
- Modo privilegiado desabilitado.
- Capacidades Linux removidas.
- Permissões de escrita.

### Infraestrutura

- Actuator Health.
- Actuator Info.
- OpenAPI.
- Swagger.
- Banco inicialmente vazio.

### Funcionalidades

- Simulação de taxa.
- Cálculo financeiro.
- Criação de agendamento.
- Preservação dos zeros iniciais das contas.
- Header Location.
- Consulta individual.
- Consulta de extrato.
- Rejeição de taxa não aplicável.
- Preservação do banco após rejeição.

### CORS

- Origem autorizada.
- Origem não autorizada.

### Reinicialização

- Reinicialização do container.
- Nova verificação de saúde.
- Confirmação da volatilidade do H2.
- Rejeição de consulta a identificador anterior.

### Encerramento

O script utiliza um trap de saída para coletar
as evidências e remover o container criado.

## 10. Artefatos

| Nome | Conteúdo |
|---|---|
| backend-test-reports | Relatórios Surefire |
| backend-jacoco-report | Cobertura HTML e XML |
| backend-jar | JAR e SHA-256 |
| backend-docker-evidence | Logs, inspeções e respostas HTTP |

Os artefatos possuem retenção de 14 dias.

A publicação dos relatórios Surefire e das evidências
Docker é tentada mesmo quando etapas anteriores falham.

A disponibilidade dos demais artefatos depende
do sucesso das etapas correspondentes.

## 11. Execução manual

No GitHub:

1. Acessar o repositório transferflow-api.
2. Selecionar a aba Actions.
3. Selecionar TransferFlow Backend CI.
4. Selecionar Run workflow.
5. Selecionar a branch main.
6. Confirmar a execução.

A opção de execução manual estará disponível
após o workflow ser publicado na branch padrão.

## 12. Segurança do pipeline

- Permissão de leitura do código-fonte.
- Checkout sem persistência de credenciais.
- Nenhuma credencial de cloud.
- Nenhuma credencial de Docker Hub.
- Nenhum segredo de aplicação necessário.
- Nenhum deploy externo.
- Nenhuma publicação de imagem em registry.

As Actions de terceiros são referenciadas
por tags de versão principal.

Como melhoria futura, recomenda-se fixar
as Actions por SHA de commit revisado.

## 13. Homologação preventiva

Etapa B05.2.H1:

| Indicador | Resultado |
|---|---:|
| Verificações executadas | 41 |
| Verificações aprovadas | 41 |
| Verificações reprovadas | 0 |
| Sintaxe Bash | Aprovada |
| JAR homologado | Preservado |
| Imagem Docker | Preservada |

Etapa B05.3.1:

| Indicador | Resultado |
|---|---:|
| Arquivos obrigatórios | 20/20 |
| Arquivos extraídos | 22 |
| Arquivos vazios | 0 |
| Workflows | 1 |
| JAR homologado | Preservado |
| Imagem Docker | Preservada |

A validação preventiva local não substitui
a execução real do GitHub Actions.

O resultado remoto deve ser consultado na aba
Actions do repositório.

## 14. Critérios de aprovação definitiva

- Workflow reconhecido pelo GitHub.
- Ambiente Java 11 configurado.
- Build Maven concluído.
- Baseline de testes aprovado.
- Relatórios publicados.
- Imagem Docker construída.
- Smoke tests aprovados.
- Container de teste removido.
- Workflow finalizado com sucesso.

## 15. Referências internas

- [README](../README.md)
- [Docker](DOCKER.md)
- [Testes](TESTING.md)
- [Homologação](HOMOLOGATION.md)
- [Decisões arquiteturais](DECISIONS.md)