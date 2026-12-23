package com.transferflowapi.transfer.domain.service;

import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import com.transferflowapi.transfer.domain.rule.TransferFeeRule;
import com.transferflowapi.transfer.domain.valueobject.TransferAmount;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class TransferFeeCalculator {

    public BigDecimal calculate(
            TransferAmount transferAmount,
            LocalDate scheduleDate,
            LocalDate transferDate
    ) {

        validateParameters(
                transferAmount,
                scheduleDate,
                transferDate
        );

        long daysInAdvance = ChronoUnit.DAYS.between(
                scheduleDate,
                transferDate
        );

        TransferFeeRule applicableRule =
                TransferFeeRule.findApplicableRule(
                        daysInAdvance
                );

        return applicableRule.calculateFee(transferAmount);
    }

    private void validateParameters(
            TransferAmount transferAmount,
            LocalDate scheduleDate,
            LocalDate transferDate
    ) {

        if (transferAmount == null) {
            throw new InvalidTransferException(
                    "O valor da transferência é obrigatório."
            );
        }

        if (scheduleDate == null) {
            throw new InvalidTransferException(
                    "A data de agendamento é obrigatória."
            );
        }

        if (transferDate == null) {
            throw new InvalidTransferException(
                    "A data de transferência é obrigatória."
            );
        }

        if (transferDate.isBefore(scheduleDate)) {
            throw new InvalidTransferException(
                    "A data de transferência não pode ser anterior "
                            + "à data de agendamento."
            );
        }
    }
}
