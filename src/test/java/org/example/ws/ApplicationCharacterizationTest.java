package org.example.ws;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

/**
 * Characterization tests for Application (bean factory method only; main is
 * not invoked).
 */
public class ApplicationCharacterizationTest {

    @Test
    public void testCacheManagerHasGreetingsCacheOnly() {
        CacheManager cm = new Application().cacheManager();
        Cache c = cm.getCache("greetings");
        Assert.assertNotNull(c);
        Assert.assertEquals("greetings", c.getName());
        c.put("k", "v");
        Assert.assertEquals("v", c.get("k").get());
        Assert.assertEquals(1, cm.getCacheNames().size());
    }
}
