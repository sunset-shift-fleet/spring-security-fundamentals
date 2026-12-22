package org.example.ws.web.api;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.Future;

import org.example.ws.model.Greeting;
import org.example.ws.service.EmailService;
import org.example.ws.service.GreetingService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for GreetingController branches not covered by the
 * existing controller tests.
 */
public class GreetingControllerCharacterizationTest {

    private GreetingService greetingService;
    private EmailService emailService;
    private GreetingController controller;

    @Before
    public void setUp() {
        greetingService = Mockito.mock(GreetingService.class);
        emailService = Mockito.mock(EmailService.class);
        controller = new GreetingController();
        ReflectionTestUtils.setField(controller, "greetingService",
                greetingService);
        ReflectionTestUtils.setField(controller, "emailService",
                emailService);
    }

    @Test
    public void testGetGreetings() {
        Collection<Greeting> list = new ArrayList<Greeting>();
        Mockito.when(greetingService.findAll()).thenReturn(list);
        ResponseEntity<Collection<Greeting>> r = controller.getGreetings();
        Assert.assertEquals(HttpStatus.OK, r.getStatusCode());
        Assert.assertSame(list, r.getBody());
    }

    @Test
    public void testGetGreetingFoundAndNotFound() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        Assert.assertSame(g, controller.getGreeting(1L).getBody());
        ResponseEntity<Greeting> r = controller.getGreeting(2L);
        Assert.assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        Assert.assertNull(r.getBody());
    }

    @Test
    public void testCreateGreeting() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.create(g)).thenReturn(g);
        ResponseEntity<Greeting> r = controller.createGreeting(g);
        Assert.assertEquals(HttpStatus.CREATED, r.getStatusCode());
        Assert.assertSame(g, r.getBody());
    }

    @Test
    public void testUpdateGreetingNullIs500() {
        Greeting g = new Greeting();
        g.setId(1L);
        Mockito.when(greetingService.update(g)).thenReturn(null);
        ResponseEntity<Greeting> r = controller.updateGreeting(g);
        Assert.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                r.getStatusCode());
        Assert.assertNull(r.getBody());
    }

    @Test
    public void testUpdateGreetingOk() {
        Greeting g = new Greeting();
        g.setId(1L);
        Mockito.when(greetingService.update(g)).thenReturn(g);
        ResponseEntity<Greeting> r = controller.updateGreeting(g);
        Assert.assertEquals(HttpStatus.OK, r.getStatusCode());
        Assert.assertSame(g, r.getBody());
    }

    @Test
    public void testDeleteGreeting() {
        ResponseEntity<Greeting> r = controller.deleteGreeting(1L);
        Assert.assertEquals(HttpStatus.NO_CONTENT, r.getStatusCode());
        Mockito.verify(greetingService).delete(1L);
    }

    @Test
    public void testSendGreetingNotFound() {
        ResponseEntity<Greeting> r = controller.sendGreeting(1L, false);
        Assert.assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        Mockito.verifyZeroInteractions(emailService);
    }

    @Test
    public void testSendGreetingAsyncNoWait() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        ResponseEntity<Greeting> r = controller.sendGreeting(1L, false);
        Assert.assertEquals(HttpStatus.OK, r.getStatusCode());
        Assert.assertSame(g, r.getBody());
        Mockito.verify(emailService).sendAsync(g);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testSendGreetingWait() throws Exception {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        Future<Boolean> f = Mockito.mock(Future.class);
        Mockito.when(f.get()).thenReturn(Boolean.TRUE);
        Mockito.when(emailService.sendAsyncWithResult(g)).thenReturn(f);
        ResponseEntity<Greeting> r = controller.sendGreeting(1L, true);
        Assert.assertEquals(HttpStatus.OK, r.getStatusCode());
        Assert.assertSame(g, r.getBody());
    }

    @Test
    public void testSendGreetingServiceExceptionIs500() {
        Mockito.when(greetingService.findOne(1L))
                .thenThrow(new RuntimeException("x"));
        ResponseEntity<Greeting> r = controller.sendGreeting(1L, false);
        Assert.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                r.getStatusCode());
    }
}
