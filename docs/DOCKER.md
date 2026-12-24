# Conteinerização — TransferFlow API

## 1. Objetivo

Disponibilizar uma forma independente e reproduzível
de compilar, testar e executar o backend TransferFlow.

A execução não depende de Docker Compose,
bancos externos ou serviços em nuvem.

## 2. Arquitetura da imagem

O Dockerfile utiliza dois estágios.

```mermaid
flowchart TD
    Source[Código-fonte]
    Build[Java 11 JDK]
    Maven[Maven Wrapper]
    Tests[Testes automatizados]
    Jar[JAR executável]
    Runtime[Java 11 JRE]
    Container[Container TransferFlow]
    Health[Actuator Health]

    Source --> Build
    Build --> Maven
    Maven --> Tests
    Tests --> Jar
    Jar --> Runtime
    Runtime --> Container
    Container --> Health
```

### Estágio de build

Imagem base:

`eclipse-temurin:11-jdk-jammy`

Responsabilidades:

- Resolver dependências Maven.
- Compilar o código-fonte.
- Executar os testes automatizados.
- Gerar o relatório JaCoCo.
- Empacotar o JAR executável.
- Validar a existência do artefato.

Comando executado:

```bash
./mvnw -B -ntp clean verify
```

### Estágio de runtime

Imagem base:

`eclipse-temurin:11-jre-jammy`

Responsabilidades:

- Executar o JAR.
- Disponibilizar a API HTTP.
- Executar o healthcheck.
- Manter o processo Java com usuário não privilegiado.

O código-fonte e as ferramentas de compilação
não são copiados para a imagem final.

## 3. Pré-requisitos

- Docker Engine com suporte a containers Linux.
- Docker BuildKit.
- Acesso à internet para obtenção das imagens
  e dependências iniciais.

Verificar o ambiente:

```bash
docker version
docker info
docker buildx version
```

## 4. Construção da imagem

Execute na raiz do backend:

```bash
docker build --progress=plain --target runtime -t transferflow-api:local .
```

Para executar uma construção sem reutilizar
as camadas de build:

```bash
docker build --no-cache --progress=plain --target runtime -t transferflow-api:local .
```

Os caches de dependências do BuildKit podem
continuar disponíveis.

Não é necessário compilar previamente o projeto
com o Maven instalado na máquina.

## 5. Execução no Windows PowerShell

```powershell
docker run `
    --detach `
    --name transferflow-api `
    --publish "127.0.0.1:8080:8080" `
    --env SPRING_PROFILES_ACTIVE=docker `
    --env TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200 `
    --read-only `
    --tmpfs "/tmp:rw,nosuid,nodev,size=128m,mode=1777" `
    --cap-drop ALL `
    --security-opt no-new-privileges:true `
    --memory 768m `
    --cpus 2 `
    --pids-limit 256 `
    --init `
    --stop-timeout 30 `
    --log-driver json-file `
    --log-opt max-size=10m `
    --log-opt max-file=3 `
    transferflow-api:local
```

## 6. Execução no Linux

```bash
docker run \
    --detach \
    --name transferflow-api \
    --publish "127.0.0.1:8080:8080" \
    --env SPRING_PROFILES_ACTIVE=docker \
    --env TRANSFERFLOW_CORS_ALLOWED_ORIGINS=http://localhost:4200 \
    --read-only \
    --tmpfs "/tmp:rw,nosuid,nodev,size=128m,mode=1777" \
    --cap-drop ALL \
    --security-opt no-new-privileges:true \
    --memory 768m \
    --cpus 2 \
    --pids-limit 256 \
    --init \
    --stop-timeout 30 \
    --log-driver json-file \
    --log-opt max-size=10m \
    --log-opt max-file=3 \
    transferflow-api:local
```

A publicação em 127.0.0.1 restringe o acesso
à máquina que está executando o Docker.

Caso a porta 8080 esteja ocupada, utilize
outra porta no host, por exemplo:

`127.0.0.1:18080:8080`

## 7. Configurações de ambiente

