package com.cbam.backend.common.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractLoggingService implements BaseService {

    protected final Logger log = LoggerFactory.getLogger(getClass());

    protected void logStart(String action) {
        log.debug("Start: {}", action);
    }

    protected void logEnd(String action) {
        log.debug("End: {}", action);
    }
}