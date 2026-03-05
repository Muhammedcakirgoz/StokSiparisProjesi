package com.example.inventoryapi.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "Bearer Authentication";

        return new OpenAPI()
                .info(new Info()
                        .title("Stok & Sipariş Yönetim API")
                        .description("E-ticaret benzeri sistemde ürün stok yönetimi, sipariş oluşturma, "
                                + "concurrency kontrolü ve sipariş durumu yönetimi REST API'si. "
                                + "Optimistic locking ile race condition çözümü.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Muhammed Çakırgöz")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token ile kimlik doğrulama. "
                                                + "Login endpoint'inden aldığınız token'ı giriniz.")));
    }
}
