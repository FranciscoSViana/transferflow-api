package com.transferflowapi.shared.exception;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Contrato padronizado de erros da API")
class ApiErrorResponseTest {

    private static final String INSTANCE =
            "/api/v1/transfers";

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    @ParameterizedTest
    @EnumSource(ApiErrorCode.class)
    @DisplayName("Deve representar corretamente cada código de erro")
    void shouldRepresentEveryErrorCode(
            ApiErrorCode errorCode
    ) {
        ApiErrorResponse response =
                ApiErrorResponse.of(
                        errorCode,
                        "Detalhe do erro.",
                        INSTANCE
                );

        assertThat(response.getType())
                .startsWith("urn:transferflow:error:");

        assertThat(response.getTitle())
                .isEqualTo(errorCode.getTitle());

        assertThat(response.getStatus())
                .isEqualTo(errorCode.getStatus().value());

        assertThat(response.getCode())
                .isEqualTo(errorCode.name());

        assertThat(response.getDetail())
                .isEqualTo("Detalhe do erro.");

        assertThat(response.getInstance())
                .isEqualTo(INSTANCE);

        assertThat(response.getErrors())
                .isEmpty();
    }

    @Test
    @DisplayName("Deve representar erros de validação dos campos")
    void shouldRepresentFieldErrors() {

        FieldErrorResponse fieldError =
                new FieldErrorResponse(
                        "sourceAccount",
                        "A conta de origem é obrigatória."
                );

        ApiErrorResponse response =
                ApiErrorResponse.withErrors(
                        ApiErrorCode.VALIDATION_ERROR,
                        "Campos inválidos.",
                        INSTANCE,
                        List.of(fieldError)
                );

        assertThat(response.getErrors())
                .hasSize(1);

        assertThat(response.getErrors().get(0).getField())
                .isEqualTo("sourceAccount");

        assertThat(response.getErrors().get(0).getMessage())
                .isEqualTo("A conta de origem é obrigatória.");
    }

    @Test
    @DisplayName("Deve realizar cópia defensiva dos erros")
    void shouldDefensivelyCopyFieldErrors() {

        List<FieldErrorResponse> errors =
                new ArrayList<>();

        errors.add(
                new FieldErrorResponse(
                        "sourceAccount",
                        "Campo inválido."
                )
        );

        ApiErrorResponse response =
                ApiErrorResponse.withErrors(
                        ApiErrorCode.VALIDATION_ERROR,
                        "Campos inválidos.",
                        INSTANCE,
                        errors
                );

        errors.clear();

        assertThat(response.getErrors())
                .hasSize(1);
    }

    @Test
    @DisplayName("Não deve permitir alteração dos erros")
    void shouldReturnImmutableFieldErrors() {

        ApiErrorResponse response =
                ApiErrorResponse.of(
                        ApiErrorCode.INVALID_TRANSFER,
                        "Transferência inválida.",
                        INSTANCE
                );

        List<FieldErrorResponse> errors = response.getErrors();
        FieldErrorResponse fieldError = new FieldErrorResponse(
                "transferAmount",
                "Campo inválido."
        );

        assertThatThrownBy(
                () -> errors.add(fieldError)
        ).isInstanceOf(
                UnsupportedOperationException.class
        );
    }

    @Test
    @DisplayName("Deve rejeitar código de erro nulo")
    void shouldRejectNullErrorCode() {

        assertThatThrownBy(
                () -> ApiErrorResponse.of(
                        null,
                        "Erro.",
                        INSTANCE
                )
        ).isInstanceOf(
                NullPointerException.class
        );
    }

    @Test
    @DisplayName("Deve omitir erros de campos quando inexistentes")
    void shouldOmitEmptyFieldErrors() throws Exception {

        ApiErrorResponse response =
                ApiErrorResponse.of(
                        ApiErrorCode.FEE_NOT_APPLICABLE,
                        "Taxa não aplicável.",
                        INSTANCE
                );

        JsonNode json = objectMapper.readTree(
                objectMapper.writeValueAsString(response)
        );

        assertThat(json.has("errors"))
                .isFalse();

        assertThat(json.get("status").asInt())
                .isEqualTo(422);

        assertThat(json.get("code").asText())
                .isEqualTo("FEE_NOT_APPLICABLE");
    }

    @Test
    @DisplayName("Deve serializar os erros de validação")
    void shouldSerializeFieldErrors() throws Exception {

        ApiErrorResponse response =
                ApiErrorResponse.withErrors(
                        ApiErrorCode.VALIDATION_ERROR,
                        "Campos inválidos.",
                        INSTANCE,
                        List.of(
                                new FieldErrorResponse(
                                        "transferAmount",
                                        "O valor é obrigatório."
                                )
                        )
                );

        JsonNode json = objectMapper.readTree(
                objectMapper.writeValueAsString(response)
        );

        assertThat(json.get("errors").isArray())
                .isTrue();

        assertThat(json.get("errors").size())
                .isEqualTo(1);

        assertThat(
                json.get("errors")
                        .get(0)
                        .get("field")
                        .asText()
        ).isEqualTo("transferAmount");

        assertThat(
                json.get("errors")
                        .get(0)
                        .has("rejectedValue")
        ).isFalse();
    }
}
