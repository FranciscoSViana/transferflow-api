package com.transferflowapi.shared.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Configuração da documentação OpenAPI")
class OpenApiConfigurationTest {

    private OpenAPI openApi;

    @BeforeEach
    void setUp() {

        OpenApiConfiguration configuration =
                new OpenApiConfiguration();

        openApi = configuration.transferFlowOpenApi();
    }

    @Test
    @DisplayName("Deve criar a configuração OpenAPI")
    void shouldCreateOpenApiConfiguration() {

        assertNotNull(openApi);
        assertNotNull(openApi.getInfo());
    }

    @Test
    @DisplayName("Deve configurar o título da API")
    void shouldConfigureApiTitle() {

        assertEquals(
                "TransferFlow API",
                openApi.getInfo().getTitle()
        );
    }

    @Test
    @DisplayName("Deve configurar a versão do contrato")
    void shouldConfigureApiVersion() {

        assertEquals(
                "v1",
                openApi.getInfo().getVersion()
        );
    }

    @Test
    @DisplayName("Deve documentar as funcionalidades financeiras")
    void shouldDescribeFinancialOperations() {

        String description =
                openApi.getInfo().getDescription();

        assertNotNull(description);

        assertTrue(
                description.contains("transferências financeiras")
        );

        assertTrue(
                description.contains("simulação de taxas")
        );

        assertTrue(
                description.contains("consulta de agendamentos")
        );
    }

    @Test
    @DisplayName("Não deve fixar servidores no código")
    void shouldNotConfigureHardcodedServers() {

        assertNull(openApi.getServers());
    }

    @Test
    @DisplayName("Não deve exigir autenticação fora do escopo")
    void shouldNotConfigureSecurityRequirements() {

        assertNull(openApi.getSecurity());
    }
}
