package com.transferflowapi.shared.exception;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(
        description = "Detalhamento de um erro de validação associado a um campo da requisição."
)
public final class FieldErrorResponse {

    @Schema(
            description = "Nome do campo que apresentou erro.",
            example = "sourceAccount",
            required = true
    )
    private final String field;

    @Schema(
            description = "Mensagem de validação destinada ao consumidor da API.",
            example = "A conta de origem deve possuir exatamente dez dígitos.",
            required = true
    )
    private final String message;

    public FieldErrorResponse(
            String field,
            String message
    ) {
        this.field = field;
        this.message = message;
    }

    public String getField() {
        return field;
    }

    public String getMessage() {
        return message;
    }
}
