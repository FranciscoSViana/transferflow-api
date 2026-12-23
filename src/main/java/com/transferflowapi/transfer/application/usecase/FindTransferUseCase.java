package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.exception.TransferNotFoundException;
import com.transferflowapi.transfer.application.port.input.FindTransferInputPort;
import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;

import java.util.Objects;
import java.util.UUID;

public final class FindTransferUseCase
        implements FindTransferInputPort {

    private final TransferRepository transferRepository;

    public FindTransferUseCase(
            TransferRepository transferRepository
    ) {
        this.transferRepository = Objects.requireNonNull(
                transferRepository,
                "O repositório de transferências é obrigatório."
        );
    }

    @Override
    public TransferResult execute(UUID transferId) {

        if (transferId == null) {
            throw new InvalidTransferException(
                    "O identificador do agendamento é obrigatório."
            );
        }

        return transferRepository.findById(transferId)
                .map(TransferResult::from)
                .orElseThrow(
                        () -> new TransferNotFoundException(
                                transferId
                        )
                );
    }
}
