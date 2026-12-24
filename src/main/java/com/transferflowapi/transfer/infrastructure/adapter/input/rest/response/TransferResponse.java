package com.transferflowapi.transfer.infrastructure.adapter.input.rest.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Schema(
        description = "Representação de um agendamento de transferência financeira."
)
public final class TransferResponse {

    @Schema(
            description = "Identificador único do agendamento.",
            example = "550e8400-e29b-41d4-a716-446655440000",
            type = "string",
            format = "uuid",
            required = true
    )
    private final UUID id;

    @Schema(
            description = "Conta de origem.",
            example = "0001234567",
            type = "string",
            minLength = 10,
            maxLength = 10,
            pattern = "[0-9]{10}",
            required = true
    )
    private final String sourceAccount;

    @Schema(
            description = "Conta de destino.",
            example = "9876543210",
            type = "string",
            minLength = 10,
            maxLength = 10,
            pattern = "[0-9]{10}",
            required = true
    )
    private final String destinationAccount;

    @Schema(
            description = "Valor original da transferência em reais.",
            example = "1000.00",
            minimum = "0.01",
            required = true
    )
    private final BigDecimal transferAmount;

    @Schema(
            description = "Taxa financeira calculada pelo servidor e registrada no agendamento.",
            example = "28.00",
            minimum = "0.00",
            required = true
    )
    private final BigDecimal feeAmount;

    @Schema(
            description = "Valor total da operação, correspondente à soma do valor da transferência e da taxa.",
            example = "1028.00",
            minimum = "0.01",
            required = true
    )
    private final BigDecimal totalAmount;

    @Schema(
            description = "Data prevista para a transferência.",
            example = "2026-12-23",
            type = "string",
            format = "date",
            required = true
    )
    private final LocalDate transferDate;

    @Schema(
            description = "Data em que o agendamento foi criado, calculada pelo servidor no fuso horário de São Paulo.",
            example = "2026-12-23",
            type = "string",
            format = "date",
            required = true
    )
    private final LocalDate scheduleDate;

    public TransferResponse(
            UUID id,
            String sourceAccount,
            String destinationAccount,
            BigDecimal transferAmount,
            BigDecimal feeAmount,
            BigDecimal totalAmount,
            LocalDate transferDate,
            LocalDate scheduleDate
    ) {
        this.id = id;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.transferAmount = transferAmount;
        this.feeAmount = feeAmount;
        this.totalAmount = totalAmount;
        this.transferDate = transferDate;
        this.scheduleDate = scheduleDate;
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
