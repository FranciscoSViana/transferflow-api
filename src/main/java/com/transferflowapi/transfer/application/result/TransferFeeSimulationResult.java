package com.transferflowapi.transfer.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class TransferFeeSimulationResult {

    private final BigDecimal transferAmount;
    private final BigDecimal feeAmount;
    private final BigDecimal totalAmount;
    private final BigDecimal fixedFee;
    private final BigDecimal percentageRate;
    private final long daysInAdvance;
    private final LocalDate transferDate;
    private final LocalDate scheduleDate;

    public TransferFeeSimulationResult(
            BigDecimal transferAmount,
            BigDecimal feeAmount,
            BigDecimal fixedFee,
            BigDecimal percentageRate,
            long daysInAdvance,
            LocalDate transferDate,
            LocalDate scheduleDate
    ) {
        this.transferAmount = transferAmount;
        this.feeAmount = feeAmount;
        this.totalAmount = transferAmount.add(feeAmount);
        this.fixedFee = fixedFee;
        this.percentageRate = percentageRate;
        this.daysInAdvance = daysInAdvance;
        this.transferDate = transferDate;
        this.scheduleDate = scheduleDate;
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

    public BigDecimal getFixedFee() {
        return fixedFee;
    }

    public BigDecimal getPercentageRate() {
        return percentageRate;
    }

    public long getDaysInAdvance() {
        return daysInAdvance;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public LocalDate getScheduleDate() {
        return scheduleDate;
    }
}
