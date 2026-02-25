package com.cbam.backend.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.annotation.EnableCaching;

import java.time.Duration;
import java.util.List;

@Configuration
@EnableCaching
public class CacheConfig {

    @Value("${app.cache.ttl-seconds:300}")
    private long cacheTtlSeconds;

    @Value("${app.cache.max-size:1000}")
    private long cacheMaxSize;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .expireAfterWrite(Duration.ofSeconds(cacheTtlSeconds))
                .maximumSize(cacheMaxSize));
        cacheManager.setCacheNames(List.of(
                "lookupSectors",
                "lookupSubsectors",
                "lookupSubsubsectors",
                "lookupEmissionFactorNames",
                "lookupDenominators",
                "productCategoriesActive",
                "questionsByStep"
        ));
        return cacheManager;
    }
}
