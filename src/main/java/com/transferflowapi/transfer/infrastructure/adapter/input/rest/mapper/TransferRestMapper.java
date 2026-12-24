package com.transferflowapi.transfer.infrastructure.adapter.input.rest.mapper;

import com.transferflowapi.transfer.application.command.CreateTransferCommand;
import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.application.result.TransferResult;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.CreateTransferRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.request.SimulateTransferFeeRequest;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.response.TransferFeeSimulationResponse;
import com.transferflowapi.transfer.infrastructure.adapter.input.rest.response.TransferResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Component
public final class TransferRestMapper {

    public CreateTransferCommand toCommand(
            CreateTransferRequest request
    ) {
        Objects.requireNonNull(
                request,
                "A requisição de agendamento é obrigatória."
        );

        return new CreateTransferCommand(
                request.getSourceAccount(),
                request.getDestinationAccount(),
                request.getTransferAmount(),
                request.getTransferDate()
        );
    }

    public SimulateTransferFeeCommand toCommand(
            SimulateTransferFeeRequest request
    ) {
        Objects.requireNonNull(
                request,
                "A requisição de simulação é obrigatória."
        );

        return new SimulateTransferFeeCommand(
                request.getTransferAmount(),
                request.getTransferDate()
        );
    }

    public TransferResponse toResponse(
            TransferResult result
    ) {
        Objects.requireNonNull(
                result,
                "O resultado do agendamento é obrigatório."
        );

        return new TransferResponse(
                result.getId(),
                result.getSourceAccount(),
                result.getDestinationAccount(),
                result.getTransferAmount(),
                result.getFeeAmount(),
                result.getTotalAmount(),
                result.getTransferDate(),
                result.getScheduleDate()
        );
    }

    public TransferFeeSimulationResponse toResponse(
            TransferFeeSimulationResult result
    ) {
        Objects.requireNonNull(
                result,
                "O resultado da simulação é obrigatório."
        );

        return new TransferFeeSimulationResponse(
                result.getTransferAmount(),
                result.getFeeAmount(),
                result.getTotalAmount(),
                result.getFixedFee(),
                result.getPercentageRate(),
                result.getDaysInAdvance(),
                result.getTransferDate(),
                result.getScheduleDate()
        );
    }

    public List<TransferResponse> toResponseList(
            List<TransferResult> results
    ) {
        Objects.requireNonNull(
                results,
                "A lista de agendamentos é obrigatória."
        );

        return results.stream()
                .map(this::toResponse)
                .collect(Collectors.toUnmodifiableList());
    }
}
