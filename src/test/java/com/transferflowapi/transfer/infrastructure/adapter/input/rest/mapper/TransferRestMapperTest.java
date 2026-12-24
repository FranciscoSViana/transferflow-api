package com.transferflowapi.transfer.infrastructure.adapter.input.rest.mapper;

import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.CreateTransferRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.SimulateTransferFeeRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.response.TransferFeeSimulationResponse;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.response.TransferResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Mapeamento dos contratos REST de transferências")
class TransferRestMapperTest {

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

    private final TransferRestMapper mapper =
            new TransferRestMapper();

    @Test
    @DisplayName("Deve converter a requisição de agendamento em command")
    void shouldMapCreateTransferRequest() {

        CreateTransferRequest request =
                new CreateTransferRequest(
                        SOURCE_ACCOUNT,
                        DESTINATION_ACCOUNT,
                        TRANSFER_AMOUNT,
                        SCHEDULE_DATE
                );

        CreateTransferCommand command =
                mapper.toCommand(request);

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
                        TRANSFER_AMOUNT,
                        command.getTransferAmount()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        command.getTransferDate()
                )
        );
    }

    @Test
    @DisplayName("Deve converter a requisição de simulação em command")
    void shouldMapSimulationRequest() {

        SimulateTransferFeeRequest request =
                new SimulateTransferFeeRequest(
                        TRANSFER_AMOUNT,
                        SCHEDULE_DATE
                );

        SimulateTransferFeeCommand command =
                mapper.toCommand(request);

        assertAll(
                () -> assertEquals(
                        TRANSFER_AMOUNT,
                        command.getTransferAmount()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        command.getTransferDate()
                )
        );
    }

    @Test
    @DisplayName("Deve converter todos os atributos do agendamento")
    void shouldMapTransferResult() {

        TransferResult result = createTransferResult();

        TransferResponse response =
                mapper.toResponse(result);

        assertAll(
                () -> assertEquals(
                        result.getId(),
                        response.getId()
                ),
                () -> assertEquals(
                        SOURCE_ACCOUNT,
                        response.getSourceAccount()
                ),
                () -> assertEquals(
                        DESTINATION_ACCOUNT,
                        response.getDestinationAccount()
                ),
                () -> assertEquals(
                        TRANSFER_AMOUNT,
                        response.getTransferAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("28.00"),
                        response.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("1028.00"),
                        response.getTotalAmount()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        response.getTransferDate()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        response.getScheduleDate()
                )
        );
    }

    @Test
    @DisplayName("Deve converter todos os atributos da simulação")
    void shouldMapSimulationResult() {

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

        TransferFeeSimulationResponse response =
                mapper.toResponse(result);

        assertAll(
                () -> assertEquals(
                        TRANSFER_AMOUNT,
                        response.getTransferAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("28.00"),
                        response.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("1028.00"),
                        response.getTotalAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("3.00"),
                        response.getFixedFee()
                ),
                () -> assertEquals(
                        new BigDecimal("0.025"),
                        response.getPercentageRate()
                ),
                () -> assertEquals(
                        0L,
                        response.getDaysInAdvance()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        response.getTransferDate()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        response.getScheduleDate()
                )
        );
    }

    @Test
    @DisplayName("Deve converter uma lista preservando a ordem")
    void shouldMapTransferList() {

        TransferResult first = createTransferResult();

        TransferResult second = createTransferResult();

        List<TransferResponse> responses =
                mapper.toResponseList(
                        List.of(first, second)
                );

        assertAll(
                () -> assertEquals(2, responses.size()),
                () -> assertEquals(
                        first.getId(),
                        responses.get(0).getId()
                ),
                () -> assertEquals(
                        second.getId(),
                        responses.get(1).getId()
                )
        );
    }

    @Test
    @DisplayName("Deve retornar uma lista vazia")
    void shouldMapEmptyList() {

        List<TransferResponse> responses =
                mapper.toResponseList(List.of());

        assertTrue(responses.isEmpty());
    }

    @Test
    @DisplayName("Deve retornar uma lista imutável")
    void shouldReturnUnmodifiableList() {

        List<TransferResponse> responses =
                mapper.toResponseList(
                        List.of(createTransferResult())
                );

        assertThrows(
                UnsupportedOperationException.class,
                responses::clear
        );
    }

    @Test
    @DisplayName("Deve rejeitar requisição de agendamento nula")
    void shouldRejectNullCreateRequest() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toCommand(
                        (CreateTransferRequest) null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar requisição de simulação nula")
    void shouldRejectNullSimulationRequest() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toCommand(
                        (SimulateTransferFeeRequest) null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar resultado de agendamento nulo")
    void shouldRejectNullTransferResult() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toResponse(
                        (TransferResult) null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar resultado de simulação nulo")
    void shouldRejectNullSimulationResult() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toResponse(
                        (TransferFeeSimulationResult) null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar lista de resultados nula")
    void shouldRejectNullResultList() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toResponseList(null)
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
