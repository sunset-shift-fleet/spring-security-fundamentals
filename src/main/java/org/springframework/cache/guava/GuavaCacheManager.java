package org.springframework.cache.guava;

import java.util.concurrent.ConcurrentMap;

import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;

import com.google.common.cache.CacheBuilder;

/**
 * Guava-backed CacheManager. Spring 5 removed its own
 * <code>GuavaCacheManager</code>; this class keeps the same name and package so
 * the application and its tests need no change.
 */
public class GuavaCacheManager extends ConcurrentMapCacheManager {

    public GuavaCacheManager(String... cacheNames) {
        super(cacheNames);
    }

    @Override
    protected org.springframework.cache.Cache createConcurrentMapCache(String name) {
        ConcurrentMap<Object, Object> store = CacheBuilder.newBuilder().build().asMap();
        return new ConcurrentMapCache(name, store, isAllowNullValues());
    }
}
