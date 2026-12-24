package com.transferflowapi.transfer.infrastructure.adapter.input.rest.request;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(
        description = "Dados necessários para criar um agendamento de transferência."
)
public final class CreateTransferRequest {

    @Schema(
            description = "Conta de origem com exatamente dez dígitos. Preserva zeros à esquerda.",
            example = "0001234567",
            type = "string",
            minLength = 10,
            maxLength = 10,
            pattern = "[0-9]{10}",
            required = true
    )
    @NotBlank(
            message = "A conta de origem é obrigatória."
    )
    @Pattern(
            regexp = "[0-9]{10}",
            message = "A conta de origem deve possuir exatamente dez dígitos."
    )
    private final String sourceAccount;

    @Schema(
            description = "Conta de destino com exatamente dez dígitos. Deve ser diferente da conta de origem.",
            example = "9876543210",
            type = "string",
            minLength = 10,
            maxLength = 10,
            pattern = "[0-9]{10}",
            required = true
    )
    @NotBlank(
            message = "A conta de destino é obrigatória."
    )
    @Pattern(
            regexp = "[0-9]{10}",
            message = "A conta de destino deve possuir exatamente dez dígitos."
    )
    private final String destinationAccount;

    @Schema(
            description = "Valor da transferência em reais, com até 17 dígitos inteiros e duas casas decimais.",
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
            description = "Data prevista para a transferência. Deve estar entre a data atual e os próximos 50 dias. Exemplo ilustrativo.",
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
    public CreateTransferRequest(
            @JsonProperty("sourceAccount")
            String sourceAccount,

            @JsonProperty("destinationAccount")
            String destinationAccount,

            @JsonProperty("transferAmount")
            BigDecimal transferAmount,

            @JsonProperty("transferDate")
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
