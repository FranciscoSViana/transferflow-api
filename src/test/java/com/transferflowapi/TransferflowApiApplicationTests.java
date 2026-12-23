package com.transferflowapi;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles("teste")
@DisplayName("Inicialização da aplicação TransferFlow")
class TransferflowApiApplicationTests {

    @Autowired
    private ApplicationContext contextoAplicacao;

    @Test
    @DisplayName("Deve inicializar o contexto da aplicação")
    void deveInicializarContextoAplicacao() {

        assertNotNull(contextoAplicacao);
    }
}
