package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Caso de uso de consulta do extrato")
class ListTransfersUseCaseTest {

    private static final ZoneId TIME_ZONE =
            ZoneId.of("America/Sao_Paulo");

    private final TransferFeeCalculator feeCalculator =
            new TransferFeeCalculator();

    @Mock
    private TransferRepository transferRepository;

    private ListTransfersUseCase useCase;

    @BeforeEach
    void setUp() {

        useCase = new ListTransfersUseCase(
                transferRepository
        );
    }

    @Test
    @DisplayName("Deve retornar extrato vazio")
    void shouldReturnEmptyStatement() {

        when(
                transferRepository.findAll()
        ).thenReturn(List.of());

        List<TransferResult> result =
                useCase.execute();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(transferRepository).findAll();

        verifyNoMoreInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Deve retornar todos os agendamentos")
    void shouldReturnAllTransfers() {

        TransferSchedule first =
                createTransfer(
                        LocalDate.of(2026, 12, 20),
                        0
                );

        TransferSchedule second =
                createTransfer(
                        LocalDate.of(2026, 12, 21),
                        11
                );

        when(
                transferRepository.findAll()
        ).thenReturn(
                List.of(first, second)
        );

        List<TransferResult> result =
                useCase.execute();

        assertAll(
                () -> assertEquals(2, result.size()),
                () -> assertEquals(
                        second.getId(),
                        result.get(0).getId()
                ),
                () -> assertEquals(
                        first.getId(),
                        result.get(1).getId()
                ),
                () -> assertEquals(
                        second.getFeeAmount(),
                        result.get(0).getFeeAmount()
                ),
                () -> assertEquals(
                        first.getFeeAmount(),
                        result.get(1).getFeeAmount()
                )
        );

        verify(transferRepository).findAll();
    }

    @Test
    @DisplayName("Deve ordenar pela data de agendamento decrescente")
    void shouldSortByScheduleDateDescending() {

        TransferSchedule oldest =
                createTransfer(
                        LocalDate.of(2026, 12, 20),
                        0
                );

        TransferSchedule newest =
                createTransfer(
                        LocalDate.of(2026, 12, 23),
                        0
                );

        TransferSchedule intermediate =
                createTransfer(
                        LocalDate.of(2026, 12, 21),
                        0
                );

        when(
                transferRepository.findAll()
        ).thenReturn(
                List.of(
                        oldest,
                        newest,
                        intermediate
                )
        );

        List<TransferResult> result =
                useCase.execute();

        assertEquals(
                List.of(
                        newest.getId(),
                        intermediate.getId(),
                        oldest.getId()
                ),
                result.stream()
                        .map(TransferResult::getId)
                        .collect(Collectors.toList())
        );
    }

    @Test
    @DisplayName("Deve utilizar UUID como critério de desempate")
    void shouldSortByIdWhenScheduleDatesAreEqual() {

        LocalDate scheduleDate =
                LocalDate.of(2026, 12, 23);

        TransferSchedule first =
                createTransfer(scheduleDate, 0);

        TransferSchedule second =
                createTransfer(scheduleDate, 10);

        TransferSchedule third =
                createTransfer(scheduleDate, 20);

        List<UUID> expectedIds =
                List.of(
                                first.getId(),
                                second.getId(),
                                third.getId()
                        )
                        .stream()
                        .sorted(Comparator.naturalOrder())
                        .collect(Collectors.toList());

        when(
                transferRepository.findAll()
        ).thenReturn(
                List.of(third, first, second)
        );

        List<UUID> actualIds =
                useCase.execute()
                        .stream()
                        .map(TransferResult::getId)
                        .collect(Collectors.toList());

        assertEquals(
                expectedIds,
                actualIds
        );
    }

    @Test
    @DisplayName("Deve preservar os valores financeiros históricos")
    void shouldPreserveHistoricalFee() {

        TransferSchedule historicalTransfer =
                createTransfer(
                        LocalDate.of(2020, 1, 1),
                        15
                );

        when(
                transferRepository.findAll()
        ).thenReturn(
                List.of(historicalTransfer)
        );

        TransferResult result =
                useCase.execute().get(0);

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
                        LocalDate.of(2020, 1, 1),
                        result.getScheduleDate()
                )
        );
    }

    @Test
    @DisplayName("Deve retornar lista imutável")
    void shouldReturnUnmodifiableList() {

        when(
                transferRepository.findAll()
        ).thenReturn(
                List.of(
                        createTransfer(
                                LocalDate.of(2026, 12, 23),
                                0
                        )
                )
        );

        List<TransferResult> result =
                useCase.execute();

        assertThrows(
                UnsupportedOperationException.class,
                result::clear
        );
    }

    @Test
    @DisplayName("Deve propagar falha na consulta")
    void shouldPropagateRepositoryFailure() {

        IllegalStateException repositoryFailure =
                new IllegalStateException(
                        "Falha simulada de consulta."
                );

        when(
                transferRepository.findAll()
        ).thenThrow(repositoryFailure);

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        useCase::execute
                );

        assertSame(
                repositoryFailure,
                exception
        );
    }

    @Test
    @DisplayName("Deve rejeitar repositório nulo")
    void shouldRejectNullRepository() {

        assertThrows(
                NullPointerException.class,
                () -> new ListTransfersUseCase(null)
        );
    }

    private TransferSchedule createTransfer(
            LocalDate scheduleDate,
            long daysInAdvance
    ) {

        Clock clock = Clock.fixed(
                scheduleDate
                        .atStartOfDay(TIME_ZONE)
                        .toInstant(),
                TIME_ZONE
        );

        return TransferSchedule.create(
                new AccountNumber("0001234567"),
                new AccountNumber("9876543210"),
                new TransferAmount(
                        new BigDecimal("1000.00")
                ),
                scheduleDate.plusDays(daysInAdvance),
                clock,
                feeCalculator
        );
    }
}
