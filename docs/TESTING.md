# Estratégia de testes — TransferFlow API

## 1. Objetivo

Garantir a consistência das regras financeiras,
dos casos de uso, da persistência e dos contratos
HTTP da aplicação.

## 2. Ferramentas

- JUnit 5
- Mockito
- Spring Boot Test
- MockMvc
- Spring Data JPA Test
- H2 Database
- Maven Surefire
- JaCoCo

## 3. Níveis de teste

### Testes de domínio

Validam:

- Números de conta.
- Valores monetários.
- Faixas de cobrança.
- Limites de antecedência.
- Arredondamento.
- Criação de agendamentos.
- Restauração de registros históricos.
- Datas e regras temporais.

Os testes de domínio não dependem do Spring.

### Testes de aplicação

Validam:

- Criação de agendamentos.
- Consulta individual.
- Consulta de extrato.
- Simulação financeira.
- Interação com portas de saída.
- Rejeições de negócio.

Mockito é utilizado para isolamento das dependências
nos testes unitários aplicáveis.

### Testes de persistência

Validam:

- Mapeamento entre domínio e entidades.
- Persistência de agendamentos.
- Recuperação por UUID.
- Precisão monetária.
- Preservação de contas.
- Preservação das taxas históricas.

### Testes REST

Validam:

- Contratos de entrada e saída.
- Bean Validation.
- Códigos HTTP.
- Headers.
- Serialização JSON.
- Tratamento de exceções.

### Testes de integração

Validam o fluxo completo entre controller,
casos de uso, domínio e persistência H2.

Os testes HTTP de integração utilizam a
infraestrutura real da aplicação, sem mocks
dos casos de uso.

### Testes de configuração

Validam:

- Inicialização do contexto Spring.
- Actuator.
- CORS.
- OpenAPI.
- Contratos documentados.
- Tratamento centralizado de erros.

## 4. Determinismo

A aplicação utiliza java.time.Clock.

Os testes podem fornecer um relógio fixo para
garantir resultados reproduzíveis.

Isso evita dependência da data e do horário
em que a suíte é executada.

## 5. Isolamento

O profile teste utiliza configuração própria
e banco H2 em memória.

As suítes que necessitam de isolamento adicional
utilizam bancos em memória específicos.

Os testes não dependem de serviços externos,
credenciais de produção ou acesso à internet
durante sua execução, após as dependências
necessárias estarem disponíveis.

## 6. Execução

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux ou macOS:

```bash
./mvnw clean verify
```

Executar uma suíte específica:

```powershell
.\mvnw.cmd test "-Dtest=TransferFeeCalculatorTest"
```

## 7. Relatórios

### Maven Surefire

```text
target/surefire-reports/
```

### JaCoCo HTML

```text
target/site/jacoco/index.html
```

### JaCoCo XML

```text
target/site/jacoco/jacoco.xml
```

### Artefato executável

```text
target/transferflow-api-0.0.1-SNAPSHOT.jar
```

## 8. Evolução dos testes

| Etapa | Testes aprovados |
|---|---:|
| B01 | 2 |
| B02 | 93 |
| B03 | 166 |
| B04.1 | 211 |
| B04.2 | 250 |
| B04.3 | 285 |
| B04.4 | 325 |
| B04.4.3 | 370 |
| B04.5 | 426 |
| B04.6.H2 | 467 |

## 9. Baseline homologado

Data: 24/12/2026.

- Testes automatizados: 467.
- Testes aprovados: 467.
- Falhas: 0.
- Erros: 0.
- Testes ignorados: 0.

A cobertura deve ser consultada no relatório JaCoCo
gerado pela execução correspondente.

Não se deve confundir cobertura de pacotes críticos
com cobertura global da aplicação.

## 10. Homologação funcional

Além dos testes automatizados, foi executada
uma homologação do JAR empacotado.

Resultados:

- 68 requisições HTTP reais.
- 480 verificações funcionais aprovadas.
- Nenhuma verificação funcional reprovada.

Essas verificações não são contabilizadas como
novos testes JUnit.

## 11. Critérios de aprovação

Uma alteração deve ser considerada aprovada quando:

- O projeto compila com Java 11.
- Os testes automatizados são aprovados.
- Não existem falhas ou erros inesperados.
- Os contratos REST permanecem consistentes.
- As regras financeiras permanecem corretas.
- O artefato executável é gerado.
- As regressões relevantes são verificadas.

A cobertura de código é um indicador complementar,
não uma garantia isolada de qualidade.