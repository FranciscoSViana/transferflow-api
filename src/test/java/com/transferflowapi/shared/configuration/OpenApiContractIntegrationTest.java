package com.transferflowapi.shared.configuration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(
        properties = {
                "springdoc.api-docs.enabled=true",
                "springdoc.swagger-ui.enabled=false",
                "spring.datasource.url=jdbc:h2:mem:transferflow_openapi_teste;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE"
        }
)
@AutoConfigureMockMvc
@ActiveProfiles("teste")
@DisplayName("Integração dos contratos OpenAPI")
class OpenApiContractIntegrationTest {

    private static final String BASE_PATH =
            "/api/v1/transfers";

    private static final String SIMULATION_PATH =
            BASE_PATH + "/simulation";

    private static final String FIND_PATH =
            BASE_PATH + "/{id}";

    private static final String SCHEMA_REFERENCE =
            "#/components/schemas/";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode document;

    @BeforeEach
    void setUp() throws Exception {

        String response = mockMvc.perform(
                        get("/v3/api-docs")
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        document = objectMapper.readTree(response);
    }

    @Test
    @DisplayName("Deve disponibilizar documento OpenAPI 3")
    void shouldExposeOpenApiDocument() {

        assertThat(document.path("openapi").asText())
                .startsWith("3.");
    }

    @Test
    @DisplayName("Deve documentar título e versão da API")
    void shouldExposeApiMetadata() {

        JsonNode info = document.path("info");

        assertThat(info.path("title").asText())
                .isEqualTo("TransferFlow API");

        assertThat(info.path("version").asText())
                .isEqualTo("v1");

        assertThat(info.path("description").asText())
                .contains("transferências financeiras");
    }

    @Test
    @DisplayName("Deve documentar somente os caminhos da API financeira")
    void shouldExposeOnlyFinancialPaths() {

        List<String> paths = fieldNames(
                document.path("paths")
        );

        assertThat(paths)
                .containsExactlyInAnyOrder(
                        BASE_PATH,
                        FIND_PATH,
                        SIMULATION_PATH
                );
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/transfers,post,createTransfer",
            "/api/v1/transfers,get,listTransfers",
            "/api/v1/transfers/{id},get,findTransfer",
            "/api/v1/transfers/simulation,post,simulateTransferFee"
    })
    @DisplayName("Deve documentar as quatro operações financeiras")
    void shouldDocumentOperation(
            String path,
            String method,
            String operationId
    ) {

        JsonNode operation = operation(path, method);

        assertThat(operation.isMissingNode())
                .isFalse();

        assertThat(operation.path("operationId").asText())
                .isEqualTo(operationId);

        assertThat(operation.path("summary").asText())
                .isNotBlank();

        assertThat(operation.path("description").asText())
                .isNotBlank();

        assertThat(operation.path("tags").get(0).asText())
                .isEqualTo("Transferências");
    }

    @Test
    @DisplayName("Deve documentar requisição de agendamento")
    void shouldDocumentCreateTransferRequest() {

        JsonNode requestBody = operation(BASE_PATH, "post")
                .path("requestBody");

        assertThat(requestBody.path("required").asBoolean())
                .isTrue();

        assertThat(
                requestBody.path("content")
                        .path("application/json")
                        .path("schema")
                        .path("$ref")
                        .asText()
        ).isEqualTo(
                SCHEMA_REFERENCE + "CreateTransferRequest"
        );
    }

    @Test
    @DisplayName("Deve documentar requisição de simulação")
    void shouldDocumentSimulationRequest() {

        JsonNode requestBody =
                operation(SIMULATION_PATH, "post")
                        .path("requestBody");

        assertThat(requestBody.path("required").asBoolean())
                .isTrue();

        assertThat(
                requestBody.path("content")
                        .path("application/json")
                        .path("schema")
                        .path("$ref")
                        .asText()
        ).isEqualTo(
                SCHEMA_REFERENCE + "SimulateTransferFeeRequest"
        );
    }

    @Test
    @DisplayName("Deve documentar somente os campos permitidos no agendamento")
    void shouldDocumentCreateRequestFields() {

        JsonNode schema = schema("CreateTransferRequest");

        assertThat(fieldNames(schema.path("properties")))
                .containsExactlyInAnyOrder(
                        "sourceAccount",
                        "destinationAccount",
                        "transferAmount",
                        "transferDate"
                );

        assertThat(textValues(schema.path("required")))
                .containsExactlyInAnyOrder(
                        "sourceAccount",
                        "destinationAccount",
                        "transferAmount",
                        "transferDate"
                );
    }

