package com.transferflowapi.transfer.infrastructure.configuration;

import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.exception.TransferNotFoundException;
import com.transferflowapi.transfer.application.port.input.CreateTransferInputPort;
import com.transferflowapi.transfer.application.port.input.FindTransferInputPort;
import com.transferflowapi.transfer.application.port.input.ListTransfersInputPort;
import com.transferflowapi.transfer.application.port.input.SimulateTransferFeeInputPort;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.infrastructure.adapter.output.persistence.repository.TransferJpaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("teste")
@Transactional
@Import(
        TransferApplicationIntegrationTest.FixedClockConfiguration.class
)
class TransferApplicationIntegrationTest {

    @Autowired
    private CreateTransferInputPort createTransfer;

    @Autowired
    private FindTransferInputPort findTransfer;

    @Autowired
    private ListTransfersInputPort listTransfers;

    @Autowired
    private SimulateTransferFeeInputPort simulateTransferFee;

    @Autowired
    private TransferJpaRepository jpaRepository;

    @Autowired
    private Clock clock;

    private static final LocalDate SCHEDULE_DATE =
            LocalDate.of(2026, 12, 23);

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfiguration {

        @Bean
        @Primary
        public Clock fixedTestClock() {

            return Clock.fixed(
                    Instant.parse("2026-12-23T15:00:00Z"),
                    ZoneId.of("America/Sao_Paulo")
            );
        }
    }

    @Test
    @DisplayName("Deve disponibilizar todos os casos de uso")
    void shouldConfigureInputPorts() {

        assertAll(
                () -> assertNotNull(createTransfer),
                () -> assertNotNull(findTransfer),
                () -> assertNotNull(listTransfers),
                () -> assertNotNull(simulateTransferFee),
                () -> assertEquals(
                        ZoneId.of("America/Sao_Paulo"),
                        clock.getZone()
                )
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0,28.00",
            "5,12.00",
            "15,82.00",
            "25,69.00",
            "35,47.00",
            "45,17.00"
    })
    @DisplayName("Deve criar e persistir agendamentos nas seis faixas")
    void shouldCreateTransfersForAllFeeRules(
            long daysInAdvance,
            String expectedFee
    ) {

        long initialCount = jpaRepository.count();

        TransferResult result =
                createTransfer.execute(
                        createCommand(daysInAdvance)
                );

        assertAll(
                () -> assertNotNull(result.getId()),
                () -> assertEquals(
                        new BigDecimal(expectedFee),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        SCHEDULE_DATE,
                        result.getScheduleDate()
                ),
                () -> assertEquals(
                        initialCount + 1,
                        jpaRepository.count()
                )
        );
    }

    @Test
    @DisplayName("Deve consultar um agendamento criado")
    void shouldFindCreatedTransfer() {

        TransferResult created =
                createTransfer.execute(
                        createCommand(15)
                );

        TransferResult found =
                findTransfer.execute(created.getId());

        assertAll(
                () -> assertEquals(created.getId(), found.getId()),
                () -> assertEquals(created.getFeeAmount(), found.getFeeAmount()),
                () -> assertEquals(created.getTotalAmount(), found.getTotalAmount()),
                () -> assertEquals(created.getTransferDate(), found.getTransferDate())
        );
    }

    @Test
    @DisplayName("Deve consultar o extrato de agendamentos")
    void shouldListCreatedTransfers() {

        TransferResult first =
                createTransfer.execute(
                        createCommand(0)
                );

        TransferResult second =
                createTransfer.execute(
                        createCommand(15)
                );

        assertTrue(
                listTransfers.execute()
                        .stream()
                        .anyMatch(
                                result -> result.getId()
                                        .equals(first.getId())
                        )
        );

        assertTrue(
                listTransfers.execute()
                        .stream()
                        .anyMatch(
                                result -> result.getId()
                                        .equals(second.getId())
                        )
        );
    }

    @Test
    @DisplayName("Deve simular taxa sem persistir agendamento")
    void shouldSimulateWithoutPersistence() {

        long initialCount = jpaRepository.count();

        TransferFeeSimulationResult result =
                simulateTransferFee.execute(
                        new SimulateTransferFeeCommand(
                                new BigDecimal("1000.00"),
                                SCHEDULE_DATE.plusDays(15)
                        )
                );

        assertAll(
                () -> assertEquals(
                        new BigDecimal("82.00"),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("1082.00"),
                        result.getTotalAmount()
                ),
                () -> assertEquals(
                        15L,
                        result.getDaysInAdvance()
                ),
                () -> assertEquals(
                        initialCount,
                        jpaRepository.count()
                )
        );
    }

    @Test
    @DisplayName("Deve rejeitar prazo sem taxa sem persistir dados")
    void shouldRejectUnavailableFeeWithoutPersistence() {

        long initialCount = jpaRepository.count();

        CreateTransferCommand command = createCommand(51);

        assertThrows(
                FeeNotApplicableException.class,
                () -> createTransfer.execute(command)
        );

        assertEquals(
                initialCount,
                jpaRepository.count()
        );
    }

    @Test
    @DisplayName("Deve rejeitar data passada sem persistir dados")
    void shouldRejectPastDateWithoutPersistence() {

        long initialCount = jpaRepository.count();

        CreateTransferCommand command = createCommand(-1);

        assertThrows(
                InvalidTransferException.class,
                () -> createTransfer.execute(command)
        );

        assertEquals(
                initialCount,
                jpaRepository.count()
        );
    }

    @Test
    @DisplayName("Deve rejeitar contas iguais sem persistir dados")
    void shouldRejectEqualAccountsWithoutPersistence() {

        long initialCount = jpaRepository.count();

        CreateTransferCommand command =
                new CreateTransferCommand(
                        "0001234567",
                        "0001234567",
                        new BigDecimal("1000.00"),
                        SCHEDULE_DATE
                );

        assertThrows(
                InvalidTransferException.class,
                () -> createTransfer.execute(command)
        );

        assertEquals(
                initialCount,
                jpaRepository.count()
        );
    }

    @Test
    @DisplayName("Deve informar agendamento inexistente")
    void shouldRejectUnknownTransfer() {

        UUID transferId = UUID.randomUUID();

        assertThrows(
                TransferNotFoundException.class,
                () -> findTransfer.execute(transferId)
        );
    }

    private CreateTransferCommand createCommand(
            long daysInAdvance
    ) {

        return new CreateTransferCommand(
                "0001234567",
                "9876543210",
                new BigDecimal("1000.00"),
                SCHEDULE_DATE.plusDays(daysInAdvance)
        );
    }
}
