package org.example.ws;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.guava.GuavaCacheManager;

/**
 * Characterization test for Application's cache manager bean method.
 */
public class ApplicationTest {

    @Test
    public void cacheManagerIsGuavaWithGreetingsCache() {
        CacheManager cm = new Application().cacheManager();
        Assert.assertTrue(cm instanceof GuavaCacheManager);
        Assert.assertNotNull(cm.getCache("greetings"));
        Assert.assertTrue(cm.getCacheNames().contains("greetings"));
    }
}