    @Test
    @DisplayName("Deve documentar somente os campos permitidos na simulação")
    void shouldDocumentSimulationRequestFields() {

        JsonNode schema =
                schema("SimulateTransferFeeRequest");

        assertThat(fieldNames(schema.path("properties")))
                .containsExactlyInAnyOrder(
                        "transferAmount",
                        "transferDate"
                );

        assertThat(textValues(schema.path("required")))
                .containsExactlyInAnyOrder(
                        "transferAmount",
                        "transferDate"
                );
    }

    @ParameterizedTest
    @CsvSource({
            "sourceAccount,0001234567",
            "destinationAccount,9876543210"
    })
    @DisplayName("Deve documentar contas bancárias como strings de dez dígitos")
    void shouldDocumentAccountConstraints(
            String field,
            String example
    ) {

        JsonNode property = schema("CreateTransferRequest")
                .path("properties")
                .path(field);

        assertThat(property.path("type").asText())
                .isEqualTo("string");

        assertThat(property.path("pattern").asText())
                .isEqualTo("[0-9]{10}");

        assertThat(property.path("minLength").asInt())
                .isEqualTo(10);

        assertThat(property.path("maxLength").asInt())
                .isEqualTo(10);

        assertThat(property.path("example").asText())
                .isEqualTo(example);
    }

    @ParameterizedTest
    @CsvSource({
            "CreateTransferRequest",
            "SimulateTransferFeeRequest"
    })
    @DisplayName("Deve documentar valores monetários positivos")
    void shouldDocumentMonetaryConstraints(
            String schemaName
    ) {

        JsonNode property = schema(schemaName)
                .path("properties")
                .path("transferAmount");

        assertThat(property.path("type").asText())
                .isEqualTo("number");

        assertThat(property.path("minimum").decimalValue())
                .isEqualByComparingTo("0.01");

        assertThat(property.path("multipleOf").decimalValue())
                .isEqualByComparingTo("0.01");
    }

    @ParameterizedTest
    @CsvSource({
            "CreateTransferRequest,transferDate",
            "SimulateTransferFeeRequest,transferDate",
            "TransferResponse,transferDate",
            "TransferResponse,scheduleDate",
            "TransferFeeSimulationResponse,transferDate",
            "TransferFeeSimulationResponse,scheduleDate"
    })
    @DisplayName("Deve documentar datas no formato ISO")
    void shouldDocumentDateFormat(
            String schemaName,
            String field
    ) {

        JsonNode property = schema(schemaName)
                .path("properties")
                .path(field);

        assertThat(property.path("type").asText())
                .isEqualTo("string");

        assertThat(property.path("format").asText())
                .isEqualTo("date");
    }

    @Test
    @DisplayName("Deve documentar resposta 201 e cabeçalho Location")
    void shouldDocumentCreatedResponse() {

        JsonNode response = response(
                BASE_PATH,
                "post",
                "201"
        );

        assertThat(
                response.path("headers")
                        .path("Location")
                        .path("schema")
                        .path("format")
                        .asText()
        ).isEqualTo("uri");

        assertThat(
                response.path("content")
                        .path("application/json")
                        .path("schema")
                        .path("$ref")
                        .asText()
        ).isEqualTo(
                SCHEMA_REFERENCE + "TransferResponse"
        );
    }

    @Test
    @DisplayName("Deve documentar extrato como uma lista de transferências")
    void shouldDocumentListResponse() {

        JsonNode responseSchema = response(
                BASE_PATH,
                "get",
                "200"
        ).path("content")
                .path("application/json")
                .path("schema");

        assertThat(responseSchema.path("type").asText())
                .isEqualTo("array");

        assertThat(
                responseSchema.path("items")
                        .path("$ref")
                        .asText()
        ).isEqualTo(
                SCHEMA_REFERENCE + "TransferResponse"
        );
    }

    @Test
    @DisplayName("Deve documentar identificador UUID")
    void shouldDocumentTransferIdentifier() {

        JsonNode property = schema("TransferResponse")
                .path("properties")
                .path("id");

        assertThat(property.path("type").asText())
                .isEqualTo("string");

        assertThat(property.path("format").asText())
                .isEqualTo("uuid");

        JsonNode parameters = operation(FIND_PATH, "get")
                .path("parameters");

        assertThat(parameters.size())
                .isEqualTo(1);

        JsonNode parameter = parameters.get(0);

        assertThat(parameter.path("name").asText())
                .isEqualTo("id");

        assertThat(parameter.path("in").asText())
                .isEqualTo("path");

        assertThat(parameter.path("required").asBoolean())
                .isTrue();

        assertThat(
                parameter.path("schema")
                        .path("format")
                        .asText()
        ).isEqualTo("uuid");
    }

    @Test
    @DisplayName("Deve documentar todos os campos do agendamento")
    void shouldDocumentTransferResponseFields() {

        assertThat(
                fieldNames(
                        schema("TransferResponse")
                                .path("properties")
                )
        ).containsExactlyInAnyOrder(
                "id",
                "sourceAccount",
                "destinationAccount",
                "transferAmount",
                "feeAmount",
                "totalAmount",
                "transferDate",
                "scheduleDate"
        );
    }

