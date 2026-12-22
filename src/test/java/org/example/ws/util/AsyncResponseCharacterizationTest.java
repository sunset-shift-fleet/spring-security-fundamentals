package org.example.ws.util;

import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import org.junit.Assert;
import org.junit.Test;

/**
 * Characterization tests for AsyncResponse.
 */
public class AsyncResponseCharacterizationTest {

    @Test
    public void testNewResponseIsNotDone() {
        AsyncResponse<String> r = new AsyncResponse<String>();
        Assert.assertFalse(r.isDone());
        Assert.assertFalse(r.isCancelled());
        Assert.assertFalse(r.isCompletedExceptionally());
    }

    @Test
    public void testValueConstructor() throws Exception {
        AsyncResponse<String> r = new AsyncResponse<String>("v");
        Assert.assertTrue(r.isDone());
        Assert.assertEquals("v", r.get());
        Assert.assertEquals("v", r.get(1, TimeUnit.SECONDS));
    }

    @Test
    public void testThrowableConstructorDoubleWrapsCause() throws Exception {
        RuntimeException ex = new RuntimeException("boom");
        AsyncResponse<String> r = new AsyncResponse<String>(ex);
        Assert.assertTrue(r.isDone());
        Assert.assertTrue(r.isCompletedExceptionally());
        try {
            r.get();
            Assert.fail("expected ExecutionException");
        } catch (ExecutionException e) {
            // cause is itself an ExecutionException wrapping the original
            Assert.assertTrue(e.getCause() instanceof ExecutionException);
            Assert.assertSame(ex, e.getCause().getCause());
        }
    }

    @Test
    public void testCompleteSetsValue() throws Exception {
        AsyncResponse<Integer> r = new AsyncResponse<Integer>();
        Assert.assertTrue(r.complete(5));
        Assert.assertTrue(r.isDone());
        Assert.assertEquals(Integer.valueOf(5), r.get());
    }

    @Test
    public void testCompleteExceptionally() throws Exception {
        AsyncResponse<Integer> r = new AsyncResponse<Integer>();
        Exception ex = new IllegalStateException("x");
        Assert.assertTrue(r.completeExceptionally(ex));
        Assert.assertTrue(r.isDone());
        Assert.assertTrue(r.isCompletedExceptionally());
        try {
            r.get(1, TimeUnit.SECONDS);
            Assert.fail("expected ExecutionException");
        } catch (ExecutionException e) {
            Assert.assertTrue(e.getCause() instanceof ExecutionException);
            Assert.assertSame(ex, e.getCause().getCause());
        }
    }

    @Test
    public void testCancelReturnsFalseButMarksCancelledAndDone()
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
    public void testTimedGetOnIncompleteThrowsInterruptedException()
            throws Exception {
        AsyncResponse<String> r = new AsyncResponse<String>();
        r.setCheckCompletedInterval(1);
        try {
            r.get(10, TimeUnit.MILLISECONDS);
            Assert.fail("expected InterruptedException");
        } catch (InterruptedException e) {
            // current behavior: timeout surfaces as InterruptedException
        }
        Assert.assertFalse(r.isDone());
    }

    @Test
    public void testGetWaitsForCompletionFromAnotherThread() throws Exception {
        final AsyncResponse<String> r = new AsyncResponse<String>();
        r.setCheckCompletedInterval(1);
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    Thread.sleep(20);
                } catch (InterruptedException e) {
                    // ignore
                }
                r.complete("late");
            }
        });
        t.start();
        Assert.assertEquals("late", r.get());
        t.join();
    }
}
