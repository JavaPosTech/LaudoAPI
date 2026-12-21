package br.com.fiap.laudoapi.infra.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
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
                        .description("Microsserviço do Zelo que recebe os laudos de exames enviados pelos laboratórios, classifica os achados e publica os que exigem ação. Todas as rotas de negócio pedem o token JWT emitido pela GatewayAPI (botão Authorize)."))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Token emitido por POST /v1/auth/login na GatewayAPI")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}