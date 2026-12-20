package org.example.javamediaportal.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {
    @Bean
    public OpenAPI mediaPortalOpenApi() {
        Info tmp = new Info();
        tmp.title("Java Media Portal API")
                .version("1.0.0")
                .description("API для статей, видео, подкастов и эпизодов");

        return new OpenAPI().info(tmp);
    }
}
