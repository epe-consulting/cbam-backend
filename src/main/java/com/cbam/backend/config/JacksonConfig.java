package com.cbam.backend.config;

import com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers Jackson modules so that Hibernate proxies and lazy-loaded
 * associations serialize correctly (e.g. as null when not initialized).
 */
@Configuration
public class JacksonConfig {

    @Bean
    public Jackson2ObjectMapperBuilderCustomizer hibernate6ModuleCustomizer() {
        return builder -> {
            Hibernate6Module module = new Hibernate6Module();
            // Don't force lazy load (avoids LazyInitializationException); uninitialized refs serialize as null
            module.configure(Hibernate6Module.Feature.FORCE_LAZY_LOADING, false);
            builder.modulesToInstall(module);
        };
    }
}
