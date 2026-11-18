package com.cbam.backend.common.i18n;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.LocaleResolver;

@Configuration
public class I18nConfig {

    /** Bean name must be "localeResolver" so the DispatcherServlet uses it (replaces Boot's default). */
    @Bean(name = DispatcherServlet.LOCALE_RESOLVER_BEAN_NAME)
    public LocaleResolver localeResolver() {
        return new CbamLocaleResolver();
    }
}
