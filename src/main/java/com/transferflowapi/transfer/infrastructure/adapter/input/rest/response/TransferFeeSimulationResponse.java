package com.transferflowapi.transfer.infrastructure.adapter.input.rest.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(
        description = "Resultado da simulação financeira, incluindo a composição da taxa aplicável."
)
public final class TransferFeeSimulationResponse {

    @Schema(
            description = "Valor original da transferência em reais.",
            example = "1000.00",
            minimum = "0.01",
            required = true
    )
    private final BigDecimal transferAmount;

    @Schema(
            description = "Taxa financeira calculada.",
            example = "28.00",
            minimum = "0.00",
            required = true
    )
    private final BigDecimal feeAmount;

    @Schema(
            description = "Soma do valor da transferência e da taxa.",
            example = "1028.00",
            minimum = "0.01",
            required = true
    )
    private final BigDecimal totalAmount;

    @Schema(
            description = "Componente fixo da taxa financeira em reais.",
            example = "3.00",
            minimum = "0.00",
            required = true
    )
    private final BigDecimal fixedFee;

    @Schema(
            description = "Alíquota percentual em representação decimal. Por exemplo, 0.025 corresponde a 2,5%.",
            example = "0.025",
            minimum = "0.00",
            maximum = "0.082",
            required = true
    )
    private final BigDecimal percentageRate;

    @Schema(
            description = "Quantidade de dias entre a data atual e a data prevista para a transferência.",
            example = "0",
            minimum = "0",
            maximum = "50",
            required = true
    )
    private final long daysInAdvance;

    @Schema(
            description = "Data prevista para a transferência.",
            example = "2026-12-23",
            type = "string",
            format = "date",
            required = true
    )
    private final LocalDate transferDate;

    @Schema(
            description = "Data de referência utilizada para calcular a taxa.",
            example = "2026-12-23",
            type = "string",
            format = "date",
            required = true
    )
    private final LocalDate scheduleDate;

    public TransferFeeSimulationResponse(
            BigDecimal transferAmount,
            BigDecimal feeAmount,
            BigDecimal totalAmount,
            BigDecimal fixedFee,
            BigDecimal percentageRate,
            long daysInAdvance,
            LocalDate transferDate,
            LocalDate scheduleDate
    ) {
        this.transferAmount = transferAmount;
        this.feeAmount = feeAmount;
        this.totalAmount = totalAmount;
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
