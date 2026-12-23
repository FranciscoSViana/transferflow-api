package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Caso de uso de criação de transferências")
class CreateTransferUseCaseTest {

    private static final String SOURCE_ACCOUNT =
            "0001234567";

    private static final String DESTINATION_ACCOUNT =
            "9876543210";

    private static final BigDecimal TRANSFER_AMOUNT =
            new BigDecimal("1000.00");

    private final Clock clock = Clock.fixed(
            Instant.parse("2026-12-23T15:00:00Z"),
            ZoneId.of("America/Sao_Paulo")
    );

    private final LocalDate currentDate =
            LocalDate.now(clock);

    private final TransferFeeCalculator feeCalculator =
            new TransferFeeCalculator();

    @Mock
    private TransferRepository transferRepository;

    private CreateTransferUseCase useCase;

    @BeforeEach
    void setUp() {

        useCase = new CreateTransferUseCase(
                transferRepository,
                feeCalculator,
                clock
        );
    }

    @Test
    @DisplayName("Deve criar e persistir um agendamento válido")
    void shouldCreateAndSaveTransfer() {

        when(
                transferRepository.save(
                        any(TransferSchedule.class)
                )
        ).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        TransferResult result =
                useCase.execute(
                        createValidCommand(currentDate)
                );

        ArgumentCaptor<TransferSchedule> captor =
                ArgumentCaptor.forClass(
                        TransferSchedule.class
                );

        verify(transferRepository).save(
                captor.capture()
        );

        TransferSchedule savedTransfer =
                captor.getValue();

        assertAll(
                () -> assertNotNull(result.getId()),
                () -> assertEquals(
                        savedTransfer.getId(),
                        result.getId()
                ),
                () -> assertEquals(
                        SOURCE_ACCOUNT,
                        result.getSourceAccount()
                ),
                () -> assertEquals(
                        DESTINATION_ACCOUNT,
                        result.getDestinationAccount()
                ),
                () -> assertEquals(
                        TRANSFER_AMOUNT,
                        result.getTransferAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("28.00"),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal("1028.00"),
                        result.getTotalAmount()
                ),
                () -> assertEquals(
                        currentDate,
                        result.getTransferDate()
                ),
                () -> assertEquals(
                        currentDate,
                        result.getScheduleDate()
                ),
                () -> assertEquals(
                        savedTransfer.getFeeAmount(),
                        result.getFeeAmount()
                )
        );

        verifyNoMoreInteractions(
                transferRepository
        );
    }

