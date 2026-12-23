package com.transferflowapi.transfer.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class CreateTransferCommand {

    private final String sourceAccount;
    private final String destinationAccount;
    private final BigDecimal transferAmount;
    private final LocalDate transferDate;

    public CreateTransferCommand(
            String sourceAccount,
            String destinationAccount,
            BigDecimal transferAmount,
            LocalDate transferDate
    ) {
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.transferAmount = transferAmount;
        this.transferDate = transferDate;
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

    public LocalDate getTransferDate() {
        return transferDate;
    }
}
