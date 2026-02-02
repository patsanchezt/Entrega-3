package com.example.tiendaropa.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI tiendaDeRopaOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("TiendaDeRopa API")
                        .description("REST API for TiendaDeRopa Android Application - Clothing Store Management System")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("TiendaDeRopa Team")
                                .email("support@tiendaropa.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
