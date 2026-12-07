package br.com.fiap.laudoapi.infra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("LaudoAPI")
                        .version("1.0.0")
                        .description("Microsserviço do Zelo que recebe os laudos de exames enviados pelos laboratórios, classifica os achados e publica os que exigem ação."));
    }
}