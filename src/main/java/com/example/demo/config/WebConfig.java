package com.example.demo.config; // Pacote de configuração

import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuração Global de CORS (Cross-Origin Resource Sharing).
 * Esta classe implementa o requisito da AV2 [cite: 7] para permitir
 * a integração com o frontend[cite: 35].
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(@NonNull CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins
                (
                "http://localhost:3000", // se react
                "http://127.0.0.1:5500", // se usar live server
                "http://localhost:5500"  // caso outra forma
                )

                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD", "TRACE", "CONNECT")
                .allowedHeaders("*")
                .allowCredentials(true);
    }
}