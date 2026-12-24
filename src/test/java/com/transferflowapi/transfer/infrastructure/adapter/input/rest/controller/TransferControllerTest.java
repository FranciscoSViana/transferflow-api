package com.transferflowapi.transfer.infrastructure.adapter.input.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.port.input.CreateTransferInputPort;
import com.transferflowapi.transfer.application.port.input.FindTransferInputPort;
import com.transferflowapi.transfer.application.port.input.ListTransfersInputPort;
import com.transferflowapi.transfer.application.port.input.SimulateTransferFeeInputPort;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.mapper.TransferRestMapper;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.CreateTransferRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.SimulateTransferFeeRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TransferController.class)
@Import(TransferRestMapper.class)
@ActiveProfiles("teste")
@DisplayName("Contratos HTTP de agendamento de transferências")
class TransferControllerTest {

    private static final String BASE_PATH =
            "/api/v1/transfers";

    private static final String SOURCE_ACCOUNT =
            "0001234567";

    private static final String DESTINATION_ACCOUNT =
            "9876543210";

    private static final BigDecimal TRANSFER_AMOUNT =
            new BigDecimal("1000.00");

    private static final LocalDate SCHEDULE_DATE =
            LocalDate.of(2026, 12, 23);

    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-23T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo")
    );

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CreateTransferInputPort createTransferInputPort;

    @MockBean
    private ListTransfersInputPort listTransfersInputPort;

    @MockBean
    private FindTransferInputPort findTransferInputPort;

    @MockBean
    private SimulateTransferFeeInputPort simulateTransferFeeInputPort;

    @Test
    @DisplayName("Deve criar agendamento e retornar HTTP 201")
    void shouldCreateTransfer() throws Exception {

        TransferResult result = createTransferResult();

        when(
                createTransferInputPort.execute(
                        any(CreateTransferCommand.class)
                )
        ).thenReturn(result);

        CreateTransferRequest request =
                createValidRequest();

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isCreated())
                .andExpect(
                        header().string(
                                "Location",
                                "http://localhost"
                                        + BASE_PATH
                                        + "/"
                                        + result.getId()
                        )
                )
                .andExpect(
                        content().contentTypeCompatibleWith(
                                MediaType.APPLICATION_JSON
                        )
                )
                .andExpect(
                        jsonPath("$.id")
                                .value(result.getId().toString())
                )
                .andExpect(
                        jsonPath("$.sourceAccount")
                                .value(SOURCE_ACCOUNT)
                )
                .andExpect(
                        jsonPath("$.destinationAccount")
                                .value(DESTINATION_ACCOUNT)
                )
                .andExpect(
                        jsonPath("$.transferAmount")
                                .value(1000.00)
                )
                .andExpect(
                        jsonPath("$.feeAmount")
                                .value(28.00)
                )
                .andExpect(
                        jsonPath("$.totalAmount")
                                .value(1028.00)
                )
                .andExpect(
                        jsonPath("$.transferDate")
                                .value(SCHEDULE_DATE.toString())
                )
                .andExpect(
                        jsonPath("$.scheduleDate")
                                .value(SCHEDULE_DATE.toString())
                );

        ArgumentCaptor<CreateTransferCommand> captor =
                ArgumentCaptor.forClass(
                        CreateTransferCommand.class
                );

        verify(createTransferInputPort)
                .execute(captor.capture());

        CreateTransferCommand command =
                captor.getValue();

        assertAll(
                () -> assertEquals(
                        SOURCE_ACCOUNT,
                        command.getSourceAccount()
                ),
                () -> assertEquals(
                        DESTINATION_ACCOUNT,
                        command.getDestinationAccount()
                ),
                () -> assertEquals(
                        0,
                        TRANSFER_AMOUNT.compareTo(
                                command.getTransferAmount()
                        )
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        command.getTransferDate()
                )
        );
    }

    @Test
    @DisplayName("Deve listar os agendamentos existentes")
    void shouldListTransfers() throws Exception {

        TransferResult first = createTransferResult();

        TransferResult second = createTransferResult();

        when(listTransfersInputPort.execute())
                .thenReturn(List.of(first, second));

        mockMvc.perform(get(BASE_PATH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(
                        jsonPath("$[0].id")
                                .value(first.getId().toString())
                )
                .andExpect(
                        jsonPath("$[1].id")
                                .value(second.getId().toString())
                )
                .andExpect(
                        jsonPath("$[0].feeAmount")
                                .value(28.00)
                );

        verify(listTransfersInputPort).execute();
    }

    @Test
    @DisplayName("Deve retornar lista vazia quando não houver agendamentos")
    void shouldReturnEmptyList() throws Exception {

        when(listTransfersInputPort.execute())
                .thenReturn(List.of());

        mockMvc.perform(get(BASE_PATH))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(listTransfersInputPort).execute();
    }

    @Test
    @DisplayName("Deve consultar um agendamento pelo identificador")
    void shouldFindTransfer() throws Exception {

        TransferResult result = createTransferResult();

        UUID id = result.getId();

        when(findTransferInputPort.execute(id))
                .thenReturn(result);

        mockMvc.perform(
                        get(BASE_PATH + "/{id}", id)
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.id")
                                .value(id.toString())
                )
                .andExpect(
                        jsonPath("$.sourceAccount")
                                .value(SOURCE_ACCOUNT)
                )
                .andExpect(
                        jsonPath("$.totalAmount")
                                .value(1028.00)
                );

        verify(findTransferInputPort).execute(id);
    }

    @Test
    @DisplayName("Deve simular a taxa sem criar um agendamento")
    void shouldSimulateTransferFee() throws Exception {

        TransferFeeSimulationResult result =
                new TransferFeeSimulationResult(
                        TRANSFER_AMOUNT,
                        new BigDecimal("28.00"),
                        new BigDecimal("3.00"),
                        new BigDecimal("0.025"),
                        0L,
                        SCHEDULE_DATE,
                        SCHEDULE_DATE
                );

        when(
                simulateTransferFeeInputPort.execute(
                        any(SimulateTransferFeeCommand.class)
                )
        ).thenReturn(result);

        SimulateTransferFeeRequest request =
                new SimulateTransferFeeRequest(
                        TRANSFER_AMOUNT,
                        SCHEDULE_DATE
                );

        mockMvc.perform(
                        post(BASE_PATH + "/simulation")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.transferAmount")
                                .value(1000.00)
                )
                .andExpect(
                        jsonPath("$.feeAmount")
                                .value(28.00)
                )
                .andExpect(
                        jsonPath("$.totalAmount")
                                .value(1028.00)
                )
                .andExpect(
                        jsonPath("$.fixedFee")
                                .value(3.00)
                )
                .andExpect(
                        jsonPath("$.percentageRate")
                                .value(0.025)
                )
                .andExpect(
                        jsonPath("$.daysInAdvance")
                                .value(0)
                )
                .andExpect(
                        jsonPath("$.transferDate")
                                .value(SCHEDULE_DATE.toString())
                )
                .andExpect(
                        jsonPath("$.scheduleDate")
                                .value(SCHEDULE_DATE.toString())
                )
                .andExpect(jsonPath("$.id").doesNotExist());

        ArgumentCaptor<SimulateTransferFeeCommand> captor =
                ArgumentCaptor.forClass(
                        SimulateTransferFeeCommand.class
                );

        verify(simulateTransferFeeInputPort)
                .execute(captor.capture());

        assertAll(
                () -> assertEquals(
                        0,
                        TRANSFER_AMOUNT.compareTo(
                                captor.getValue().getTransferAmount()
                        )
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        captor.getValue().getTransferDate()
                )
        );

        verifyNoInteractions(
                createTransferInputPort,
                listTransfersInputPort,
                findTransferInputPort
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "123",
            "12345678901",
            "ABCDEFGHIJ",
            "12345-6789"
    })
    @DisplayName("Deve rejeitar contas de origem inválidas")
    void shouldRejectInvalidSourceAccount(
            String sourceAccount
    ) throws Exception {

        CreateTransferRequest request =
                new CreateTransferRequest(
                        sourceAccount,
                        DESTINATION_ACCOUNT,
                        TRANSFER_AMOUNT,
                        SCHEDULE_DATE
                );

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar conta de destino inválida")
    void shouldRejectInvalidDestinationAccount()
            throws Exception {

        CreateTransferRequest request =
                new CreateTransferRequest(
                        SOURCE_ACCOUNT,
                        "123",
                        TRANSFER_AMOUNT,
                        SCHEDULE_DATE
                );

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0.00",
            "-100.00",
            "100.001",
            "100000000000000000.00"
    })
    @DisplayName("Deve rejeitar valores monetários inválidos")
    void shouldRejectInvalidTransferAmount(
            String amount
    ) throws Exception {

        CreateTransferRequest request =
                new CreateTransferRequest(
                        SOURCE_ACCOUNT,
                        DESTINATION_ACCOUNT,
                        new BigDecimal(amount),
                        SCHEDULE_DATE
                );

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar requisição sem data de transferência")
    void shouldRejectMissingTransferDate()
            throws Exception {

        CreateTransferRequest request =
                new CreateTransferRequest(
                        SOURCE_ACCOUNT,
                        DESTINATION_ACCOUNT,
                        TRANSFER_AMOUNT,
                        null
                );

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar requisição com campos obrigatórios ausentes")
    void shouldRejectMissingRequiredFields()
            throws Exception {

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}")
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar JSON malformado")
    void shouldRejectMalformedJson()
            throws Exception {

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{")
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar identificador UUID inválido")
    void shouldRejectInvalidUuid()
            throws Exception {

        mockMvc.perform(
                        get(BASE_PATH + "/identificador-invalido")
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(findTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar tipo de conteúdo não suportado")
    void shouldRejectUnsupportedMediaType()
            throws Exception {

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.TEXT_PLAIN)
                                .content("transferencia")
                )
                .andExpect(status().isUnsupportedMediaType());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar simulação sem valor")
    void shouldRejectSimulationWithoutAmount()
            throws Exception {

        SimulateTransferFeeRequest request =
                new SimulateTransferFeeRequest(
                        null,
                        SCHEDULE_DATE
                );

        mockMvc.perform(
                        post(BASE_PATH + "/simulation")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(simulateTransferFeeInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar simulação sem data")
    void shouldRejectSimulationWithoutDate()
            throws Exception {

        SimulateTransferFeeRequest request =
                new SimulateTransferFeeRequest(
                        TRANSFER_AMOUNT,
                        null
                );

        mockMvc.perform(
                        post(BASE_PATH + "/simulation")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(simulateTransferFeeInputPort);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0.00",
            "-1.00",
            "10.001"
    })
    @DisplayName("Deve rejeitar valores inválidos na simulação")
    void shouldRejectInvalidSimulationAmount(
            String amount
    ) throws Exception {

        SimulateTransferFeeRequest request =
                new SimulateTransferFeeRequest(
                        new BigDecimal(amount),
                        SCHEDULE_DATE
                );

        mockMvc.perform(
                        post(BASE_PATH + "/simulation")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                request
                                        )
                                )
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(simulateTransferFeeInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar tentativa de informar a taxa pelo cliente")
    void shouldRejectClientProvidedFee()
            throws Exception {

        String payload = objectMapper
                .writeValueAsString(createValidRequest());

        String invalidPayload =
                payload.substring(0, payload.length() - 1)
                        + ",\"feeAmount\":0.00}";

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidPayload)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    @Test
    @DisplayName("Deve rejeitar data em formato inválido")
    void shouldRejectInvalidDateFormat()
            throws Exception {

        String payload = objectMapper
                .writeValueAsString(createValidRequest())
                .replace(
                        SCHEDULE_DATE.toString(),
                        "23/12/2026"
                );

        mockMvc.perform(
                        post(BASE_PATH)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload)
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(createTransferInputPort);
    }

    private CreateTransferRequest createValidRequest() {

        return new CreateTransferRequest(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                TRANSFER_AMOUNT,
                SCHEDULE_DATE
        );
    }

    private TransferResult createTransferResult() {

        TransferSchedule schedule = TransferSchedule.create(
                new AccountNumber(SOURCE_ACCOUNT),
                new AccountNumber(DESTINATION_ACCOUNT),
                new TransferAmount(TRANSFER_AMOUNT),
                SCHEDULE_DATE,
                CLOCK,
                new TransferFeeCalculator()
        );

        return TransferResult.from(schedule);
    }
}
