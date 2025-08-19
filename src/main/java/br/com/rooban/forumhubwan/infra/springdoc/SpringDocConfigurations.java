package br.com.rooban.forumhubwan.infra.springdoc;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SpringDocConfigurations {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .components(new Components()
                        .addSecuritySchemes("bearer-key",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")))
                .info(new Info()
                        .title("Forumhub.Wan API")
                        .description("API Rest da aplicação Forumhub.Wan, contendo as funcionalidades de CRUD de usuário, tópico e resposta.")
                        .contact(new Contact()
                                .name("Time Backend")
                                .email("backend@forumhub.wan"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("http://wan.med/api/licenca")));
    }
}
