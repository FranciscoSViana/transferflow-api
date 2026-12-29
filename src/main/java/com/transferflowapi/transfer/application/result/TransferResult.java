package com.transferflowapi.transfer.application.result;

import com.transferflowapi.transfer.domain.model.TransferSchedule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public final class TransferResult {

    private final UUID id;
    private final String sourceAccount;
    private final String destinationAccount;
    private final BigDecimal transferAmount;
    private final BigDecimal feeAmount;
    private final BigDecimal totalAmount;
    private final LocalDate transferDate;
    private final LocalDate scheduleDate;

    private TransferResult(
            TransferSchedule transferSchedule
    ) {
        this.id = transferSchedule.getId();
        this.sourceAccount = transferSchedule.getSourceAccount().getNumber();
        this.destinationAccount = transferSchedule.getDestinationAccount().getNumber();
        this.transferAmount = transferSchedule.getTransferAmount().getAmount();
        this.feeAmount = transferSchedule.getFeeAmount();
        this.totalAmount = transferSchedule.getTotalAmount();
        this.transferDate = transferSchedule.getTransferDate();
        this.scheduleDate = transferSchedule.getScheduleDate();
    }

    public static TransferResult from(
            TransferSchedule transferSchedule
    ) {

        Objects.requireNonNull(
                transferSchedule,
                "O agendamento é obrigatório."
        );

        return new TransferResult(transferSchedule);
    }

    public UUID getId() {
        return id;
    }

    public String getSourceAccount() {
        return sourceAccount;
    }

    public String getDestinationAccount() {
        return destinationAccount;
    }

    public BigDecimal getTransferAmount() {
        return transferAmount;
    }

    public BigDecimal getFeeAmount() {
        return feeAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }
}
