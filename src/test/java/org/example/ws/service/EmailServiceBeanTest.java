package org.example.ws.service;

import java.util.concurrent.Future;

import org.example.ws.model.Greeting;
import org.junit.Assert;
import org.junit.Test;

/**
 * Characterization tests for EmailServiceBean (each send takes ~5 seconds).
 */
public class EmailServiceBeanTest {

    private final EmailServiceBean service = new EmailServiceBean();

    @Test
    public void sendReturnsTrue() {
        Assert.assertEquals(Boolean.TRUE, service.send(new Greeting()));
    }

    @Test
    public void sendAsyncWithResultReturnsCompletedTrue() throws Exception {
        Future<Boolean> f = service.sendAsyncWithResult(new Greeting());
        Assert.assertTrue(f.isDone());
        Assert.assertEquals(Boolean.TRUE, f.get());
    }

    @Test
    public void sendAsyncCompletesWithoutException() {
        service.sendAsync(new Greeting());
    }
}
