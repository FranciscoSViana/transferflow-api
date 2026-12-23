package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Caso de uso de simulação de taxas")
class SimulateTransferFeeUseCaseTest {

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-23T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo")
    );

    private final LocalDate currentDate =
            LocalDate.now(clock);

    private final TransferFeeCalculator feeCalculator =
            new TransferFeeCalculator();

    private SimulateTransferFeeUseCase useCase;

    @BeforeEach
    void setUp() {

        useCase = new SimulateTransferFeeUseCase(
                feeCalculator,
                clock
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0, 3.00, 0.025, 28.00",
            "1, 12.00, 0.000, 12.00",
            "10, 12.00, 0.000, 12.00",
            "11, 0.00, 0.082, 82.00",
            "20, 0.00, 0.082, 82.00",
            "21, 0.00, 0.069, 69.00",
            "30, 0.00, 0.069, 69.00",
            "31, 0.00, 0.047, 47.00",
            "40, 0.00, 0.047, 47.00",
            "41, 0.00, 0.017, 17.00",
            "50, 0.00, 0.017, 17.00"
    })
    @DisplayName("Deve simular a composição completa da taxa")
    void shouldSimulateFee(
            long daysInAdvance,
            String fixedFee,
            String percentageRate,
            String expectedFee
    ) {

        BigDecimal transferAmount =
                new BigDecimal("1000.00");

        LocalDate transferDate =
                currentDate.plusDays(daysInAdvance);

        SimulateTransferFeeCommand command =
                new SimulateTransferFeeCommand(
                        transferAmount,
                        transferDate
                );

        TransferFeeSimulationResult result =
                useCase.execute(command);

        assertAll(
                () -> assertEquals(
                        transferAmount,
                        result.getTransferAmount()
                ),
                () -> assertEquals(
                        new BigDecimal(fixedFee),
                        result.getFixedFee()
                ),
                () -> assertEquals(
                        new BigDecimal(percentageRate),
                        result.getPercentageRate()
                ),
                () -> assertEquals(
                        new BigDecimal(expectedFee),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        transferAmount.add(
                                new BigDecimal(expectedFee)
                        ),
                        result.getTotalAmount()
                ),
                () -> assertEquals(
                        daysInAdvance,
                        result.getDaysInAdvance()
                ),
                () -> assertEquals(
                        currentDate,
                        result.getScheduleDate()
                ),
                () -> assertEquals(
                        transferDate,
                        result.getTransferDate()
                )
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {
            0, 1, 11, 21, 31, 41, 50
    })
    @DisplayName("Deve calcular a mesma taxa do agendamento")
    void shouldMatchTransferScheduleFee(
            long daysInAdvance
    ) {

        BigDecimal amount =
                new BigDecimal("1234.56");

        LocalDate transferDate =
                currentDate.plusDays(daysInAdvance);

        TransferFeeSimulationResult simulation =
                useCase.execute(
                        new SimulateTransferFeeCommand(
                                amount,
                                transferDate
                        )
                );

        TransferSchedule transfer =
                TransferSchedule.create(
                        new AccountNumber("0001234567"),
                        new AccountNumber("9876543210"),
                        new TransferAmount(amount),
                        transferDate,
                        clock,
                        feeCalculator
                );

        assertAll(
                () -> assertEquals(
                        transfer.getFeeAmount(),
                        simulation.getFeeAmount()
                ),
                () -> assertEquals(
                        transfer.getTotalAmount(),
                        simulation.getTotalAmount()
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar comando nulo")
    void shouldRejectNullCommand() {

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(null)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "-100",
            "100.001"
    })
    @DisplayName("Deve rejeitar valores inválidos")
    void shouldRejectInvalidAmount(String amount) {

        SimulateTransferFeeCommand command =
                new SimulateTransferFeeCommand(
                        new BigDecimal(amount),
                        currentDate
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );
    }

    @Test
    @DisplayName("Deve rejeitar valor nulo")
    void shouldRejectNullAmount() {

        SimulateTransferFeeCommand command =
                new SimulateTransferFeeCommand(
                        null,
                        currentDate
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );
    }

    @Test
    @DisplayName("Deve rejeitar data nula")
    void shouldRejectNullTransferDate() {

        SimulateTransferFeeCommand command =
                new SimulateTransferFeeCommand(
                        new BigDecimal("1000.00"),
                        null
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );
    }

    @Test
    @DisplayName("Deve rejeitar data passada")
    void shouldRejectPastTransferDate() {

        SimulateTransferFeeCommand command =
                new SimulateTransferFeeCommand(
                        new BigDecimal("1000.00"),
                        currentDate.minusDays(1)
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {51, 60, 365})
    @DisplayName("Deve rejeitar prazo sem taxa aplicável")
    void shouldRejectUnsupportedDays(
            long daysInAdvance
    ) {

        SimulateTransferFeeCommand command =
                new SimulateTransferFeeCommand(
                        new BigDecimal("1000.00"),
                        currentDate.plusDays(daysInAdvance)
                );

        FeeNotApplicableException exception =
                assertThrows(
                        FeeNotApplicableException.class,
                        () -> useCase.execute(command)
                );

        assertEquals(
                daysInAdvance,
                exception.getDaysInAdvance()
        );
    }

    @Test
    @DisplayName("Deve permitir taxa arredondada para zero")
    void shouldAllowRoundedZeroFee() {

        TransferFeeSimulationResult result =
                useCase.execute(
                        new SimulateTransferFeeCommand(
                                new BigDecimal("0.01"),
                                currentDate.plusDays(50)
                        )
                );

        assertAll(
                () -> assertEquals(
                        new BigDecimal("0.00"),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("0.01"),
                        result.getTotalAmount()
                )
        );
    }

    @Test
    @DisplayName("Deve respeitar o fuso horário de São Paulo")
    void shouldRespectSaoPauloTimeZone() {

        Clock nightClock = Clock.fixed(
                Instant.parse("2026-12-24T01:00:00Z"),
                ZoneId.of("America/Sao_Paulo")
        );

        SimulateTransferFeeUseCase nightUseCase =
                new SimulateTransferFeeUseCase(
                        feeCalculator,
                        nightClock
                );

        TransferFeeSimulationResult result =
                nightUseCase.execute(
                        new SimulateTransferFeeCommand(
                                new BigDecimal("1000.00"),
                                LocalDate.of(2026, 12, 23)
                        )
                );

        assertAll(
                () -> assertEquals(
                        LocalDate.of(2026, 12, 23),
                        result.getScheduleDate()
                ),
                () -> assertEquals(
                        0L,
                        result.getDaysInAdvance()
                ),
                () -> assertEquals(
                        new BigDecimal("28.00"),
                        result.getFeeAmount()
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar dependências obrigatórias nulas")
    void shouldRejectNullDependencies() {

        assertAll(
                () -> assertThrows(
                        NullPointerException.class,
                        () -> new SimulateTransferFeeUseCase(
                                null,
                                clock
                        )
                ),
                () -> assertThrows(
                        NullPointerException.class,
                        () -> new SimulateTransferFeeUseCase(
                                feeCalculator,
                                null
                        )
                )
        );
    }
}
