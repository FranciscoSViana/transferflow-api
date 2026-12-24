package com.transferflowapi.transfer.infrastructure.adapter.input.rest.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity.TransferScheduleEntity;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.repository.TransferJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:transferflow_http_test;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.show-sql=false",
        "transferflow.cors.allowed-origins=http://localhost:4200"
})
@AutoConfigureMockMvc
@ActiveProfiles("teste")
@Import(TransferHttpIntegrationTest.FixedClockConfiguration.class)
@DisplayName("Integração HTTP completa de transferências financeiras")
class TransferHttpIntegrationTest {

    private static final String BASE_URL =
            "/api/v1/transfers";

    private static final String SIMULATION_URL =
            BASE_URL + "/simulation";

    private static final String SOURCE_ACCOUNT =
            "0001234567";

    private static final String DESTINATION_ACCOUNT =
            "9876543210";

    private static final String ALLOWED_ORIGIN =
            "http://localhost:4200";

    private static final String DISALLOWED_ORIGIN =
            "https://untrusted.example.com";

    private static final LocalDate SCHEDULE_DATE =
            LocalDate.of(2026, 12, 23);

    private static final BigDecimal DEFAULT_AMOUNT =
            new BigDecimal("1000.00");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TransferJpaRepository repository;

    @Autowired
    private Clock clock;

    @BeforeEach
    void setUp() {

        repository.deleteAll();

        assertEquals(0L, repository.count());

        assertEquals(
                SCHEDULE_DATE,
                LocalDate.now(clock)
        );
    }

    // ==================================================
    // AGENDAMENTO E LIMITES DAS TAXAS
    // ==================================================