    @ParameterizedTest
    @CsvSource({
            "0, 28.00",
            "1, 12.00",
            "10, 12.00",
            "11, 82.00",
            "20, 82.00",
            "21, 69.00",
            "30, 69.00",
            "31, 47.00",
            "40, 47.00",
            "41, 17.00",
            "50, 17.00"
    })
    @DisplayName("Deve persistir a taxa correspondente ao prazo")
    void shouldPersistCorrectFee(
            long daysInAdvance,
            String expectedFee
    ) {

        when(
                transferRepository.save(
                        any(TransferSchedule.class)
                )
        ).thenAnswer(
                invocation -> invocation.getArgument(0)
        );

        TransferResult result =
                useCase.execute(
                        createValidCommand(
                                currentDate.plusDays(
                                        daysInAdvance
                                )
                        )
                );

        ArgumentCaptor<TransferSchedule> captor =
                ArgumentCaptor.forClass(
                        TransferSchedule.class
                );

        verify(transferRepository).save(
                captor.capture()
        );

        assertAll(
                () -> assertEquals(
                        new BigDecimal(expectedFee),
                        result.getFeeAmount()
                ),
                () -> assertEquals(
                        new BigDecimal(expectedFee),
                        captor.getValue().getFeeAmount()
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

        verifyNoInteractions(
                transferRepository
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "123",
            "12345678901",
            "123456789A"
    })
    @DisplayName("Não deve persistir conta de origem inválida")
    void shouldRejectInvalidSourceAccount(
            String sourceAccount
    ) {

        CreateTransferCommand command =
                new CreateTransferCommand(
                        sourceAccount,
                        DESTINATION_ACCOUNT,
                        TRANSFER_AMOUNT,
                        currentDate
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Não deve persistir conta de destino inválida")
    void shouldRejectInvalidDestinationAccount() {

        CreateTransferCommand command =
                new CreateTransferCommand(
                        SOURCE_ACCOUNT,
                        "INVALID",
                        TRANSFER_AMOUNT,
                        currentDate
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Não deve persistir contas iguais")
    void shouldRejectEqualAccounts() {

        CreateTransferCommand command =
                new CreateTransferCommand(
                        SOURCE_ACCOUNT,
                        SOURCE_ACCOUNT,
                        TRANSFER_AMOUNT,
                        currentDate
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "-100",
            "100.001"
    })
    @DisplayName("Não deve persistir valores inválidos")
    void shouldRejectInvalidAmount(String amount) {

        CreateTransferCommand command =
                new CreateTransferCommand(
                        SOURCE_ACCOUNT,
                        DESTINATION_ACCOUNT,
                        new BigDecimal(amount),
                        currentDate
                );

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(command)
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Não deve persistir data de transferência nula")
    void shouldRejectNullTransferDate() {

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(
                        createValidCommand(null)
                )
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Não deve persistir transferência para data passada")
    void shouldRejectPastTransferDate() {

        assertThrows(
                InvalidTransferException.class,
                () -> useCase.execute(
                        createValidCommand(
                                currentDate.minusDays(1)
                        )
                )
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @ParameterizedTest
    @ValueSource(longs = {51, 60, 365})
    @DisplayName("Não deve persistir transferência sem taxa aplicável")
    void shouldRejectUnsupportedDays(
            long daysInAdvance
    ) {

        assertThrows(
                FeeNotApplicableException.class,
                () -> useCase.execute(
                        createValidCommand(
                                currentDate.plusDays(
                                        daysInAdvance
                                )
                        )
                )
        );

        verifyNoInteractions(
                transferRepository
        );
    }

    @Test
    @DisplayName("Deve propagar falha de persistência")
    void shouldPropagatePersistenceFailure() {

        IllegalStateException persistenceFailure =
                new IllegalStateException(
                        "Falha simulada de persistência."
                );

        when(
                transferRepository.save(
                        any(TransferSchedule.class)
                )
        ).thenThrow(persistenceFailure);

        IllegalStateException exception =
                assertThrows(
                        IllegalStateException.class,
                        () -> useCase.execute(
                                createValidCommand(
                                        currentDate
                                )
                        )
                );

        assertSame(
                persistenceFailure,
                exception
        );

        verify(transferRepository).save(
                any(TransferSchedule.class)
        );
    }

    @Test
    @DisplayName("Deve rejeitar dependências obrigatórias nulas")
    void shouldRejectNullDependencies() {

        assertAll(
                () -> assertThrows(
                        NullPointerException.class,
                        () -> new CreateTransferUseCase(
                                null,
                                feeCalculator,
                                clock
                        )
                ),
                () -> assertThrows(
                        NullPointerException.class,
                        () -> new CreateTransferUseCase(
                                transferRepository,
                                null,
                                clock
                        )
                ),
                () -> assertThrows(
                        NullPointerException.class,
                        () -> new CreateTransferUseCase(
                                transferRepository,
                                feeCalculator,
                                null
                        )
                )
        );
    }

    private CreateTransferCommand createValidCommand(
            LocalDate transferDate
    ) {

        return new CreateTransferCommand(
                SOURCE_ACCOUNT,
                DESTINATION_ACCOUNT,
                TRANSFER_AMOUNT,
                transferDate
        );
    }
}
