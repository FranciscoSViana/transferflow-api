package com.transferflowapi.shared.configuration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(
        properties = {
                "spring.datasource.url=jdbc:h2:mem:transferflow_web_infrastructure_teste;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
                "springdoc.api-docs.enabled=true",
                "springdoc.swagger-ui.enabled=true",
                "transferflow.cors.allowed-origins=http://localhost:4200"
        }
)
@AutoConfigureMockMvc
@ActiveProfiles("teste")
@DisplayName("Integração da infraestrutura web do TransferFlow")
class WebInfrastructureIntegrationTest {

    private static final String TRANSFERS_PATH =
            "/api/v1/transfers";

    private static final String ALLOWED_ORIGIN =
            "http://localhost:4200";

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @ValueSource(strings = {
            "/api/v1/unknown",
            "/api/v1/transfers/unknown/route",
            "/api/v2/transfers",
            "/unknown"
    })
    @DisplayName("Deve retornar Problem Details para rotas inexistentes")
    void shouldReturnProblemDetailsForUnknownRoutes(
            String path
    ) throws Exception {

        mockMvc.perform(
                        get(path)
                                .accept(
                                        MediaType.APPLICATION_JSON,
                                        MediaType.APPLICATION_PROBLEM_JSON
                                )
                )
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_PROBLEM_JSON
                ))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code")
                        .value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.instance")
                        .value(path))
                .andExpect(jsonPath("$.trace")
                        .doesNotExist())
                .andExpect(jsonPath("$.exception")
                        .doesNotExist());
    }

    @Test
    @DisplayName("Deve diferenciar transferência inexistente de rota inexistente")
    void shouldReturnTransferNotFound() throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(
                        get(
                                TRANSFERS_PATH + "/{id}",
                                id
                        )
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code")
                        .value("TRANSFER_NOT_FOUND"));
    }

    @Test
    @DisplayName("Deve preservar a validação de identificadores")
    void shouldPreserveInvalidUuidValidation()
            throws Exception {

        mockMvc.perform(
                        get(
                                TRANSFERS_PATH
                                        + "/invalid-uuid"
                        )
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.code")
                        .value("INVALID_PARAMETER"));
    }

    @Test
    @DisplayName("Deve preservar o endpoint de extrato")
    void shouldPreserveTransferList() throws Exception {

        mockMvc.perform(
                        get(TRANSFERS_PATH)
                )
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("Deve preservar o endpoint de saúde")
    void shouldPreserveHealthEndpoint()
            throws Exception {

        mockMvc.perform(
                        get("/actuator/health")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status")
                        .value("UP"));
    }

    @Test
    @DisplayName("Deve preservar o endpoint de informações")
    void shouldPreserveInfoEndpoint()
            throws Exception {

        mockMvc.perform(
                        get("/actuator/info")
                )
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve preservar a documentação OpenAPI")
    void shouldPreserveOpenApiDocumentation()
            throws Exception {

        mockMvc.perform(
                        get("/v3/api-docs")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title")
                        .value("TransferFlow API"))
                .andExpect(jsonPath("$.paths")
                        .exists());
    }

    @Test
    @DisplayName("Deve preservar o redirecionamento do Swagger")
    void shouldPreserveSwaggerRedirect()
            throws Exception {

        mockMvc.perform(
                        get("/swagger-ui.html")
                )
                .andExpect(status().is3xxRedirection())
                .andExpect(header().string(
                        HttpHeaders.LOCATION,
                        containsString("/swagger-ui/index.html")
                ));
    }

    @Test
    @DisplayName("Deve preservar a página do Swagger UI")
    void shouldPreserveSwaggerPage()
            throws Exception {

        mockMvc.perform(
                        get("/swagger-ui/index.html")
                )
                .andExpect(status().isOk())
                .andExpect(content().string(
                        containsString("Swagger UI")
                ));
    }

    @Test
    @DisplayName("Deve preservar os recursos JavaScript do Swagger")
    void shouldPreserveSwaggerJavascript()
            throws Exception {

        mockMvc.perform(
                        get(
                                "/swagger-ui/swagger-ui-bundle.js"
                        )
                )
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Deve preservar o preflight CORS autorizado")
    void shouldPreserveAllowedCorsPreflight()
            throws Exception {

        mockMvc.perform(
                        options(TRANSFERS_PATH)
                                .header(
                                        HttpHeaders.ORIGIN,
                                        ALLOWED_ORIGIN
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                        "POST"
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                        "Content-Type"
                                )
                )
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        ALLOWED_ORIGIN
                ));
    }

    @Test
    @DisplayName("Deve continuar bloqueando origens CORS não autorizadas")
    void shouldRejectUnauthorizedCorsOrigin()
            throws Exception {

        mockMvc.perform(
                        options(TRANSFERS_PATH)
                                .header(
                                        HttpHeaders.ORIGIN,
                                        "https://unauthorized.example.com"
                                )
                                .header(
                                        HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD,
                                        "POST"
                                )
                )
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN
                ));
    }
}
