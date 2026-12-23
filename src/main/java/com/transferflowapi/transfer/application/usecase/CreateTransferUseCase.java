package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.port.input.CreateTransferInputPort;
import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.model.TransferSchedule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.AccountNumber;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;

import java.time.Clock;
import java.util.Objects;

public final class CreateTransferUseCase
        implements CreateTransferInputPort {

    private final TransferRepository transferRepository;
    private final TransferFeeCalculator feeCalculator;
    private final Clock clock;

    public CreateTransferUseCase(
            TransferRepository transferRepository,
            TransferFeeCalculator feeCalculator,
            Clock clock
    ) {
        this.transferRepository = Objects.requireNonNull(
                transferRepository,
                "O repositório de transferências é obrigatório."
        );

        this.feeCalculator = Objects.requireNonNull(
                feeCalculator,
                "A calculadora de taxas é obrigatória."
        );

        this.clock = Objects.requireNonNull(
                clock,
                "O relógio da aplicação é obrigatório."
        );
    }

    @Override
    public TransferResult execute(
            CreateTransferCommand command
    ) {

        if (command == null) {
            throw new InvalidTransferException(
                    "Os dados do agendamento são obrigatórios."
            );
        }

        AccountNumber sourceAccount =
                new AccountNumber(
                        command.getSourceAccount()
                );

        AccountNumber destinationAccount =
                new AccountNumber(
                        command.getDestinationAccount()
                );

        TransferAmount transferAmount =
                new TransferAmount(
                        command.getTransferAmount()
                );

        TransferSchedule transferSchedule =
                TransferSchedule.create(
                        sourceAccount,
                        destinationAccount,
                        transferAmount,
                        command.getTransferDate(),
                        clock,
                        feeCalculator
                );

        TransferSchedule savedTransfer =
                transferRepository.save(
                        transferSchedule
                );

        return TransferResult.from(savedTransfer);
    }
}
