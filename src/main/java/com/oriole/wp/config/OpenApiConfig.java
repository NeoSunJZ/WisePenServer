package com.oriole.wp.config;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        Contact contact = new Contact()
                .name("Neo远致")
                .url("https://github.com/NeoSunJZ")
                .email("jzsun24@m.fudan.edu.cn");

        return new OpenAPI()
                .info(new Info()
                        .title("WisePen Project(内部代号WP项目)")
                        .description("Api Documentation")
                        .version("1.0")
                        .contact(contact)
                        .license(new License()
                                .name("GPL 2.0")
                                .url("https://opensource.org/license/GPL-2.0")));
    }
}