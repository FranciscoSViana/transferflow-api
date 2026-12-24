package com.transferflowapi.shared.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpStatus;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Consistência dos status HTTP nos contratos de erro")
class ApiErrorStatusConsistencyTest {

    private static final String INSTANCE =
            "/api/v1/transfers";

    @ParameterizedTest
    @EnumSource(
            value = HttpStatus.class,
            names = {
                    "BAD_REQUEST",
                    "CONFLICT",
                    "PAYLOAD_TOO_LARGE",
                    "TOO_MANY_REQUESTS",
                    "INTERNAL_SERVER_ERROR",
                    "BAD_GATEWAY",
                    "SERVICE_UNAVAILABLE",
                    "GATEWAY_TIMEOUT"
            }
    )
    @DisplayName("Deve preservar o status HTTP explicitamente informado")
    void shouldPreserveExplicitHttpStatus(
            HttpStatus status
    ) {
        ApiErrorCode errorCode = status.is5xxServerError()
                ? ApiErrorCode.INTERNAL_SERVER_ERROR
                : ApiErrorCode.INVALID_PARAMETER;

        ApiErrorResponse response =
                ApiErrorResponse.ofStatus(
                        errorCode,
                        status,
                        "Falha durante a solicitação.",
                        INSTANCE
                );

        assertThat(response.getStatus())
                .isEqualTo(status.value());

        assertThat(response.getCode())
                .isEqualTo(errorCode.name());

        assertThat(response.getInstance())
                .isEqualTo(INSTANCE);

        assertThat(response.getErrors())
                .isEmpty();
    }

    @ParameterizedTest
    @EnumSource(
            value = HttpStatus.class,
            names = {
                    "CONTINUE",
                    "OK",
                    "CREATED",
                    "NO_CONTENT",
                    "FOUND",
                    "NOT_MODIFIED"
            }
    )
    @DisplayName("Deve rejeitar status que não representam erros")
    void shouldRejectNonErrorStatus(
            HttpStatus status
    ) {
        assertThatThrownBy(
                () -> ApiErrorResponse.ofStatus(
                        ApiErrorCode.INVALID_PARAMETER,
                        status,
                        "Erro.",
                        INSTANCE
                )
        ).isInstanceOf(
                IllegalArgumentException.class
        ).hasMessage(
                "O status HTTP deve representar um erro."
        );
    }

    @Test
    @DisplayName("Deve rejeitar status HTTP nulo")
    void shouldRejectNullHttpStatus() {

        assertThatThrownBy(
                () -> ApiErrorResponse.ofStatus(
                        ApiErrorCode.INVALID_PARAMETER,
                        null,
                        "Erro.",
                        INSTANCE
                )
        ).isInstanceOf(
                NullPointerException.class
        ).hasMessage(
                "O status HTTP é obrigatório."
        );
    }

    @Test
    @DisplayName("Deve rejeitar código de erro nulo na nova factory")
    void shouldRejectNullErrorCode() {

        assertThatThrownBy(
                () -> ApiErrorResponse.ofStatus(
                        null,
                        HttpStatus.BAD_REQUEST,
                        "Erro.",
                        INSTANCE
                )
        ).isInstanceOf(
                NullPointerException.class
        );
    }

    @Test
    @DisplayName("Deve rejeitar código nulo na factory de validação")
    void shouldRejectNullValidationErrorCode() {

        assertThatThrownBy(
                () -> ApiErrorResponse.withErrors(
                        null,
                        "Erro.",
                        INSTANCE,
                        List.of()
                )
        ).isInstanceOf(
                NullPointerException.class
        );
    }
}
