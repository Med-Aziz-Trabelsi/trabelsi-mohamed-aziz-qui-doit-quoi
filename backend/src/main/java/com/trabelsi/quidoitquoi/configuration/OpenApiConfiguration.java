package com.trabelsi.quidoitquoi.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI documentationApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Qui Doit Quoi")
                        .version("1.0.0")
                        .description("API REST de partage des dépenses et de calcul des soldes par groupe."));
    }
}
