package com.transferflowapi.shared.exception;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Segurança e consistência do tratamento de exceções")
class GlobalExceptionHandlerSecurityTest {

    private static final String PATH =
            "/api/v1/transfers";

    private static final String SENSITIVE_MESSAGE =
            "senha=valor-confidencial-de-teste";

    private static final String SENSITIVE_CAUSE =
            "token=credencial-confidencial-de-teste";

    private GlobalExceptionHandler handler;

    private Logger logger;

    private Level previousLevel;

    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {

        handler = new GlobalExceptionHandler();

        logger = (Logger) LoggerFactory.getLogger(
                GlobalExceptionHandler.class
        );

        previousLevel = logger.getLevel();

        logger.setLevel(Level.ERROR);

        appender = new ListAppender<>();

        appender.start();

        logger.addAppender(appender);
    }

    @AfterEach
    void tearDown() {

        logger.detachAppender(appender);

        appender.stop();

        logger.setLevel(previousLevel);
    }

    @Test
    @DisplayName("Não deve registrar mensagens ou causas confidenciais")
    void shouldSanitizeUnexpectedExceptionLogs() {

        IllegalStateException exception =
                new IllegalStateException(
                        SENSITIVE_MESSAGE,
                        new RuntimeException(
                                SENSITIVE_CAUSE
                        )
                );

        ResponseEntity<Object> response =
                handler.handleUnexpectedException(
                        exception,
                        createRequest()
                );

        assertThat(response.getStatusCode())
                .isEqualTo(
                        HttpStatus.INTERNAL_SERVER_ERROR
                );

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getStatus())
                .isEqualTo(500);

        assertThat(body.getDetail())
                .doesNotContain(
                        SENSITIVE_MESSAGE,
                        SENSITIVE_CAUSE
                );

        assertSanitizedLog(500);
    }

    @ParameterizedTest
    @EnumSource(
            value = HttpStatus.class,
            names = {
                    "INTERNAL_SERVER_ERROR",
                    "BAD_GATEWAY",
                    "SERVICE_UNAVAILABLE",
                    "GATEWAY_TIMEOUT"
            }
    )
    @DisplayName("Deve preservar erros 5xx sem expor detalhes internos")
    void shouldPreserveAndSanitizeServerErrors(
            HttpStatus status
    ) {
        HttpHeaders headers = new HttpHeaders();

        headers.add(
                "X-Request-Id",
                "test-request"
        );

        IllegalStateException exception =
                new IllegalStateException(
                        SENSITIVE_MESSAGE,
                        new RuntimeException(
                                SENSITIVE_CAUSE
                        )
                );

        ResponseEntity<Object> response =
                handler.handleExceptionInternal(
                        exception,
                        null,
                        headers,
                        status,
                        createWebRequest()
                );

        assertThat(response.getStatusCode())
                .isEqualTo(status);

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getStatus())
                .isEqualTo(status.value());

        assertThat(body.getCode())
                .isEqualTo("INTERNAL_SERVER_ERROR");

        assertThat(body.getDetail())
                .doesNotContain(
                        SENSITIVE_MESSAGE,
                        SENSITIVE_CAUSE
                );

        assertThat(response.getHeaders()
                .getContentType())
                .isEqualTo(
                        MediaType.APPLICATION_PROBLEM_JSON
                );

        assertThat(response.getHeaders()
                .getFirst("X-Request-Id"))
                .isEqualTo("test-request");

        assertThat(headers.getContentType())
                .isNull();

        assertSanitizedLog(status.value());
    }

    @ParameterizedTest
    @EnumSource(
            value = HttpStatus.class,
            names = {
                    "BAD_REQUEST",
                    "CONFLICT",
                    "PAYLOAD_TOO_LARGE",
                    "TOO_MANY_REQUESTS"
            }
    )
    @DisplayName("Deve preservar status 4xx sem gerar logs de falha interna")
    void shouldPreserveClientErrorsWithoutLogging(
            HttpStatus status
    ) {
        ResponseEntity<Object> response =
                handler.handleExceptionInternal(
                        new IllegalArgumentException(
                                SENSITIVE_MESSAGE
                        ),
                        null,
                        new HttpHeaders(),
                        status,
                        createWebRequest()
                );

        assertThat(response.getStatusCode())
                .isEqualTo(status);

        ApiErrorResponse body =
                (ApiErrorResponse) response.getBody();

        assertThat(body).isNotNull();

        assertThat(body.getStatus())
                .isEqualTo(status.value());

        assertThat(body.getCode())
                .isEqualTo("INVALID_PARAMETER");

        assertThat(body.getDetail())
                .doesNotContain(SENSITIVE_MESSAGE);

        assertThat(appender.list)
                .isEmpty();
    }

    private void assertSanitizedLog(int status) {

        assertThat(appender.list)
                .hasSize(1);

        ILoggingEvent event =
                appender.list.get(0);

        assertThat(event.getLevel())
                .isEqualTo(Level.ERROR);

        assertThat(event.getFormattedMessage())
                .contains(
                        "status=" + status,
                        "java.lang.IllegalStateException"
                )
                .doesNotContain(
                        SENSITIVE_MESSAGE,
                        SENSITIVE_CAUSE
                );

        assertThat(event.getThrowableProxy())
                .isNull();
    }

    private MockHttpServletRequest createRequest() {

        return new MockHttpServletRequest(
                "GET",
                PATH
        );
    }

    private ServletWebRequest createWebRequest() {

        return new ServletWebRequest(
                createRequest()
        );
    }
}
