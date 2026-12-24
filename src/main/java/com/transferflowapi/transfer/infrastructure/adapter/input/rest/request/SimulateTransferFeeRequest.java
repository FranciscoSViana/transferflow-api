package com.transferflowapi.transfer.infrastructure.adapter.input.rest.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Digits;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(
        description = "Dados necessários para simular a taxa financeira sem criar um agendamento."
)
public final class SimulateTransferFeeRequest {

    @Schema(
            description = "Valor da transferência em reais.",
            example = "1000.00",
            minimum = "0.01",
            maximum = "99999999999999999.99",
            multipleOf = 0.01,
            required = true
    )
    @NotNull(
            message = "O valor da transferência é obrigatório."
    )
    @DecimalMin(
            value = "0.01",
            message = "O valor da transferência deve ser maior que zero."
    )
    @Digits(
            integer = 17,
            fraction = 2,
            message = "O valor da transferência deve possuir até 17 dígitos inteiros e duas casas decimais."
    )
    private final BigDecimal transferAmount;

    @Schema(
            description = "Data prevista para a transferência, entre hoje e os próximos 50 dias. Exemplo ilustrativo.",
            example = "2026-12-23",
            type = "string",
            format = "date",
            required = true
    )
    @NotNull(
            message = "A data da transferência é obrigatória."
    )
    private final LocalDate transferDate;

    @JsonCreator
    public SimulateTransferFeeRequest(
            @JsonProperty("transferAmount")
            BigDecimal transferAmount,

            @JsonProperty("transferDate")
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
