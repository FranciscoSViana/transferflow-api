package com.transferflowapi.transfer.domain.model;

import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Agendamento de transferências financeiras")
class TransferScheduleTest {

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-23T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo")
    );

    private final TransferFeeCalculator feeCalculator =
            new TransferFeeCalculator();

    private final AccountNumber sourceAccount =
            new AccountNumber("0001234567");

    private final AccountNumber destinationAccount =
            new AccountNumber("9876543210");

    private final TransferAmount transferAmount =
            new TransferAmount(
                    new BigDecimal("1000.00")
            );

    private final LocalDate currentDate =
            LocalDate.now(clock);

    @Test
    @DisplayName("Deve criar agendamento com todos os dados")
    void shouldCreateTransferSchedule() {

        TransferSchedule schedule = TransferSchedule.create(
                sourceAccount,
                destinationAccount,
                transferAmount,
                currentDate,
                clock,
                feeCalculator
        );

        assertAll(
                () -> assertNotNull(schedule.getId()),
                () -> assertEquals(
                        sourceAccount,
                        schedule.getSourceAccount()
                ),
                () -> assertEquals(
                        destinationAccount,
                        schedule.getDestinationAccount()
                ),
                () -> assertEquals(
                        transferAmount,
                        schedule.getTransferAmount()
                ),
                () -> assertEquals(
                        currentDate,
                        schedule.getScheduleDate()
                ),
                () -> assertEquals(
                        currentDate,
                        schedule.getTransferDate()
                ),
                () -> assertEquals(
                        new BigDecimal("28.00"),
                        schedule.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("1028.00"),
                        schedule.getTotalAmount()
                )
        );
    }

    @Test
    @DisplayName("Deve criar agendamento futuro")
    void shouldCreateFutureTransferSchedule() {

        LocalDate transferDate = currentDate.plusDays(20);

        TransferSchedule schedule = TransferSchedule.create(
                sourceAccount,
                destinationAccount,
                transferAmount,
                transferDate,
                clock,
                feeCalculator
        );

        assertAll(
                () -> assertEquals(
                        transferDate,
                        schedule.getTransferDate()
                ),
                () -> assertEquals(
                        new BigDecimal("82.00"),
                        schedule.getFeeAmount()
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar contas de origem e destino iguais")
    void shouldRejectEqualAccounts() {

        AccountNumber sameAccount = new AccountNumber("0001234567");

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        sameAccount,
                        transferAmount,
                        currentDate,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar conta de origem nula")
    void shouldRejectNullSourceAccount() {

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.create(
                        null,
                        destinationAccount,
                        transferAmount,
                        currentDate,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar conta de destino nula")
    void shouldRejectNullDestinationAccount() {

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        null,
                        transferAmount,
                        currentDate,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar agendamento sem taxa aplicável")
    void shouldRejectScheduleWithoutApplicableFee() {

        LocalDate transferDate = currentDate.plusDays(51);

        assertThrows(
                FeeNotApplicableException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        transferAmount,
                        transferDate,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar agendamento para data passada")
    void shouldRejectPastTransferSchedule() {

        LocalDate transferDate = currentDate.minusDays(1);

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        transferAmount,
                        transferDate,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve gerar identificadores distintos")
    void shouldGenerateUniqueIdentifiers() {

        TransferSchedule first = createValidSchedule();
        TransferSchedule second = createValidSchedule();

        assertNotEquals(
                first.getId(),
                second.getId()
        );
    }

    @Test
    @DisplayName("Deve respeitar o fuso horário de São Paulo")
    void shouldRespectSaoPauloTimeZone() {

        Clock nightClock = Clock.fixed(
                Instant.parse("2026-12-24T01:00:00Z"),
                ZoneId.of("America/Sao_Paulo")
        );

        TransferSchedule schedule = TransferSchedule.create(
                sourceAccount,
                destinationAccount,
                transferAmount,
                LocalDate.of(2026, 12, 23),
                nightClock,
                feeCalculator
        );

        assertAll(
                () -> assertEquals(
                        LocalDate.of(2026, 12, 23),
                        schedule.getScheduleDate()
                ),
                () -> assertEquals(
                        new BigDecimal("28.00"),
                        schedule.getFeeAmount()
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar relógio nulo")
    void shouldRejectNullClock() {

        assertThrows(
                IllegalArgumentException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        transferAmount,
                        currentDate,
                        null,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar calculadora de taxas nula")
    void shouldRejectNullFeeCalculator() {

        assertThrows(
                IllegalArgumentException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        transferAmount,
                        currentDate,
                        clock,
                        null
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar valor de transferência nulo")
    void shouldRejectNullTransferAmount() {

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        null,
                        currentDate,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar data de transferência nula")
    void shouldRejectNullTransferDate() {

        assertThrows(
                InvalidTransferException.class,
                () -> TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        transferAmount,
                        null,
                        clock,
                        feeCalculator
                )
        );
    }

    @Test
    @DisplayName("Deve comparar agendamentos pela identidade")
    void shouldCompareSchedulesByIdentity() {

        TransferSchedule first = createValidSchedule();
        TransferSchedule second = createValidSchedule();

        TransferSchedule restored = TransferSchedule.restore(
                first.getId(),
                first.getSourceAccount(),
                first.getDestinationAccount(),
                first.getTransferAmount(),
                first.getFeeAmount(),
                first.getTransferDate(),
                first.getScheduleDate()
        );

        Predicate<Object> equality = first::equals;

        assertAll(
                () -> assertTrue(
                        equality.test(first),
                        "A igualdade deve ser reflexiva"
                ),
                () -> assertNotSame(first, restored),
                () -> assertTrue(
                        equality.test(restored),
                        "Agendamentos com a mesma identidade devem ser iguais"
                ),
                () -> assertEquals(restored, first),
                () -> assertFalse(
                        equality.test(second),
                        "Identidades diferentes nao devem ser iguais"
                ),
                () -> assertFalse(equality.test(null)),
                () -> assertFalse(equality.test(first.getId())),
                () -> assertEquals(
                        first.hashCode(),
                        restored.hashCode()
                )
        );
    }

    private TransferSchedule createValidSchedule() {

        return TransferSchedule.create(
                sourceAccount,
                destinationAccount,
                transferAmount,
                currentDate,
                clock,
                feeCalculator
        );
    }
}
