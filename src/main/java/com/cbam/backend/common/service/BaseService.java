package com.cbam.backend.common.service;

/**
 * Marker interface for Spring services.
 * Useful later for cross-cutting concerns, conventions, or tooling.
 */
public interface BaseService {
    default String serviceName() {
        return getClass().getSimpleName();
    }

    default String componentType() {
        return "service";
    }
}