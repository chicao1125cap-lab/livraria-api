package com.chicao.livraria.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// CORS (Cross-Origin Resource Sharing): por segurança, o NAVEGADOR bloqueia que uma página em
// http://localhost:5173 (React/Vite) ou :4200 (Angular) chame uma API em outra origem
// (http://localhost:8080). A API precisa responder com cabeçalhos "Access-Control-Allow-*"
// dizendo quais origens confia. Postman/curl não sofrem isso: CORS é regra do navegador.

// @Configuration: marca a classe como fonte de definições de beans. O Spring a encontra no
// component scan e executa seus métodos @Bean na inicialização. Por baixo dos panos, a classe
// vira um proxy (CGLIB) para garantir que cada @Bean seja criado uma única vez (singleton).
@Configuration
public class CorsConfig {

    // @Bean: "Spring, chame este método e guarde o objeto retornado no contêiner".
    // Aqui devolvemos um WebMvcConfigurer; o Spring MVC procura todos os beans desse tipo
    // e chama seus métodos para ajustar a configuração web (CORS, conversores, interceptors...).
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")                       // vale só para as rotas da API
                        .allowedOrigins("http://localhost:4200",     // Angular
                                        "http://localhost:5173",     // React com Vite
                                        "http://localhost:3000")     // React com CRA/Next
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .maxAge(3600); // navegador guarda a resposta do "preflight" (OPTIONS) por 1h
            }
        };
    }
}
