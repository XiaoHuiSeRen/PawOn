package com.pawon.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenApiInfo() {
        return new OpenAPI()
                .info(
                        new Info()
                                .title("流浪动物救助平台API")
                                .version("1.0.0")
                                .description("流浪动物救助平台API文档")
                                .contact(new Contact()
                                        .name("联系开发者")
                                        .email("1921539192@qq.com"))
                ).externalDocs(new ExternalDocumentation()
                        .description("流浪动物救助平台API文档")
                        .url("https://pawon.com"));
    }
}
