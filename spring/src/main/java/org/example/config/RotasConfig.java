package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.UrlHandlerFilter;

/**
 * @author Guilherme Lima Conte
 */

@Configuration
public class RotasConfig {
    // O Spring diferencia "/tarefas" de "/tarefas/", que o enunciado usa e a versão Grails aceita.
    @Bean
    public UrlHandlerFilter barraFinalOpcional() {
        return UrlHandlerFilter.trailingSlashHandler("/tarefas/**", "/categorias/**").wrapRequest().build();
    }
}
