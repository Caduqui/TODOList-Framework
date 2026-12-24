package org.example.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * @author Guilherme Lima Conte
 */

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "TODO-List",
        version = "1.0",
        description = "API REST de tarefas. Autor: Guilherme Lima Conte."
))
public class OpenApiConfig {
}
