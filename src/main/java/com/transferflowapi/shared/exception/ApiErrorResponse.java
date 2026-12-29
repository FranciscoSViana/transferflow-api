package com.transferflowapi.shared.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Schema(
        description = "Representação padronizada de erros HTTP no formato Problem Details."
)
public final class ApiErrorResponse {

    private static final String REQUIRED_ERROR_CODE_MESSAGE =
            "O código do erro é obrigatório.";

    @Schema(
            description = "Identificador do tipo de problema.",
            example = "urn:transferflow:error:validation-error",
            required = true
    )
    private final String type;

    @Schema(
            description = "Título resumido do problema.",
            example = "Erro de validação",
            required = true
    )
    private final String title;

    @Schema(
            description = "Código de status HTTP.",
            example = "400",
            minimum = "400",
            maximum = "599",
            required = true
    )
    private final int status;

    @Schema(
            description = "Descrição do problema ocorrido.",
            example = "Um ou mais campos da requisição são inválidos.",
            required = true
    )
    private final String detail;

    @Schema(
            description = "Caminho da requisição que originou o problema.",
            example = "/api/v1/transfers",
            required = true
    )
    private final String instance;

    @Schema(
            description = "Código estável do erro para tratamento programático.",
            example = "VALIDATION_ERROR",
            allowableValues = {
                    "VALIDATION_ERROR",
                    "INVALID_TRANSFER",
                    "INVALID_REQUEST_BODY",
                    "INVALID_PARAMETER",
                    "TRANSFER_NOT_FOUND",
                    "RESOURCE_NOT_FOUND",
                    "METHOD_NOT_ALLOWED",
                    "NOT_ACCEPTABLE",
                    "UNSUPPORTED_MEDIA_TYPE",
                    "FEE_NOT_APPLICABLE",
                    "INTERNAL_SERVER_ERROR"
            },
            required = true
    )
    private final String code;

    @Schema(
            description = "Erros específicos de validação. O atributo é omitido quando não existem erros de campos."
    )
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private final List<FieldErrorResponse> errors;

    private ApiErrorResponse(
            ApiErrorCode errorCode,
            HttpStatus httpStatus,
            String detail,
            String instance,
            List<FieldErrorResponse> errors
    ) {
        Objects.requireNonNull(
                errorCode,
                REQUIRED_ERROR_CODE_MESSAGE
        );

        Objects.requireNonNull(
                httpStatus,
                "O status HTTP é obrigatório."
        );

        if (!httpStatus.isError()) {

            throw new IllegalArgumentException(
                    "O status HTTP deve representar um erro."
            );
        }

        this.type = "urn:transferflow:error:"
                + errorCode.name()
                .toLowerCase(Locale.ROOT)
                .replace('_', '-');

        this.title = errorCode.getTitle();
        this.status = httpStatus.value();
        this.detail = detail;
        this.instance = instance;
        this.code = errorCode.name();
        this.errors = List.copyOf(errors);
    }

    public static ApiErrorResponse of(
            ApiErrorCode errorCode,
            String detail,
            String instance
    ) {
        Objects.requireNonNull(
                errorCode,
                REQUIRED_ERROR_CODE_MESSAGE
        );

        return new ApiErrorResponse(
                errorCode,
                errorCode.getStatus(),
                detail,
                instance,
                List.of()
        );
    }

    public static ApiErrorResponse ofStatus(
            ApiErrorCode errorCode,
            HttpStatus httpStatus,
            String detail,
            String instance
    ) {
        return new ApiErrorResponse(
                errorCode,
                httpStatus,
                detail,
                instance,
                List.of()
        );
    }

    public static ApiErrorResponse withErrors(
            ApiErrorCode errorCode,
            String detail,
            String instance,
            List<FieldErrorResponse> errors
    ) {
        Objects.requireNonNull(
                errorCode,
                REQUIRED_ERROR_CODE_MESSAGE
        );

        return new ApiErrorResponse(
                errorCode,
                errorCode.getStatus(),
                detail,
                instance,
                errors
        );
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public int getStatus() {
        return status;
    }

    public String getDetail() {
        return detail;
    }

    public String getInstance() {
        return instance;
    }

    public String getCode() {
        return code;
    }

    public List<FieldErrorResponse> getErrors() {
        return errors;
    }
}
