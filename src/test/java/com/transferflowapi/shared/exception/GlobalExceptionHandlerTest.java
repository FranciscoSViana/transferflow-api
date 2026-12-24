package com.transferflowapi.shared.exception;

import com.transferflowapi.transfer.application.exception.TransferNotFoundException;
import com.transferflowapi.transfer.domain.exception.FeeNotApplicableException;
import com.transferflowapi.transfer.domain.exception.InvalidTransferException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.Collections;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Tratamento global de exceções HTTP")
class GlobalExceptionHandlerTest {

    private static final String BASE_PATH =
            "/test/errors";

    private GlobalExceptionHandler handler;

    private MockMvc mockMvc;

    private LocalValidatorFactoryBean validator;

    @BeforeEach
    void setUp() {

        handler = new GlobalExceptionHandler();

        validator = new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders
                .standaloneSetup(
                        new ExceptionTestController()
                )
                .setControllerAdvice(handler)
                .setValidator(validator)
                .build();
    }

    @AfterEach
    void tearDown() {

        if (validator != null) {
            validator.close();
        }
    }

    @Test
    @DisplayName("Deve retornar 400 para transferência inválida")
    void shouldHandleInvalidTransfer() throws Exception {

        mockMvc.perform(
                        get(BASE_PATH + "/invalid-transfer")
                )
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_TRANSFER"))
                .andExpect(jsonPath("$.detail")
                        .value("Transferência inválida."))
                .andExpect(jsonPath("$.instance")
                        .value(BASE_PATH + "/invalid-transfer"))
                .andExpect(jsonPath("$.errors")
                        .doesNotExist());
    }

