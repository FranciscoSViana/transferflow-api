package com.transferflowapi.transfer.application.command;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class SimulateTransferFeeCommand {

    private final BigDecimal transferAmount;
    private final LocalDate transferDate;

    public SimulateTransferFeeCommand(
            BigDecimal transferAmount,
            LocalDate transferDate
    ) {
        this.transferAmount = transferAmount;
        this.transferDate = transferDate;
    }

    public BigDecimal getTransferAmount() {
        return transferAmount;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }
}