    @ParameterizedTest(
            name = "Prazo de {0} dias: taxa esperada {1}"
    )
    @CsvSource({
            "0, 28.00",
            "1, 12.00",
            "5, 12.00",
            "10, 12.00",
            "11, 82.00",
            "15, 82.00",
            "20, 82.00",
            "21, 69.00",
            "25, 69.00",
            "30, 69.00",
            "31, 47.00",
            "35, 47.00",
            "40, 47.00",
            "41, 17.00",
            "45, 17.00",
            "50, 17.00"
    })
    @DisplayName("Deve agendar transferências em todas as faixas")
    void shouldCreateTransferForEveryFeeRange(
            int daysInAdvance,
            String expectedFeeValue
    ) throws Exception {

        BigDecimal expectedFee =
                new BigDecimal(expectedFeeValue);

        BigDecimal expectedTotal =
                DEFAULT_AMOUNT.add(expectedFee);

        LocalDate transferDate =
                SCHEDULE_DATE.plusDays(daysInAdvance);

        MvcResult result = createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                DEFAULT_AMOUNT,
                transferDate
        )
                .andExpect(status().isCreated())
                .andExpect(header().exists(HttpHeaders.LOCATION))
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.sourceAccount")
                        .value(SOURCE_ACCOUNT))
                .andExpect(jsonPath("$.destinationAccount")
                        .value(DESTINATION_ACCOUNT))
                .andExpect(jsonPath("$.scheduleDate")
                        .value(SCHEDULE_DATE.toString()))
                .andExpect(jsonPath("$.transferDate")
                        .value(transferDate.toString()))
                .andReturn();

        JsonNode response = readResponse(result);

        assertMoney(
                DEFAULT_AMOUNT,
                response.get("transferAmount").decimalValue()
        );

        assertMoney(
                expectedFee,
                response.get("feeAmount").decimalValue()
        );

        assertMoney(
                expectedTotal,
                response.get("totalAmount").decimalValue()
        );

        UUID transferId = UUID.fromString(
                response.get("id").asText()
        );

        assertEquals(1L, repository.count());

        TransferScheduleEntity persisted =
                repository.findById(transferId)
                        .orElseThrow();

        assertEquals(transferId, persisted.getId());

        assertEquals(
                SOURCE_ACCOUNT,
                persisted.getSourceAccount()
        );

        assertEquals(
                DESTINATION_ACCOUNT,
                persisted.getDestinationAccount()
        );

        assertMoney(
                DEFAULT_AMOUNT,
                persisted.getTransferAmount()
        );

        assertMoney(
                expectedFee,
                persisted.getFeeAmount()
        );

        assertEquals(
                SCHEDULE_DATE,
                persisted.getScheduleDate()
        );

        assertEquals(
                transferDate,
                persisted.getTransferDate()
        );

        String location = result.getResponse()
                .getHeader(HttpHeaders.LOCATION);

        assertNotNull(location);

        assertTrue(
                location.endsWith(
                        BASE_URL + "/" + transferId
                )
        );
    }

    // ==================================================
    // CONSULTA INDIVIDUAL E EXTRATO
    // ==================================================

    @Test
    @DisplayName("Deve consultar uma transferência persistida")
    void shouldFindPersistedTransfer() throws Exception {

        UUID transferId = createAndGetId(15);

        MvcResult result = mockMvc.perform(
                        get(BASE_URL + "/{id}", transferId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(transferId.toString()))
                .andExpect(jsonPath("$.sourceAccount")
                        .value(SOURCE_ACCOUNT))
                .andExpect(jsonPath("$.destinationAccount")
                        .value(DESTINATION_ACCOUNT))
                .andExpect(jsonPath("$.scheduleDate")
                        .value(SCHEDULE_DATE.toString()))
                .andExpect(jsonPath("$.transferDate")
                        .value(
                                SCHEDULE_DATE.plusDays(15)
                                        .toString()
                        ))
                .andReturn();

        JsonNode response = readResponse(result);

        assertMoney(
                new BigDecimal("82.00"),
                response.get("feeAmount").decimalValue()
        );

        assertMoney(
                new BigDecimal("1082.00"),
                response.get("totalAmount").decimalValue()
        );

        assertEquals(1L, repository.count());
    }

    @Test
    @DisplayName("Deve retornar extrato vazio")
    void shouldReturnEmptyStatement() throws Exception {

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve retornar todos os agendamentos no extrato")
    void shouldReturnAllScheduledTransfers() throws Exception {

        UUID firstId = createAndGetId(0);

        UUID secondId = createAndGetId(15);

        UUID thirdId = createAndGetId(45);

        MvcResult result = mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andReturn();

        JsonNode response = readResponse(result);

        assertTrue(containsTransfer(response, firstId));

        assertTrue(containsTransfer(response, secondId));

        assertTrue(containsTransfer(response, thirdId));

        assertEquals(3L, repository.count());
    }

    @Test
    @DisplayName("Deve retornar 404 para transferência inexistente")
    void shouldRejectUnknownTransfer() throws Exception {

        mockMvc.perform(
                        get(
                                BASE_URL + "/{id}",
                                UUID.randomUUID()
                        )
                )
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code")
                        .value("TRANSFER_NOT_FOUND"));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar identificador UUID inválido")
    void shouldRejectInvalidTransferId() throws Exception {

        mockMvc.perform(
                        get(BASE_URL + "/invalid-uuid")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_PARAMETER"));

        assertEquals(0L, repository.count());
    }

    // ==================================================
    // SIMULACAO DE TAXAS
    // ==================================================

    @ParameterizedTest(
            name = "Simulação de {0} dias: taxa {1}"
    )
    @CsvSource({
            "0, 28.00, 3.00, 0.025",
            "5, 12.00, 12.00, 0.000",
            "15, 82.00, 0.00, 0.082",
            "25, 69.00, 0.00, 0.069",
            "35, 47.00, 0.00, 0.047",
            "45, 17.00, 0.00, 0.017"
    })
    @DisplayName("Deve simular taxas sem persistir agendamentos")
    void shouldSimulateFeeWithoutPersistence(
            int daysInAdvance,
            String feeValue,
            String fixedFeeValue,
            String percentageValue
    ) throws Exception {

        BigDecimal expectedFee =
                new BigDecimal(feeValue);

        BigDecimal expectedFixedFee =
                new BigDecimal(fixedFeeValue);

        BigDecimal expectedPercentage =
                new BigDecimal(percentageValue);

        LocalDate transferDate =
                SCHEDULE_DATE.plusDays(daysInAdvance);

        Map<String, Object> request =
                new LinkedHashMap<>();

        request.put(
                "transferAmount",
                DEFAULT_AMOUNT
        );

        request.put(
                "transferDate",
                transferDate.toString()
        );

        MvcResult result = mockMvc.perform(
                        post(SIMULATION_URL)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(
                                        objectMapper
                                                .writeValueAsString(
                                                        request
                                                )
                                )
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.daysInAdvance")
                        .value(daysInAdvance))
                .andExpect(jsonPath("$.scheduleDate")
                        .value(SCHEDULE_DATE.toString()))
                .andExpect(jsonPath("$.transferDate")
                        .value(transferDate.toString()))
                .andReturn();

        JsonNode response = readResponse(result);

        assertMoney(
                DEFAULT_AMOUNT,
                response.get("transferAmount").decimalValue()
        );

        assertMoney(
                expectedFee,
                response.get("feeAmount").decimalValue()
        );

        assertMoney(
                expectedFixedFee,
                response.get("fixedFee").decimalValue()
        );

        assertMoney(
                expectedPercentage,
                response.get("percentageRate").decimalValue()
        );

        assertMoney(
                DEFAULT_AMOUNT.add(expectedFee),
                response.get("totalAmount").decimalValue()
        );

        assertFalse(response.has("id"));

        assertEquals(0L, repository.count());
    }

    // ==================================================
    // VALIDACOES DE NEGOCIO
    // ==================================================

    @Test
    @DisplayName("Deve rejeitar agendamento para data passada")
    void shouldRejectPastTransferDate() throws Exception {

        createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                DEFAULT_AMOUNT,
                SCHEDULE_DATE.minusDays(1)
        )
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_TRANSFER"));

        assertEquals(0L, repository.count());
    }

    @ParameterizedTest
    @ValueSource(ints = {51, 60, 365})
    @DisplayName("Deve rejeitar prazo sem taxa aplicável")
    void shouldRejectTransferWithoutApplicableFee(
            int daysInAdvance
    ) throws Exception {

        createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                DEFAULT_AMOUNT,
                SCHEDULE_DATE.plusDays(daysInAdvance)
        )
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.code")
                        .value("FEE_NOT_APPLICABLE"));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar contas de origem e destino iguais")
    void shouldRejectEqualAccounts() throws Exception {

        createTransfer(
                SOURCE_ACCOUNT,
                SOURCE_ACCOUNT,
                DEFAULT_AMOUNT,
                SCHEDULE_DATE
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_TRANSFER"));

        assertEquals(0L, repository.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "123456789",
            "12345678901",
            "ABCDEFGHIJ",
            "12345-6789"
    })
    @DisplayName("Deve rejeitar contas de origem inválidas")
    void shouldRejectInvalidSourceAccount(
            String sourceAccount
    ) throws Exception {

        createTransfer(
                sourceAccount,
                DESTINATION_ACCOUNT,
                DEFAULT_AMOUNT,
                SCHEDULE_DATE
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors").isArray());

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar conta de destino inválida")
    void shouldRejectInvalidDestinationAccount()
            throws Exception {

        createTransfer(
                SOURCE_ACCOUNT,
                "123",
                DEFAULT_AMOUNT,
                SCHEDULE_DATE
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_ERROR"));

        assertEquals(0L, repository.count());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0.00",
            "-100.00",
            "100.001",
            "100000000000000000.00"
    })
    @DisplayName("Deve rejeitar valores financeiros inválidos")
    void shouldRejectInvalidTransferAmount(
            String amount
    ) throws Exception {

        createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                new BigDecimal(amount),
                SCHEDULE_DATE
        )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_ERROR"));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar data de transferência ausente")
    void shouldRejectMissingTransferDate() throws Exception {

        Map<String, Object> request =
                validRequest(SCHEDULE_DATE);

        request.remove("transferDate");

        performCreate(request)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_ERROR"));

        assertEquals(0L, repository.count());
    }

    // ==================================================
    // PROTECAO DO CONTRATO HTTP
    // ==================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "id",
            "feeAmount",
            "totalAmount",
            "scheduleDate"
    })
    @DisplayName("Deve rejeitar campos controlados pelo servidor")
    void shouldRejectServerControlledFields(
            String field
    ) throws Exception {

        Map<String, Object> request =
                validRequest(SCHEDULE_DATE);

        request.put(field, "999");

        performCreate(request)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST_BODY"));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar JSON malformado")
    void shouldRejectMalformedJson() throws Exception {

        mockMvc.perform(
                        post(BASE_URL)
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content("{invalid-json")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST_BODY"));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar formato de conteúdo incompatível")
    void shouldRejectUnsupportedContentType()
            throws Exception {

        mockMvc.perform(
                        post(BASE_URL)
                                .contentType(
                                        MediaType.TEXT_PLAIN
                                )
                                .content("transfer")
                )
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code")
                        .value("UNSUPPORTED_MEDIA_TYPE"));

        assertEquals(0L, repository.count());
    }

    // ==================================================
    // PRECISAO FINANCEIRA
    // ==================================================

    @Test
    @DisplayName("Deve arredondar taxa financeira com HALF_UP")
    void shouldRoundFeeUsingHalfUp() throws Exception {

        MvcResult result = createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                new BigDecimal("0.20"),
                SCHEDULE_DATE
        )
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = readResponse(result);

        assertMoney(
                new BigDecimal("3.01"),
                response.get("feeAmount").decimalValue()
        );

        assertMoney(
                new BigDecimal("3.21"),
                response.get("totalAmount").decimalValue()
        );

        assertEquals(1L, repository.count());
    }

    @Test
    @DisplayName("Deve permitir taxa arredondada para zero")
    void shouldAllowFeeRoundedToZero() throws Exception {

        MvcResult result = createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                new BigDecimal("0.01"),
                SCHEDULE_DATE.plusDays(45)
        )
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = readResponse(result);

        assertMoney(
                new BigDecimal("0.00"),
                response.get("feeAmount").decimalValue()
        );

        assertMoney(
                new BigDecimal("0.01"),
                response.get("totalAmount").decimalValue()
        );

        assertEquals(1L, repository.count());
    }

    // ==================================================
    // CORS
    // ==================================================

    @Test
    @DisplayName("Deve permitir preflight do frontend autorizado")
    void shouldAllowCorsPreflight() throws Exception {

        mockMvc.perform(
                        options(BASE_URL)
                                .header(
                                        HttpHeaders.ORIGIN,
                                        ALLOWED_ORIGIN
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                        "POST"
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                        "content-type"
                                )
                )
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        ALLOWED_ORIGIN
                ))
                .andExpect(header().exists(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS
                ))
                .andExpect(header().doesNotExist(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS
                ));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar preflight de origem não autorizada")
    void shouldRejectUnauthorizedCorsOrigin()
            throws Exception {

        mockMvc.perform(
                        options(BASE_URL)
                                .header(
                                        HttpHeaders.ORIGIN,
                                        DISALLOWED_ORIGIN
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                        "POST"
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN
                ));

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve rejeitar método não autorizado pelo CORS")
    void shouldRejectUnauthorizedCorsMethod()
            throws Exception {

        mockMvc.perform(
                        options(BASE_URL)
                                .header(
                                        HttpHeaders.ORIGIN,
                                        ALLOWED_ORIGIN
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                        "DELETE"
                                )
                )
                .andExpect(status().isForbidden());

        assertEquals(0L, repository.count());
    }

    @Test
    @DisplayName("Deve expor Location ao frontend autorizado")
    void shouldExposeLocationHeader() throws Exception {

        mockMvc.perform(
                        post(BASE_URL)
                                .header(
                                        HttpHeaders.ORIGIN,
                                        ALLOWED_ORIGIN
                                )
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content(
                                        objectMapper
                                                .writeValueAsString(
                                                        validRequest(
                                                                SCHEDULE_DATE
                                                        )
                                                )
                                )
                )
                .andExpect(status().isCreated())
                .andExpect(header().exists(
                        HttpHeaders.LOCATION
                ))
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        ALLOWED_ORIGIN
                ))
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS,
                        "Location"
                ));

        assertEquals(1L, repository.count());
    }

    // ==================================================
    // INTEGRIDADE DOS REGISTROS
    // ==================================================

    @Test
    @DisplayName("Deve preservar registros após requisição inválida")
    void shouldPreserveExistingTransferAfterRejection()
            throws Exception {

        UUID transferId = createAndGetId(15);

        createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                DEFAULT_AMOUNT,
                SCHEDULE_DATE.plusDays(51)
        )
                .andExpect(status().isUnprocessableEntity());

        assertEquals(1L, repository.count());

        assertTrue(repository.existsById(transferId));

        mockMvc.perform(
                        get(BASE_URL + "/{id}", transferId)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(transferId.toString()));
    }

    // ==================================================
    // METODOS AUXILIARES
    // ==================================================

    private ResultActions createTransfer(
            String sourceAccount,
            String destinationAccount,
            BigDecimal amount,
            LocalDate transferDate
    ) throws Exception {

        Map<String, Object> request =
                new LinkedHashMap<>();

        request.put("sourceAccount", sourceAccount);

        request.put(
                "destinationAccount",
                destinationAccount
        );

        request.put("transferAmount", amount);

        request.put(
                "transferDate",
                transferDate.toString()
        );

        return performCreate(request);
    }

    private ResultActions performCreate(
            Map<String, Object> request
    ) throws Exception {

        return mockMvc.perform(
                post(BASE_URL)
                        .contentType(
                                MediaType.APPLICATION_JSON
                        )
                        .content(
                                objectMapper.writeValueAsString(
                                        request
                                )
                        )
        );
    }

    private Map<String, Object> validRequest(
            LocalDate transferDate
    ) {

        Map<String, Object> request =
                new LinkedHashMap<>();

        request.put(
                "sourceAccount",
                SOURCE_ACCOUNT
        );

        request.put(
                "destinationAccount",
                DESTINATION_ACCOUNT
        );

        request.put(
                "transferAmount",
                DEFAULT_AMOUNT
        );

        request.put(
                "transferDate",
                transferDate.toString()
        );

        return request;
    }

    private UUID createAndGetId(
            int daysInAdvance
    ) throws Exception {

        MvcResult result = createTransfer(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                DEFAULT_AMOUNT,
                SCHEDULE_DATE.plusDays(daysInAdvance)
        )
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode response = readResponse(result);

        return UUID.fromString(
                response.get("id").asText()
        );
    }

    private JsonNode readResponse(
            MvcResult result
    ) throws Exception {

        return objectMapper.reader()
                .with(
                        com.fasterxml.jackson.databind
                                .DeserializationFeature
                                .USE_BIG_DECIMAL_FOR_FLOATS
                )
                .readTree(
                        result.getResponse()
                                .getContentAsString(
                                        StandardCharsets.UTF_8
                                )
                );
    }

    private void assertMoney(
            BigDecimal expected,
            BigDecimal actual
    ) {

        assertNotNull(actual);

        assertEquals(
                0,
                expected.compareTo(actual),
                "Valor financeiro diferente do esperado."
        );
    }

    private boolean containsTransfer(
            JsonNode response,
            UUID transferId
    ) {

        for (JsonNode transfer : response) {

            if (
                    transferId.toString().equals(
                            transfer.get("id").asText()
                    )
            ) {
                return true;
            }
        }

        return false;
    }

    // ==================================================
    // CONFIGURACAO EXCLUSIVA DE TESTE
    // ==================================================

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfiguration {

        @Bean
        @Primary
        Clock fixedHttpTestClock() {

            return Clock.fixed(
                    Instant.parse(
                            "2026-12-23T15:00:00Z"
                    ),
                    ZoneId.of("America/Sao_Paulo")
            );
        }
    }
}