    @Test
    @DisplayName("Deve retornar 422 quando não houver taxa aplicável")
    void shouldHandleFeeNotApplicable() throws Exception {

        mockMvc.perform(
                        get(BASE_PATH + "/fee-not-applicable")
                )
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.code")
                        .value("FEE_NOT_APPLICABLE"))
                .andExpect(jsonPath("$.detail")
                        .value(
                                "Não existe taxa aplicável "
                                        + "para o prazo de 51 dias."
                        ));
    }

    @Test
    @DisplayName("Deve retornar 404 para transferência inexistente")
    void shouldHandleTransferNotFound() throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(
                        get(
                                BASE_PATH + "/not-found/{id}",
                                id
                        )
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code")
                        .value("TRANSFER_NOT_FOUND"));
    }

    @Test
    @DisplayName("Deve retornar erros de validação ordenados")
    void shouldHandleValidationErrors() throws Exception {

        mockMvc.perform(
                        post(BASE_PATH + "/validation")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content("{}")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors.length()")
                        .value(2))
                .andExpect(jsonPath("$.errors[0].field")
                        .value("destinationAccount"))
                .andExpect(jsonPath("$.errors[1].field")
                        .value("sourceAccount"))
                .andExpect(jsonPath(
                        "$.errors[0].rejectedValue"
                ).doesNotExist());
    }

    @Test
    @DisplayName("Deve retornar 400 para JSON malformado")
    void shouldHandleMalformedJson() throws Exception {

        mockMvc.perform(
                        post(BASE_PATH + "/validation")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                                .content("{")
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST_BODY"))
                .andExpect(jsonPath("$.trace")
                        .doesNotExist());
    }

    @Test
    @DisplayName("Deve retornar 400 para corpo ausente")
    void shouldHandleMissingRequestBody() throws Exception {

        mockMvc.perform(
                        post(BASE_PATH + "/validation")
                                .contentType(
                                        MediaType.APPLICATION_JSON
                                )
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_REQUEST_BODY"));
    }

    @Test
    @DisplayName("Deve retornar 400 para UUID inválido")
    void shouldHandleInvalidUuid() throws Exception {

        mockMvc.perform(
                        get(
                                BASE_PATH + "/not-found/{id}",
                                "invalid-uuid"
                        )
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code")
                        .value("INVALID_PARAMETER"));
    }

    @Test
    @DisplayName("Deve retornar 405 preservando o cabeçalho Allow")
    void shouldHandleUnsupportedMethod() throws Exception {

        mockMvc.perform(
                        put(BASE_PATH + "/validation")
                )
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().exists(
                        HttpHeaders.ALLOW
                ))
                .andExpect(header().string(
                        HttpHeaders.ALLOW,
                        HttpMethod.POST.name()
                ))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.code")
                        .value("METHOD_NOT_ALLOWED"));
    }

    @Test
    @DisplayName("Deve retornar 415 para conteúdo não suportado")
    void shouldHandleUnsupportedMediaType() throws Exception {

        mockMvc.perform(
                        post(BASE_PATH + "/validation")
                                .contentType(
                                        MediaType.TEXT_PLAIN
                                )
                                .content("invalid")
                )
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(header().exists(
                        HttpHeaders.ACCEPT
                ))
                .andExpect(header().string(
                        HttpHeaders.ACCEPT,
                        MediaType.APPLICATION_JSON_VALUE
                ))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.code")
                        .value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    @DisplayName("Deve retornar 406 para representação incompatível")
    void shouldHandleNotAcceptableMediaType() throws Exception {

        mockMvc.perform(
                        get(BASE_PATH + "/representation")
                                .accept(MediaType.IMAGE_PNG)
                )
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string(""));
    }

    @Test
    @DisplayName("Deve retornar 500 sem expor detalhes internos")
    void shouldHandleUnexpectedException() throws Exception {

        mockMvc.perform(
                        get(BASE_PATH + "/unexpected")
                )
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.code")
                        .value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.detail")
                        .value(
                                "Ocorreu um erro inesperado. "
                                        + "Tente novamente mais tarde."
                        ))
                .andExpect(jsonPath("$.trace")
                        .doesNotExist())
                .andExpect(jsonPath("$.exception")
                        .doesNotExist());
    }

    @Test
    @DisplayName("Deve tratar exceção de endpoint inexistente")
    void shouldHandleResourceNotFound() {

        String path = "/api/v1/unknown";

        NoHandlerFoundException exception =
                new NoHandlerFoundException(
                        "GET",
                        path,
                        new HttpHeaders()
                );

        ResponseEntity<Object> response =
                handler.handleNoHandlerFoundException(
                        exception,
                        new HttpHeaders(),
                        HttpStatus.NOT_FOUND,
                        createWebRequest(path)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getCode())
                .isEqualTo("RESOURCE_NOT_FOUND");

        assertThat(body.getInstance())
                .isEqualTo(path);
    }

    @Test
    @DisplayName("Deve tratar incompatibilidade de tipos")
    void shouldHandleTypeMismatchDirectly() {

        TypeMismatchException exception =
                new TypeMismatchException(
                        "invalid",
                        UUID.class
                );

        ResponseEntity<Object> response =
                handler.handleTypeMismatch(
                        exception,
                        new HttpHeaders(),
                        HttpStatus.BAD_REQUEST,
                        createWebRequest(BASE_PATH)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getCode())
                .isEqualTo("INVALID_PARAMETER");
    }

    @Test
    @DisplayName("Deve tratar falha interna do framework")
    void shouldHandleInternalFrameworkError() {

        ResponseEntity<Object> response =
                handler.handleExceptionInternal(
                        new IllegalStateException(
                                "Detalhe técnico interno."
                        ),
                        null,
                        new HttpHeaders(),
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        createWebRequest(BASE_PATH)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(
                        HttpStatus.INTERNAL_SERVER_ERROR
                );

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getCode())
                .isEqualTo("INTERNAL_SERVER_ERROR");

        assertThat(body.getDetail())
                .doesNotContain("Detalhe técnico interno");
    }

    @Test
    @DisplayName("Deve tratar falha de parâmetros do framework")
    void shouldHandleInternalClientError() {

        ResponseEntity<Object> response =
                handler.handleExceptionInternal(
                        new IllegalArgumentException(),
                        null,
                        new HttpHeaders(),
                        HttpStatus.BAD_REQUEST,
                        createWebRequest(BASE_PATH)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getCode())
                .isEqualTo("INVALID_PARAMETER");
    }

    // ==================================================
    // B04.3.R3 - COMPLEMENTAÇÃO DAS RAMIFICAÇÕES
    // ==================================================

    @Test
    @DisplayName("Deve tratar métodos suportados nulos sem criar cabeçalho Allow")
    void shouldHandleNullSupportedMethods() {

        HttpRequestMethodNotSupportedException exception =
                mock(
                        HttpRequestMethodNotSupportedException.class
                );

        when(exception.getSupportedHttpMethods())
                .thenReturn(null);

        HttpHeaders requestHeaders = new HttpHeaders();

        requestHeaders.set(
                "X-Request-Id",
                "method-null-test"
        );

        ResponseEntity<Object> response =
                handler.handleHttpRequestMethodNotSupported(
                        exception,
                        requestHeaders,
                        HttpStatus.METHOD_NOT_ALLOWED,
                        createWebRequest(BASE_PATH)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);

        assertThat(response.getHeaders()
                .containsKey(HttpHeaders.ALLOW))
                .isFalse();

        assertThat(response.getHeaders()
                .getContentType())
                .isEqualTo(
                        MediaType.APPLICATION_PROBLEM_JSON
                );

        assertThat(response.getHeaders()
                .getFirst("X-Request-Id"))
                .isEqualTo("method-null-test");

        assertThat(requestHeaders
                .containsKey(HttpHeaders.CONTENT_TYPE))
                .isFalse();

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getStatus())
                .isEqualTo(405);

        assertThat(body.getCode())
                .isEqualTo("METHOD_NOT_ALLOWED");

        assertThat(body.getInstance())
                .isEqualTo(BASE_PATH);

        assertThat(body.getErrors())
                .isEmpty();
    }

    @Test
    @DisplayName("Deve tratar métodos suportados vazios sem criar cabeçalho Allow")
    void shouldHandleEmptySupportedMethods() {

        HttpRequestMethodNotSupportedException exception =
                mock(
                        HttpRequestMethodNotSupportedException.class
                );

        when(exception.getSupportedHttpMethods())
                .thenReturn(Collections.emptySet());

        HttpHeaders requestHeaders = new HttpHeaders();

        requestHeaders.set(
                "X-Request-Id",
                "method-empty-test"
        );

        ResponseEntity<Object> response =
                handler.handleHttpRequestMethodNotSupported(
                        exception,
                        requestHeaders,
                        HttpStatus.METHOD_NOT_ALLOWED,
                        createWebRequest(BASE_PATH)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.METHOD_NOT_ALLOWED);

        assertThat(response.getHeaders()
                .containsKey(HttpHeaders.ALLOW))
                .isFalse();

        assertThat(response.getHeaders()
                .getContentType())
                .isEqualTo(
                        MediaType.APPLICATION_PROBLEM_JSON
                );

        assertThat(response.getHeaders()
                .getFirst("X-Request-Id"))
                .isEqualTo("method-empty-test");

        assertThat(requestHeaders
                .containsKey(HttpHeaders.CONTENT_TYPE))
                .isFalse();

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getStatus())
                .isEqualTo(405);

        assertThat(body.getCode())
                .isEqualTo("METHOD_NOT_ALLOWED");

        assertThat(body.getInstance())
                .isEqualTo(BASE_PATH);

        assertThat(body.getErrors())
                .isEmpty();
    }

    @Test
    @DisplayName("Deve tratar tipos de mídia vazios sem criar cabeçalho Accept")
    void shouldHandleEmptySupportedMediaTypes() {

        HttpMediaTypeNotSupportedException exception =
                mock(
                        HttpMediaTypeNotSupportedException.class
                );

        when(exception.getSupportedMediaTypes())
                .thenReturn(Collections.emptyList());

        HttpHeaders requestHeaders = new HttpHeaders();

        requestHeaders.set(
                "X-Request-Id",
                "media-empty-test"
        );

        ResponseEntity<Object> response =
                handler.handleHttpMediaTypeNotSupported(
                        exception,
                        requestHeaders,
                        HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                        createWebRequest(BASE_PATH)
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);

        assertThat(response.getHeaders()
                .containsKey(HttpHeaders.ACCEPT))
                .isFalse();

        assertThat(response.getHeaders()
                .getContentType())
                .isEqualTo(
                        MediaType.APPLICATION_PROBLEM_JSON
                );

        assertThat(response.getHeaders()
                .getFirst("X-Request-Id"))
                .isEqualTo("media-empty-test");

        assertThat(requestHeaders
                .containsKey(HttpHeaders.CONTENT_TYPE))
                .isFalse();

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getStatus())
                .isEqualTo(415);

        assertThat(body.getCode())
                .isEqualTo("UNSUPPORTED_MEDIA_TYPE");

        assertThat(body.getInstance())
                .isEqualTo(BASE_PATH);

        assertThat(body.getErrors())
                .isEmpty();
    }

    private ServletWebRequest createWebRequest(
            String path
    ) {
        MockHttpServletRequest request =
                new MockHttpServletRequest(
                        "GET",
                        path
                );

        return new ServletWebRequest(request);
    }

    @RestController
    @RequestMapping(BASE_PATH)
    public static class ExceptionTestController {

        @GetMapping("/invalid-transfer")
        public void invalidTransfer() {

            throw new InvalidTransferException(
                    "Transferência inválida."
            );
        }

        @GetMapping("/fee-not-applicable")
        public void feeNotApplicable() {

            throw new FeeNotApplicableException(51);
        }

        @GetMapping("/not-found/{id}")
        public void notFound(
                @PathVariable UUID id
        ) {
            throw new TransferNotFoundException(id);
        }

        @PostMapping(
                value = "/validation",
                consumes = MediaType.APPLICATION_JSON_VALUE
        )
        public ValidationTestRequest validate(
                @Valid @RequestBody
                ValidationTestRequest request
        ) {
            return request;
        }

        @GetMapping(
                value = "/representation",
                produces = MediaType.APPLICATION_JSON_VALUE
        )
        public String representation() {
            return "{}";
        }

        @GetMapping("/unexpected")
        public void unexpected() {

            throw new IllegalStateException(
                    "Informação técnica confidencial."
            );
        }
    }

    public static class ValidationTestRequest {

        @NotBlank(
                message = "A conta de origem é obrigatória."
        )
        private String sourceAccount;

        @NotBlank(
                message = "A conta de destino é obrigatória."
        )
        private String destinationAccount;

        public String getSourceAccount() {
            return sourceAccount;
        }

        public void setSourceAccount(
                String sourceAccount
        ) {
            this.sourceAccount = sourceAccount;
        }

        public String getDestinationAccount() {
            return destinationAccount;
        }

        public void setDestinationAccount(
                String destinationAccount
        ) {
            this.destinationAccount = destinationAccount;
        }
    }
}
