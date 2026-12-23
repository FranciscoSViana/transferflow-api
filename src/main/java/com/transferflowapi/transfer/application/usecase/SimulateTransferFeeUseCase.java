package com.transferflowapi.transfer.application.usecase;

import com.transferflowapi.transfer.application.command.SimulateTransferFeeCommand;
import com.transferflowapi.transfer.application.port.input.SimulateTransferFeeInputPort;
import com.transferflowapi.transfer.application.result.TransferFeeSimulationResult;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.rule.TransferFeeRule;
import com.transferflowapi.transfer.domain.service.TransferFeeCalculator;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class SimulateTransferFeeUseCase
        implements SimulateTransferFeeInputPort {

    private final TransferFeeCalculator feeCalculator;
    private final Clock clock;

    public SimulateTransferFeeUseCase(
            TransferFeeCalculator feeCalculator,
            Clock clock
    ) {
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
    public TransferFeeSimulationResult execute(
            SimulateTransferFeeCommand command
    ) {

        if (command == null) {
            throw new InvalidTransferException(
                    "Os dados da simulação são obrigatórios."
            );
        }

        TransferAmount transferAmount =
                new TransferAmount(
                        command.getTransferAmount()
                );

        LocalDate scheduleDate =
                LocalDate.now(clock);

        LocalDate transferDate =
                command.getTransferDate();

        BigDecimal feeAmount =
                feeCalculator.calculate(
                        transferAmount,
                        scheduleDate,
                        transferDate
                );

        long daysInAdvance =
                ChronoUnit.DAYS.between(
                        scheduleDate,
                        transferDate
                );

        TransferFeeRule applicableRule =
                TransferFeeRule.findApplicableRule(
                        daysInAdvance
                );

        return new TransferFeeSimulationResult(
                transferAmount.getAmount(),
                feeAmount,
                applicableRule.getFixedFee(),
                applicableRule.getPercentageRate(),
                daysInAdvance,
                transferDate,
                scheduleDate
        );
    }
}
