package org.springframework.cache.guava;

import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

/**
 * Compatibility shim: Spring 5 removed its Guava cache support. This keeps the
 * original type name used by the application, backed by in-memory concurrent maps.
 */
public class GuavaCacheManager extends ConcurrentMapCacheManager {

    public GuavaCacheManager(String... cacheNames) {
        super(cacheNames);
    }
}
