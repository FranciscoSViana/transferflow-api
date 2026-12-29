package com.transferflowapi.transfer.domain.service;

import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Calculadora de taxas financeiras")
class TransferFeeCalculatorTest {

    private final TransferFeeCalculator calculator =
            new TransferFeeCalculator();

    private final LocalDate scheduleDate =
            LocalDate.of(2026, 12, 23);

    @ParameterizedTest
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
    @DisplayName("Deve calcular a taxa conforme o prazo")
    void shouldCalculateFeeAccordingToDaysInAdvance(
            long daysInAdvance,
            String expectedFee
    ) {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("1000.00")
                );

        BigDecimal fee = calculator.calculate(
                transferAmount,
                scheduleDate,
                scheduleDate.plusDays(daysInAdvance)
        );

        assertEquals(
                new BigDecimal(expectedFee),
                fee
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0.20, 0, 3.01",
            "100.01, 0, 5.50",
            "123.45, 11, 10.12",
            "100.50, 21, 6.93",
            "0.01, 41, 0.00"
    })
    @DisplayName("Deve aplicar arredondamento monetário corretamente")
    void shouldRoundFeeCorrectly(
            String amount,
            long daysInAdvance,
            String expectedFee
    ) {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal(amount)
                );

        BigDecimal fee = calculator.calculate(
                transferAmount,
                scheduleDate,
                scheduleDate.plusDays(daysInAdvance)
        );

        assertEquals(
                new BigDecimal(expectedFee),
                fee
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {51, 60, 365})
    @DisplayName("Deve rejeitar prazos sem taxa aplicável")
    void shouldRejectDaysWithoutApplicableFee(long daysInAdvance) {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("1000.00")
                );

        LocalDate transferDate = scheduleDate.plusDays(daysInAdvance);

        assertThrows(
                FeeNotApplicableException.class,
                () -> calculator.calculate(
                        transferAmount,
                        scheduleDate,
                        transferDate
                )
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {-1, -10, -365})
    @DisplayName("Deve rejeitar datas de transferência passadas")
    void shouldRejectPastTransferDate(long daysInAdvance) {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("1000.00")
                );

        LocalDate transferDate = scheduleDate.plusDays(daysInAdvance);

        assertThrows(
                InvalidTransferException.class,
                () -> calculator.calculate(
                        transferAmount,
                        scheduleDate,
                        transferDate
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar valor de transferência nulo")
    void shouldRejectNullTransferAmount() {

        assertThrows(
                InvalidTransferException.class,
                () -> calculator.calculate(
                        null,
                        scheduleDate,
                        scheduleDate
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar data de agendamento nula")
    void shouldRejectNullScheduleDate() {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("100.00")
                );

        assertThrows(
                InvalidTransferException.class,
                () -> calculator.calculate(
                        transferAmount,
                        null,
                        scheduleDate
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar data de transferência nula")
    void shouldRejectNullTransferDate() {

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("100.00")
                );

        assertThrows(
                InvalidTransferException.class,
                () -> calculator.calculate(
                        transferAmount,
                        scheduleDate,
                        null
                )
        );
    }

    @Test
    @DisplayName("Deve calcular o prazo em ano bissexto")
    void shouldCalculateDaysDuringLeapYear() {

        LocalDate startDate = LocalDate.of(2028, 2, 28);
        LocalDate endDate = LocalDate.of(2028, 3, 10);

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("1000.00")
                );

        assertEquals(
                new BigDecimal("82.00"),
                calculator.calculate(
                        transferAmount,
                        startDate,
                        endDate
                )
        );
    }

    @Test
    @DisplayName("Deve calcular o prazo na mudança de ano")
    void shouldCalculateDaysAcrossDifferentYears() {

        LocalDate startDate = LocalDate.of(2026, 12, 31);
        LocalDate endDate = LocalDate.of(2027, 1, 11);

        TransferAmount transferAmount =
                new TransferAmount(
                        new BigDecimal("1000.00")
                );

        assertEquals(
                new BigDecimal("82.00"),
                calculator.calculate(
                        transferAmount,
                        startDate,
                        endDate
                )
        );
    }
}
