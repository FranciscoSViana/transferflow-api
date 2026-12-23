package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.port.input.ListTransfersInputPort;
import com.transferflowapi.transfer.application.port.output.TransferRepository;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.domain.model.TransferSchedule;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class ListTransfersUseCase
        implements ListTransfersInputPort {

    private final TransferRepository transferRepository;

    public ListTransfersUseCase(
            TransferRepository transferRepository
    ) {
        this.transferRepository = Objects.requireNonNull(
                transferRepository,
                "O repositório de transferências é obrigatório."
        );
    }

    @Override
    public List<TransferResult> execute() {

        return transferRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(
                                        TransferSchedule::getScheduleDate
                                )
                                .reversed()
                                .thenComparing(
                                        TransferSchedule::getId
                                )
                )
                .map(TransferResult::from)
                .collect(
                        Collectors.toUnmodifiableList()
                );
    }
}
