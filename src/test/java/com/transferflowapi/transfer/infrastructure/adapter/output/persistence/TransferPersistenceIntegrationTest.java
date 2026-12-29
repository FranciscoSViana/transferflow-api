package com.transferflowapi.transfer.infrastructure.adapter.output.persistence;

import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.entity.TransferScheduleEntity;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.mapper.TransferPersistenceMapper;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.repository.TransferJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import javax.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("teste")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
@Import({
        TransferPersistenceAdapter.class,
        TransferPersistenceMapper.class
})
class TransferPersistenceIntegrationTest {

    @Autowired
    private TransferRepository transferRepository;

    @Autowired
    private TransferJpaRepository jpaRepository;

    @Autowired
    private EntityManager entityManager;

    private static final LocalDate SCHEDULE_DATE =
            LocalDate.of(2026, 12, 23);

    @Test
    @DisplayName("Deve persistir e recuperar um agendamento no H2")
    void shouldPersistAndFindTransfer() {

        TransferSchedule original = createTransfer(
                "1000.00",
                0
        );

        TransferSchedule saved =
                transferRepository.save(original);

        entityManager.clear();

        TransferSchedule restored =
                transferRepository.findById(saved.getId())
                        .orElseThrow();

        assertAll(
                () -> assertEquals(original.getId(), restored.getId()),
                () -> assertEquals(original.getSourceAccount(), restored.getSourceAccount()),
                () -> assertEquals(original.getDestinationAccount(), restored.getDestinationAccount()),
                () -> assertEquals(original.getTransferAmount(), restored.getTransferAmount()),
                () -> assertEquals(new BigDecimal("28.00"), restored.getFeeAmount()),
                () -> assertEquals(original.getTransferDate(), restored.getTransferDate()),
                () -> assertEquals(original.getScheduleDate(), restored.getScheduleDate()),
                () -> assertEquals(new BigDecimal("1028.00"), restored.getTotalAmount())
        );
    }

    @Test
    @DisplayName("Deve preservar zeros à esquerda das contas")
    void shouldPreserveAccountLeadingZeros() {

        TransferSchedule saved =
                transferRepository.save(
                        createTransfer("100.00", 5)
                );

        entityManager.clear();

        TransferSchedule restored =
                transferRepository.findById(saved.getId())
                        .orElseThrow();

        assertEquals(
                "0001234567",
                restored.getSourceAccount().getNumber()
        );
    }

    @Test
    @DisplayName("Deve retornar vazio para identificador inexistente")
    void shouldReturnEmptyForUnknownId() {

        assertTrue(
                transferRepository.findById(
                        UUID.randomUUID()
                ).isEmpty()
        );
    }

    @Test
    @DisplayName("Deve retornar lista vazia sem agendamentos")
    void shouldReturnEmptyList() {

        assertTrue(
                transferRepository.findAll().isEmpty()
        );
    }

    @Test
    @DisplayName("Deve recuperar todos os agendamentos persistidos")
    void shouldFindAllTransfers() {

        TransferSchedule first =
                transferRepository.save(
                        createTransfer("1000.00", 0)
                );

        TransferSchedule second =
                transferRepository.save(
                        createTransfer("2000.00", 15)
                );

        entityManager.clear();

        List<TransferSchedule> transfers =
                transferRepository.findAll();

        assertEquals(2, transfers.size());
        assertTrue(transfers.contains(first));
        assertTrue(transfers.contains(second));
    }

    @Test
    @DisplayName("Deve retornar lista de domínio imutável")
    void shouldReturnUnmodifiableList() {

        List<TransferSchedule> transfers =
                transferRepository.findAll();

        TransferSchedule transfer = createTransfer("100.00", 0);

        assertThrows(
                UnsupportedOperationException.class,
                () -> transfers.add(transfer)
        );
    }

    @Test
    @DisplayName("Deve preservar taxa histórica sem recalcular")
    void shouldPreserveHistoricalFee() {

        UUID id = UUID.randomUUID();

        TransferScheduleEntity entity =
                new TransferScheduleEntity(
                        id,
                        "0001234567",
                        "9876543210",
                        new BigDecimal("1000.00"),
                        new BigDecimal("99.50"),
                        SCHEDULE_DATE.plusDays(15),
                        SCHEDULE_DATE
                );

        jpaRepository.saveAndFlush(entity);

        assertFalse(entity.isNew());

        entityManager.clear();

        TransferSchedule restored =
                transferRepository.findById(id)
                        .orElseThrow();

        assertEquals(
                new BigDecimal("99.50"),
                restored.getFeeAmount()
        );

        assertEquals(
                new BigDecimal("1099.50"),
                restored.getTotalAmount()
        );
    }

    @Test
    @DisplayName("Deve identificar uma entidade carregada como existente")
    void shouldIdentifyLoadedEntityAsExisting() {

        TransferSchedule saved =
                transferRepository.save(
                        createTransfer("1000.00", 0)
                );

        entityManager.clear();

        TransferScheduleEntity entity =
                jpaRepository.findById(saved.getId())
                        .orElseThrow();

        assertFalse(entity.isNew());
    }

    @Test
    @DisplayName("Deve persistir taxa igual a zero quando aplicável")
    void shouldPersistZeroFee() {

        TransferSchedule saved =
                transferRepository.save(
                        createTransfer("0.01", 45)
                );

        entityManager.clear();

        TransferSchedule restored =
                transferRepository.findById(saved.getId())
                        .orElseThrow();

        assertEquals(
                new BigDecimal("0.00"),
                restored.getFeeAmount()
        );
    }

    @Test
    @DisplayName("Deve preservar a precisão monetária máxima")
    void shouldPreserveMaximumMonetaryPrecision() {

        BigDecimal maximumAmount =
                new BigDecimal("99999999999999999.99");

        TransferSchedule saved =
                transferRepository.save(
                        createTransfer(
                                maximumAmount.toPlainString(),
                                5
                        )
                );

        entityManager.clear();

        TransferSchedule restored =
                transferRepository.findById(saved.getId())
                        .orElseThrow();

        assertEquals(
                maximumAmount,
                restored.getTransferAmount().getAmount()
        );

        assertEquals(
                new BigDecimal("12.00"),
                restored.getFeeAmount()
        );

        assertEquals(
                new BigDecimal("100000000000000011.99"),
                restored.getTotalAmount()
        );
    }

    private TransferSchedule createTransfer(
            String amount,
            long daysInAdvance
    ) {

        Clock clock = Clock.fixed(
                Instant.parse("2026-12-23T15:00:00Z"),
                ZoneId.of("America/Sao_Paulo")
        );

        return TransferSchedule.create(
                new AccountNumber("0001234567"),
                new AccountNumber("9876543210"),
                new TransferAmount(
                        new BigDecimal(amount)
                ),
                SCHEDULE_DATE.plusDays(daysInAdvance),
                clock,
                new TransferFeeCalculator()
        );
    }
}
