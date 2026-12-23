package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.exception.TransferNotFoundException;
import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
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
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Caso de uso de consulta individual")
class FindTransferUseCaseTest {

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-23T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo")
    );

    private final TransferFeeCalculator feeCalculator =
            new TransferFeeCalculator();

    @Mock
    private TransferRepository transferRepository;

    private FindTransferUseCase useCase;

    @BeforeEach
    void setUp() {

        useCase = new FindTransferUseCase(
                transferRepository
        );
    }

    @Test
    @DisplayName("Deve encontrar um agendamento existente")
    void shouldFindExistingTransfer() {

        TransferSchedule transfer =
                createTransfer();

        when(
                transferRepository.findById(
                        transfer.getId()
                )
        ).thenReturn(
                Optional.of(transfer)
        );

        TransferResult result =
                useCase.execute(
                        transfer.getId()
                );

        assertAll(
                () -> assertEquals(
                        transfer.getId(),
                        result.getId()
                ),
                () -> assertEquals(
                        "0001234567",
                        result.getSourceAccount()
                ),
                () -> assertEquals(
                        "9876543210",
                        result.getDestinationAccount()
                ),
                () -> assertEquals(
                        new BigDecimal("1000.00"),
                        result.getTransferAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("82.00"),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("1082.00"),
                        result.getTotalAmount()
                ),
                () -> assertEquals(
                        transfer.getScheduleDate(),
                        result.getScheduleDate()
                ),
                () -> assertEquals(
                        transfer.getTransferDate(),
                        result.getTransferDate()
                )
        );

        verify(transferRepository).findById(
                transfer.getId()
        );

        verifyNoMoreInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Deve informar agendamento inexistente")
    void shouldThrowExceptionWhenTransferDoesNotExist() {

        UUID transferId =
                UUID.randomUUID();

        when(
                transferRepository.findById(transferId)
        ).thenReturn(
                Optional.empty()
        );

        TransferNotFoundException exception =
                assertThrows(
                        TransferNotFoundException.class,
                        () -> useCase.execute(transferId)
                );

        assertAll(
                () -> assertEquals(
                        transferId,
                        exception.getTransferId()
                ),
                () -> assertTrue(
                        exception.getMessage()
                                .contains(
                                        transferId.toString()
                                )
                )
        );

        verify(transferRepository).findById(
                transferId
        );
    }

    @Test
    @DisplayName("Deve rejeitar identificador nulo")
    void shouldRejectNullTransferId() {

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(null)
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Deve propagar falha de consulta")
    void shouldPropagateRepositoryFailure() {

        UUID transferId =
                UUID.randomUUID();

        IllegalStateException repositoryFailure =
                new IllegalStateException(
                        "Falha simulada de consulta."
                );

        when(
                transferRepository.findById(transferId)
        ).thenThrow(repositoryFailure);

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> useCase.execute(transferId)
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
                () -> new FindTransferUseCase(null)
        );
    }

    private TransferSchedule createTransfer() {

        return TransferSchedule.create(
                new AccountNumber("0001234567"),
                new AccountNumber("9876543210"),
                new TransferAmount(
                        new BigDecimal("1000.00")
                ),
                LocalDate.now(clock).plusDays(15),
                clock,
                feeCalculator
        );
    }
}
