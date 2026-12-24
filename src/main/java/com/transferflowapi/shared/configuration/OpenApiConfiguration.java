package com.transferflowapi.shared.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

    @Bean
    public OpenAPI transferFlowOpenApi() {

        return new OpenAPI()
                .info(new Info()
                        .title("TransferFlow API")
                        .version("v1")
                        .description(
                                "API REST para agendamento de "
                                        + "transferências financeiras, "
                                        + "simulação de taxas e consulta "
                                        + "de agendamentos."
                        ));
    }
}
