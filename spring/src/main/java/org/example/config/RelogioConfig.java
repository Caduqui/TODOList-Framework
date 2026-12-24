package org.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * @author Guilherme Lima Conte
 */

@Configuration
public class RelogioConfig {
    @Bean
    public Clock relogio() {
        return Clock.systemDefaultZone();
    }
}