    @Test
    @DisplayName("Deve documentar todos os componentes da simulação")
    void shouldDocumentSimulationResponseFields() {

        JsonNode properties =
                schema("TransferFeeSimulationResponse")
                        .path("properties");

        assertThat(fieldNames(properties))
                .containsExactlyInAnyOrder(
                        "transferAmount",
                        "feeAmount",
                        "totalAmount",
                        "fixedFee",
                        "percentageRate",
                        "daysInAdvance",
                        "transferDate",
                        "scheduleDate"
                );

        assertThat(
                properties.path("percentageRate")
                        .path("example")
                        .decimalValue()
        ).isEqualByComparingTo("0.025");

        assertThat(
                properties.path("daysInAdvance")
                        .path("maximum")
                        .asInt()
        ).isEqualTo(50);
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/transfers,post,400",
            "/api/v1/transfers,post,415",
            "/api/v1/transfers,post,422",
            "/api/v1/transfers,post,500",
            "/api/v1/transfers,get,500",
            "/api/v1/transfers/{id},get,400",
            "/api/v1/transfers/{id},get,404",
            "/api/v1/transfers/{id},get,500",
            "/api/v1/transfers/simulation,post,400",
            "/api/v1/transfers/simulation,post,415",
            "/api/v1/transfers/simulation,post,422",
            "/api/v1/transfers/simulation,post,500"
    })
    @DisplayName("Deve documentar respostas de erro como Problem Details")
    void shouldDocumentProblemDetailsResponse(
            String path,
            String method,
            String responseCode
    ) {

        JsonNode response = response(
                path,
                method,
                responseCode
        );

        assertThat(response.isMissingNode())
                .isFalse();

        assertThat(
                response.path("content")
                        .path("application/problem+json")
                        .path("schema")
                        .path("$ref")
                        .asText()
        ).isEqualTo(
                SCHEMA_REFERENCE + "ApiErrorResponse"
        );
    }

    @ParameterizedTest
    @CsvSource({
            "/api/v1/transfers,post",
            "/api/v1/transfers,get",
            "/api/v1/transfers/{id},get",
            "/api/v1/transfers/simulation,post"
    })
    @DisplayName("Deve documentar resposta 406 sem corpo")
    void shouldDocumentNotAcceptableWithoutBody(
            String path,
            String method
    ) {

        JsonNode response = response(
                path,
                method,
                "406"
        );

        assertThat(response.isMissingNode())
                .isFalse();

        assertThat(response.path("content").size())
                .isZero();
    }

    @Test
    @DisplayName("Deve documentar os campos do contrato de erros")
    void shouldDocumentErrorSchema() {

        JsonNode errorSchema = schema("ApiErrorResponse");

        assertThat(
                fieldNames(errorSchema.path("properties"))
        ).containsExactlyInAnyOrder(
                "type",
                "title",
                "status",
                "detail",
                "instance",
                "code",
                "errors"
        );

        assertThat(
                textValues(errorSchema.path("required"))
        ).containsExactlyInAnyOrder(
                "type",
                "title",
                "status",
                "detail",
                "instance",
                "code"
        );
    }

    @Test
    @DisplayName("Deve documentar erros de campos sem expor valores rejeitados")
    void shouldDocumentFieldErrorSchema() {

        JsonNode properties = schema("FieldErrorResponse")
                .path("properties");

        assertThat(fieldNames(properties))
                .containsExactlyInAnyOrder(
                        "field",
                        "message"
                );

        assertThat(properties.has("rejectedValue"))
                .isFalse();
    }

    @Test
    @DisplayName("Não deve documentar autenticação fora do escopo")
    void shouldNotRequireAuthentication() {

        assertThat(document.path("security").size())
                .isZero();

        assertThat(
                document.path("components")
                        .path("securitySchemes")
                        .size()
        ).isZero();
    }

    private JsonNode operation(
            String path,
            String method
    ) {

        return document.path("paths")
                .path(path)
                .path(method);
    }

    private JsonNode response(
            String path,
            String method,
            String responseCode
    ) {

        return operation(path, method)
                .path("responses")
                .path(responseCode);
    }

    private JsonNode schema(String name) {

        return document.path("components")
                .path("schemas")
                .path(name);
    }

    private List<String> fieldNames(JsonNode node) {

        List<String> fields = new ArrayList<>();

        node.fieldNames()
                .forEachRemaining(fields::add);

        return fields;
    }

    private List<String> textValues(JsonNode node) {

        List<String> values = new ArrayList<>();

        node.forEach(
                value -> values.add(value.asText())
        );

        return values;
    }
}
