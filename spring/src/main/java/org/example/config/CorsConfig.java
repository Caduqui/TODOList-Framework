package org.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author Guilherme Lima Conte
 */

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    private final String origem;

    public CorsConfig(@Value("${FRONTEND_URL:http://localhost:4200}") String origem) {
        this.origem = origem;
    }

    @Override
    public void addCorsMappings(CorsRegistry registro) {
        liberar(registro, "/tarefas/**");
        liberar(registro, "/categorias/**");
    }

    private void liberar(CorsRegistry registro, String rota) {
        registro.addMapping(rota)
                .allowedOrigins(origem)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE");
    }
}
