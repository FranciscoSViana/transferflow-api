package com.transferflowapi.transfer.infrastructure.adapter.output.persistence.mapper;

import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity.TransferScheduleEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransferPersistenceMapperTest {

    private final TransferPersistenceMapper mapper =
            new TransferPersistenceMapper();

    private static final LocalDate SCHEDULE_DATE =
            LocalDate.of(2026, 12, 23);

    @Test
    @DisplayName("Deve converter o domínio para entidade de persistência")
    void shouldMapDomainToEntity() {

        TransferSchedule transfer = createTransfer();

        TransferScheduleEntity entity =
                mapper.toEntity(transfer);

        assertAll(
                () -> assertEquals(transfer.getId(), entity.getId()),
                () -> assertEquals("0001234567", entity.getSourceAccount()),
                () -> assertEquals("9876543210", entity.getDestinationAccount()),
                () -> assertEquals(new BigDecimal("1000.00"), entity.getTransferAmount()),
                () -> assertEquals(new BigDecimal("28.00"), entity.getFeeAmount()),
                () -> assertEquals(SCHEDULE_DATE, entity.getTransferDate()),
                () -> assertEquals(SCHEDULE_DATE, entity.getScheduleDate()),
                () -> assertTrue(entity.isNew())
        );
    }

    @Test
    @DisplayName("Deve converter entidade preservando a taxa histórica")
    void shouldMapEntityToDomain() {

        UUID id = UUID.randomUUID();

        TransferScheduleEntity entity =
                new TransferScheduleEntity(
                        id,
                        "0001234567",
                        "9876543210",
                        new BigDecimal("1000.00"),
                        new BigDecimal("99.00"),
                        SCHEDULE_DATE.plusDays(15),
                        SCHEDULE_DATE
                );

        TransferSchedule transfer =
                mapper.toDomain(entity);

        assertAll(
                () -> assertEquals(id, transfer.getId()),
                () -> assertEquals("0001234567", transfer.getSourceAccount().getNumber()),
                () -> assertEquals("9876543210", transfer.getDestinationAccount().getNumber()),
                () -> assertEquals(new BigDecimal("1000.00"), transfer.getTransferAmount().getAmount()),
                () -> assertEquals(new BigDecimal("99.00"), transfer.getFeeAmount()),
                () -> assertEquals(new BigDecimal("1099.00"), transfer.getTotalAmount()),
                () -> assertEquals(SCHEDULE_DATE.plusDays(15), transfer.getTransferDate()),
                () -> assertEquals(SCHEDULE_DATE, transfer.getScheduleDate())
        );
    }

    @Test
    @DisplayName("Deve preservar os dados na conversão de ida e volta")
    void shouldPreserveDataDuringRoundTrip() {

        TransferSchedule original = createTransfer();

        TransferSchedule restored =
                mapper.toDomain(
                        mapper.toEntity(original)
                );

        assertAll(
                () -> assertEquals(original, restored),
                () -> assertEquals(original.getSourceAccount(), restored.getSourceAccount()),
                () -> assertEquals(original.getDestinationAccount(), restored.getDestinationAccount()),
                () -> assertEquals(original.getTransferAmount(), restored.getTransferAmount()),
                () -> assertEquals(original.getFeeAmount(), restored.getFeeAmount()),
                () -> assertEquals(original.getTransferDate(), restored.getTransferDate()),
                () -> assertEquals(original.getScheduleDate(), restored.getScheduleDate()),
                () -> assertEquals(original.getTotalAmount(), restored.getTotalAmount())
        );
    }

    @Test
    @DisplayName("Deve rejeitar domínio nulo")
    void shouldRejectNullDomain() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toEntity(null)
        );
    }

    @Test
    @DisplayName("Deve rejeitar entidade nula")
    void shouldRejectNullEntity() {

        assertThrows(
                NullPointerException.class,
                () -> mapper.toDomain(null)
        );
    }

    private TransferSchedule createTransfer() {

        Clock clock = Clock.fixed(
                Instant.parse("2026-12-23T15:00:00Z"),
                ZoneId.of("America/Sao_Paulo")
        );

        return TransferSchedule.create(
                new AccountNumber("0001234567"),
                new AccountNumber("9876543210"),
                new TransferAmount(
                        new BigDecimal("1000.00")
                ),
                SCHEDULE_DATE,
                clock,
                new TransferFeeCalculator()
        );
    }
}
