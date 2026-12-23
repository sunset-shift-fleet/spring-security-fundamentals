package org.example.ws.util;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Test;

/**
 * Characterization tests for AsyncResponse.
 */
public class AsyncResponseTest {

    @Test
    public void newResponseIsNotDone() {
        AsyncResponse<String> r = new AsyncResponse<String>();
        Assert.assertFalse(r.isDone());
        Assert.assertFalse(r.isCancelled());
        Assert.assertFalse(r.isCompletedExceptionally());
    }

    @Test
    public void valueConstructorIsDoneAndReturnsValue() throws Exception {
        AsyncResponse<String> r = new AsyncResponse<String>("v");
        Assert.assertTrue(r.isDone());
        Assert.assertEquals("v", r.get());
        Assert.assertEquals("v", r.get(1, TimeUnit.SECONDS));
    }

    @Test
    public void throwableConstructorWrapsTwice() throws Exception {
        Throwable boom = new IllegalStateException("boom");
        AsyncResponse<String> r = new AsyncResponse<String>(boom);
        Assert.assertTrue(r.isDone());
        Assert.assertTrue(r.isCompletedExceptionally());
        try {
            r.get();
            Assert.fail("expected ExecutionException");
        } catch (ExecutionException e) {
            Assert.assertTrue(e.getCause() instanceof ExecutionException);
            Assert.assertSame(boom, e.getCause().getCause());
        }
    }

    @Test
    public void completeSetsValue() throws Exception {
        AsyncResponse<Integer> r = new AsyncResponse<Integer>();
        Assert.assertTrue(r.complete(5));
        Assert.assertTrue(r.isDone());
        Assert.assertEquals(Integer.valueOf(5), r.get());
    }

    @Test
    public void completeExceptionallyThrowsOnGetWithTimeout() throws Exception {
        AsyncResponse<Integer> r = new AsyncResponse<Integer>();
        Throwable boom = new RuntimeException("x");
        Assert.assertTrue(r.completeExceptionally(boom));
        Assert.assertTrue(r.isCompletedExceptionally());
        try {
            r.get(1, TimeUnit.SECONDS);
            Assert.fail("expected ExecutionException");
        } catch (ExecutionException e) {
            Assert.assertSame(boom, e.getCause().getCause());
        }
    }

    @Test
    public void cancelReturnsFalseButMarksCancelledAndGetThrows()
            throws Exception {
        AsyncResponse<String> r = new AsyncResponse<String>();
        Assert.assertFalse(r.cancel(true));
        Assert.assertTrue(r.isCancelled());
        Assert.assertTrue(r.isDone());
        try {
            r.get();
            Assert.fail("expected CancellationException");
        } catch (CancellationException e) {
            // expected
        }
        try {
            r.get(1, TimeUnit.SECONDS);
            Assert.fail("expected CancellationException");
        } catch (CancellationException e) {
            // expected
        }
    }

    @Test
    public void timedGetOnIncompleteThrowsInterruptedNotTimeout()
            throws Exception {
        AsyncResponse<String> r = new AsyncResponse<String>();
        r.setCheckCompletedInterval(1);
        try {
            r.get(20, TimeUnit.MILLISECONDS);
            Assert.fail("expected InterruptedException");
        } catch (InterruptedException e) {
            // current behavior: TimeoutException is never thrown
        }
    }
}
