package com.transferflowapi.shared.configuration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Configuração da política CORS")
class CorsConfigurationTest {

    private static final String LOCAL_ORIGIN =
            "http://localhost:4200";

    private static final String PRODUCTION_ORIGIN =
            "https://transferflow.example.com";

    @Test
    @DisplayName("Deve permitir a origem local do Angular")
    void shouldAllowLocalAngularOrigin() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(LOCAL_ORIGIN);

        assertEquals(
                List.of(LOCAL_ORIGIN),
                configuration.getAllowedOrigins()
        );
    }

    @Test
    @DisplayName("Deve permitir múltiplas origens configuradas")
    void shouldAllowMultipleOrigins() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(
                        LOCAL_ORIGIN + "," + PRODUCTION_ORIGIN
                );

        assertEquals(
                List.of(LOCAL_ORIGIN, PRODUCTION_ORIGIN),
                configuration.getAllowedOrigins()
        );
    }

    @Test
    @DisplayName("Deve remover espaços das origens")
    void shouldTrimOrigins() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(
                        " " + LOCAL_ORIGIN
                                + " , " + PRODUCTION_ORIGIN + " "
                );

        assertEquals(
                List.of(LOCAL_ORIGIN, PRODUCTION_ORIGIN),
                configuration.getAllowedOrigins()
        );
    }

    @Test
    @DisplayName("Deve remover origens duplicadas")
    void shouldRemoveDuplicatedOrigins() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(
                        LOCAL_ORIGIN + "," + LOCAL_ORIGIN
                );

        assertEquals(
                List.of(LOCAL_ORIGIN),
                configuration.getAllowedOrigins()
        );
    }

    @Test
    @DisplayName("Deve permitir somente os métodos necessários")
    void shouldAllowOnlyRequiredMethods() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(LOCAL_ORIGIN);

        assertEquals(
                List.of("GET", "POST", "OPTIONS"),
                configuration.getAllowedMethods()
        );
    }

    @Test
    @DisplayName("Deve permitir os cabeçalhos necessários")
    void shouldAllowRequiredHeaders() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(LOCAL_ORIGIN);

        assertEquals(
                List.of(
                        HttpHeaders.CONTENT_TYPE,
                        HttpHeaders.ACCEPT
                ),
                configuration.getAllowedHeaders()
        );
    }

    @Test
    @DisplayName("Deve expor o cabeçalho Location")
    void shouldExposeLocationHeader() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(LOCAL_ORIGIN);

        assertEquals(
                List.of(HttpHeaders.LOCATION),
                configuration.getExposedHeaders()
        );
    }

    @Test
    @DisplayName("Deve desabilitar credenciais")
    void shouldDisableCredentials() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(LOCAL_ORIGIN);

        assertEquals(
                Boolean.FALSE,
                configuration.getAllowCredentials()
        );
    }

    @Test
    @DisplayName("Deve configurar cache do preflight")
    void shouldConfigurePreflightMaxAge() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(LOCAL_ORIGIN);

        assertEquals(
                Long.valueOf(3600L),
                configuration.getMaxAge()
        );
    }

    @Test
    @DisplayName("Deve restringir CORS aos endpoints da API")
    void shouldRestrictCorsToApiEndpoints() {

        ExposedCorsRegistry registry =
                new ExposedCorsRegistry();

        new CorsConfiguration(LOCAL_ORIGIN)
                .addCorsMappings(registry);

        Map<String, org.springframework.web.cors.CorsConfiguration>
                mappings = registry.getMappings();

        assertEquals(1, mappings.size());

        assertTrue(
                mappings.containsKey("/api/v1/**")
        );

        assertFalse(
                mappings.containsKey("/**")
        );

        assertFalse(
                mappings.containsKey("/actuator/**")
        );
    }

    @Test
    @DisplayName("Deve rejeitar configuração nula")
    void shouldRejectNullOrigins() {

        assertThrows(
                NullPointerException.class,
                () -> new CorsConfiguration(null)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "*",
            "https://*.example.com",
            "localhost:4200",
            "ftp://example.com",
            "http://",
            "http://invalid host",
            "http://localhost:4200/",
            "http://localhost:4200/path",
            "http://localhost:4200?value=1",
            "http://localhost:4200#fragment",
            "http://user@localhost:4200",
            "http://localhost:65536",
            "http://localhost:0",
            "http://localhost:4200,",
            ",http://localhost:4200"
    })
    @DisplayName("Deve rejeitar origens inválidas ou inseguras")
    void shouldRejectInvalidOrigins(String origin) {

        assertThrows(
                IllegalArgumentException.class,
                () -> new CorsConfiguration(origin)
        );
    }

    // ==================================================
    // B04.4.R2 - CENARIOS COMPLEMENTARES
    // ==================================================

    @Test
    @DisplayName("Deve rejeitar URI relativa sem protocolo")
    void shouldRejectRelativeUriWithoutScheme() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CorsConfiguration("/transferflow")
        );

        assertEquals(
                "A origem CORS deve utilizar HTTP ou HTTPS.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Deve rejeitar origem com host e sem protocolo")
    void shouldRejectHostWithoutScheme() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CorsConfiguration("//localhost:4200")
        );

        assertEquals(
                "A origem CORS deve utilizar HTTP ou HTTPS.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Deve rejeitar URI HTTP opaca sem host")
    void shouldRejectOpaqueHttpUri() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CorsConfiguration("http:localhost")
        );

        assertEquals(
                "A origem CORS deve conter apenas "
                        + "protocolo, host e porta opcional.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Deve rejeitar URI HTTP hierárquica sem host")
    void shouldRejectHierarchicalHttpUriWithoutHost() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new CorsConfiguration("http:/transferflow")
        );

        assertEquals(
                "A origem CORS deve conter apenas "
                        + "protocolo, host e porta opcional.",
                exception.getMessage()
        );
    }

    @Test
    @DisplayName("Deve permitir origem HTTPS sem porta explícita")
    void shouldAllowHttpsOriginWithoutExplicitPort() {

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(PRODUCTION_ORIGIN);

        assertEquals(
                List.of(PRODUCTION_ORIGIN),
                configuration.getAllowedOrigins()
        );
    }

    @Test
    @DisplayName("Deve permitir origem com a maior porta válida")
    void shouldAllowMaximumValidPort() {

        String origin = "http://localhost:65535";

        org.springframework.web.cors.CorsConfiguration configuration =
                createConfiguration(origin);

        assertEquals(
                List.of(origin),
                configuration.getAllowedOrigins()
        );
    }

    private org.springframework.web.cors.CorsConfiguration
    createConfiguration(String origins) {

        ExposedCorsRegistry registry =
                new ExposedCorsRegistry();

        new CorsConfiguration(origins)
                .addCorsMappings(registry);

        org.springframework.web.cors.CorsConfiguration configuration =
                registry.getMappings().get("/api/v1/**");

        assertNotNull(configuration);

        return configuration;
    }

    private static class ExposedCorsRegistry
            extends CorsRegistry {

        Map<String, org.springframework.web.cors.CorsConfiguration>
        getMappings() {

            return super.getCorsConfigurations();
        }
    }
}
