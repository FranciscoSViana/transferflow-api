package com.transferflowapi.transfer.domain.model;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransferScheduleRestoreTest {

    private static final UUID ID = UUID.randomUUID();

    private static final AccountNumber SOURCE =
            new AccountNumber("0001234567");

    private static final AccountNumber DESTINATION =
            new AccountNumber("9876543210");

    private static final TransferAmount AMOUNT =
            new TransferAmount(
                    new BigDecimal("1000.00")
            );

    private static final LocalDate SCHEDULE_DATE =
            LocalDate.of(2026, 12, 23);

    private static final LocalDate TRANSFER_DATE =
            SCHEDULE_DATE.plusDays(15);

    @Test
    @DisplayName("Deve preservar os dados históricos do agendamento")
    void shouldRestoreHistoricalTransfer() {

        TransferSchedule transfer = restore(
                new BigDecimal("99.50"),
                TRANSFER_DATE
        );

        assertAll(
                () -> assertEquals(ID, transfer.getId()),
                () -> assertEquals(SOURCE, transfer.getSourceAccount()),
                () -> assertEquals(DESTINATION, transfer.getDestinationAccount()),
                () -> assertEquals(AMOUNT, transfer.getTransferAmount()),
                () -> assertEquals(new BigDecimal("99.50"), transfer.getFeeAmount()),
                () -> assertEquals(new BigDecimal("1099.50"), transfer.getTotalAmount()),
                () -> assertEquals(SCHEDULE_DATE, transfer.getScheduleDate()),
                () -> assertEquals(TRANSFER_DATE, transfer.getTransferDate())
        );
    }

    @Test
    @DisplayName("Deve preservar agendamento histórico fora das faixas atuais")
    void shouldRestoreHistoricalDateOutsideCurrentRules() {

        LocalDate historicalDate =
                SCHEDULE_DATE.plusDays(60);

        TransferSchedule transfer = restore(
                new BigDecimal("20.00"),
                historicalDate
        );

        assertEquals(
                historicalDate,
                transfer.getTransferDate()
        );

        assertEquals(
                new BigDecimal("20.00"),
                transfer.getFeeAmount()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "0.00", "12", "12.5"})
    @DisplayName("Deve normalizar a taxa histórica para duas casas decimais")
    void shouldNormalizeHistoricalFee(String value) {

        TransferSchedule transfer = restore(
                new BigDecimal(value),
                TRANSFER_DATE
        );

        assertEquals(
                new BigDecimal(value).setScale(2),
                transfer.getFeeAmount()
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "-1.00",
            "1.001",
            "100000000000000000.00"
    })
    @DisplayName("Deve rejeitar valores históricos de taxa inválidos")
    void shouldRejectInvalidHistoricalFee(String value) {

        assertThrows(
                InvalidTransferException.class,
                () -> restore(
                        new BigDecimal(value),
                        TRANSFER_DATE
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar data histórica inconsistente")
    void shouldRejectInvalidHistoricalDate() {

        assertThrows(
                InvalidTransferException.class,
                () -> restore(
                        new BigDecimal("12.00"),
                        SCHEDULE_DATE.minusDays(1)
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar identificador ausente")
    void shouldRejectNullId() {

        assertThrows(
                NullPointerException.class,
                () -> TransferSchedule.restore(
                        null,
                        SOURCE,
                        DESTINATION,
                        AMOUNT,
                        BigDecimal.ZERO,
                        TRANSFER_DATE,
                        SCHEDULE_DATE
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar valor de transferência ausente")
    void shouldRejectNullAmount() {

        assertThrows(
                NullPointerException.class,
                () -> TransferSchedule.restore(
                        ID,
                        SOURCE,
                        DESTINATION,
                        null,
                        BigDecimal.ZERO,
                        TRANSFER_DATE,
                        SCHEDULE_DATE
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar taxa histórica ausente")
    void shouldRejectNullFee() {

        assertThrows(
                NullPointerException.class,
                () -> restore(
                        null,
                        TRANSFER_DATE
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar data de transferência ausente")
    void shouldRejectNullTransferDate() {

        assertThrows(
                NullPointerException.class,
                () -> restore(
                        BigDecimal.ZERO,
                        null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar data de agendamento ausente")
    void shouldRejectNullScheduleDate() {

        assertThrows(
                NullPointerException.class,
                () -> TransferSchedule.restore(
                        ID,
                        SOURCE,
                        DESTINATION,
                        AMOUNT,
                        BigDecimal.ZERO,
                        TRANSFER_DATE,
                        null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar contas históricas iguais")
    void shouldRejectEqualAccounts() {

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.restore(
                        ID,
                        SOURCE,
                        SOURCE,
                        AMOUNT,
                        BigDecimal.ZERO,
                        TRANSFER_DATE,
                        SCHEDULE_DATE
                )
        );
    }

    private TransferSchedule restore(
            BigDecimal feeAmount,
            LocalDate transferDate
    ) {

        return TransferSchedule.restore(
                ID,
                SOURCE,
                DESTINATION,
                AMOUNT,
                feeAmount,
                transferDate,
                SCHEDULE_DATE
        );
    }
}