| Variável | Valor padrão | Finalidade |
|---|---|---|
| SPRING_PROFILES_ACTIVE | docker | Perfil Spring |
| PORT | 8080 | Porta interna |
| TZ | America/Sao_Paulo | Fuso horário |
| LANG | C.UTF-8 | Codificação |
| LC_ALL | C.UTF-8 | Localização |
| TRANSFERFLOW_CORS_ALLOWED_ORIGINS | http://localhost:4200 | Origens autorizadas |
| TRANSFERFLOW_OPENAPI_ENABLED | true | OpenAPI |
| TRANSFERFLOW_SWAGGER_ENABLED | true | Swagger |

O Dockerfile também configura:

```text
-Dfile.encoding=UTF-8
-Duser.timezone=America/Sao_Paulo
-XX:MaxRAMPercentage=70.0
-XX:+ExitOnOutOfMemoryError
```

O percentual de memória configura o limite
de heap da JVM em relação à memória disponível,
não o consumo total do processo.

## 8. Segurança

### Configurações da imagem

- Usuário não root.
- UID e GID 10001.
- Imagem final baseada em JRE.
- Exclusão de arquivos sensíveis do contexto de build.
- Healthcheck integrado.
- Encerramento por SIGTERM.

### Configurações recomendadas de execução

| Configuração | Valor |
|---|---|
| Usuário | 10001:10001 |
| Filesystem raiz | Somente leitura |
| Diretório temporário | tmpfs |
| Linux capabilities | Todas removidas |
| Novos privilégios | Bloqueados |
| Limite de memória | 768 MiB |
| Limite de CPU | 2 |
| Limite de processos | 256 |
| Porta publicada | Loopback |
| Rotação de logs | 3 arquivos de 10 MB |

As restrições de filesystem, capacidades,
memória e CPU são aplicadas pelo comando
de execução, não exclusivamente pelo Dockerfile.

Essas medidas reduzem a superfície de exposição,
mas não tornam a aplicação adequada para produção
financeira sem controles adicionais.

## 9. Healthcheck

Endpoint:

`/actuator/health`

Configuração:

| Parâmetro | Valor |
|---|---|
| Intervalo | 15 segundos |
| Timeout | 5 segundos |
| Período inicial | 60 segundos |
| Tentativas | 5 |

Consultar o estado:

```bash
docker inspect --format "{{.State.Health.Status}}" transferflow-api
```

Resultado esperado após inicialização:

```text
healthy
```

Consultar a API:

```bash
curl http://localhost:8080/actuator/health
```

Resposta esperada:

```json
{
  "status": "UP"
}
```

## 10. Banco de dados

O perfil `docker` utiliza H2 em memória.

```text
jdbc:h2:mem:transferflow;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
```

Características:

- Não exige instalação de banco externo.
- Não utiliza volume de persistência.
- Inicializa a estrutura de dados automaticamente.
- Mantém os registros durante a execução da aplicação.
- Perde os registros quando o processo é encerrado.

A perda dos registros após reinicialização
é esperada e está alinhada ao escopo do desafio.

## 11. Monitoramento

```bash
docker ps
docker logs transferflow-api
docker stats --no-stream transferflow-api
```

Consultar o usuário:

```bash
docker exec transferflow-api id
```

Consultar a versão do Java:

```bash
docker exec transferflow-api java -version
```

## 12. Reinicialização e encerramento

Reiniciar:

```bash
docker restart transferflow-api
```

Encerrar:

```bash
docker stop transferflow-api
```

Remover o container:

```bash
docker rm transferflow-api
```

A imagem permanece disponível após a remoção
do container.

## 13. Evidência da imagem homologada

Imagem local:

`transferflow-api:local`

Identificador da imagem homologada:

```text
sha256:e988072b47903aefe459438ef021987a8097011a8d65e06b7c65bf66ebe2c202
```

A preservação desse identificador foi confirmada
na etapa B05.3.1.

Uma nova construção pode produzir um identificador
diferente, sem representar necessariamente uma regressão.

As imagens base são referenciadas por tags,
não por digests imutáveis.

## 14. Escopo

Não são necessários:

- Docker Compose.
- Docker Hub para publicação da imagem da aplicação.
- Kubernetes.
- Artifact Registry.
- Banco de dados externo.
- Credenciais de cloud.

As imagens base públicas são obtidas de um registry
durante o build.

## 15. Referências internas

- [README](../README.md)
- [Arquitetura](ARCHITECTURE.md)
- [Integração contínua](CI-CD.md)
- [Homologação](HOMOLOGATION.md)