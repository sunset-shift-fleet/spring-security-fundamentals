package org.example.ws.service;

import java.util.concurrent.Future;

import org.example.ws.model.Greeting;
import org.junit.Assert;
import org.junit.Test;

/**
 * Characterization tests for EmailServiceBean. Each send takes about five
 * seconds because the implementation sleeps.
 */
public class EmailServiceBeanCharacterizationTest {

    @Test
    public void testSendAsyncWithResultReturnsCompletedTrue() throws Exception {
        EmailServiceBean bean = new EmailServiceBean();
        Future<Boolean> f = bean.sendAsyncWithResult(new Greeting());
        Assert.assertTrue(f.isDone());
        Assert.assertEquals(Boolean.TRUE, f.get());
    }

    @Test
    public void testSendAsyncCompletesWithoutException() {
        EmailServiceBean bean = new EmailServiceBean();
        bean.sendAsync(new Greeting());
    }
}
