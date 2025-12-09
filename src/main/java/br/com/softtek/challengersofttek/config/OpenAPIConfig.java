package br.com.softtek.challengersofttek.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API ChallengerSofttek")
                        .version("1.0.0")
                        .description("API para gerenciamento de mapeamentos de risco.")
                        .contact(new Contact()
                                .name("Suporte ChallengerSofttek")
                                .email("suporte@softtek.com.br")
                                .url("https://www.softtek.com.br"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://springdoc.org")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Servidor Local"),
                        new Server().url("https://api.softtek.com.br").description("Servidor de Produção")
                ))
                .components(new Components()
                        .addSecuritySchemes("X-Anon-Token",
                                new io.swagger.v3.oas.models.security.SecurityScheme()
                                        .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.APIKEY)
                                        .in(io.swagger.v3.oas.models.security.SecurityScheme.In.HEADER)
                                        .name("X-Anon-Token")
                                        .description("Token anônimo para acesso público. Informe o valor recebido da rota de autenticação anônima.")
                        )
                        .addSecuritySchemes("BearerAuth",
                                new io.swagger.v3.oas.models.security.SecurityScheme()
                                        .type(io.swagger.v3.oas.models.security.SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Token JWT de login. Informe o token recebido após autenticação de usuário.")
                        )
                )
                .addSecurityItem(new io.swagger.v3.oas.models.security.SecurityRequirement().addList("X-Anon-Token").addList("BearerAuth"));
    }
}