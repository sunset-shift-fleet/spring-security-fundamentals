package org.example.ws.web.api;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Date;
import java.util.Map;

import javax.persistence.NoResultException;

import org.example.ws.model.Greeting;
import org.example.ws.service.EmailService;
import org.example.ws.service.GreetingService;
import org.example.ws.util.AsyncResponse;
import org.example.ws.web.DefaultExceptionAttributes;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for BaseController, GreetingController and
 * DefaultExceptionAttributes, invoking methods directly with mocks.
 */
public class BaseAndGreetingControllerCharacterizationTest {

    private final GreetingService greetingService = Mockito
            .mock(GreetingService.class);
    private final EmailService emailService = Mockito
            .mock(EmailService.class);
    private final GreetingController controller = new GreetingController();

    public BaseAndGreetingControllerCharacterizationTest() {
        ReflectionTestUtils.setField(controller, "greetingService",
                greetingService);
        ReflectionTestUtils.setField(controller, "emailService",
                emailService);
    }

    private MockHttpServletRequest request() {
        MockHttpServletRequest r = new MockHttpServletRequest();
        r.setServletPath("/api/x");
        return r;
    }

    @Test
    public void noResultHandlerReturns404WithAttributes() {
        ResponseEntity<Map<String, Object>> resp = controller
                .handleNoResultException(new NoResultException("nope"),
                        request());
        Assert.assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        Map<String, Object> body = resp.getBody();
        Assert.assertEquals(Arrays.asList("timestamp", "status", "error",
                "exception", "message", "path"),
                new ArrayList<String>(body.keySet()));
        Assert.assertTrue(body.get(DefaultExceptionAttributes.TIMESTAMP) instanceof Date);
        Assert.assertEquals(404, body.get("status"));
        Assert.assertEquals("Not Found", body.get("error"));
        Assert.assertEquals("javax.persistence.NoResultException",
                body.get("exception"));
        Assert.assertEquals("nope", body.get("message"));
        Assert.assertEquals("/api/x", body.get("path"));
    }

    @Test
    public void genericHandlerReturns500WithAttributes() {
        ResponseEntity<Map<String, Object>> resp = controller
                .handleException(new IllegalStateException("bad"), request());
        Assert.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                resp.getStatusCode());
        Assert.assertEquals(500, resp.getBody().get("status"));
        Assert.assertEquals("Internal Server Error",
                resp.getBody().get("error"));
        Assert.assertEquals("java.lang.IllegalStateException",
                resp.getBody().get("exception"));
        Assert.assertEquals("bad", resp.getBody().get("message"));
    }

    @Test
    public void getGreetings() {
        Collection<Greeting> list = new ArrayList<Greeting>();
        Mockito.when(greetingService.findAll()).thenReturn(list);
        ResponseEntity<Collection<Greeting>> resp = controller.getGreetings();
        Assert.assertEquals(HttpStatus.OK, resp.getStatusCode());
        Assert.assertSame(list, resp.getBody());
    }

    @Test
    public void getGreetingFoundAndMissing() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        Assert.assertSame(g, controller.getGreeting(1L).getBody());
        ResponseEntity<Greeting> missing = controller.getGreeting(2L);
        Assert.assertEquals(HttpStatus.NOT_FOUND, missing.getStatusCode());
        Assert.assertNull(missing.getBody());
    }

    @Test
    public void createGreetingReturns201() {
        Greeting in = new Greeting();
        Greeting saved = new Greeting();
        Mockito.when(greetingService.create(in)).thenReturn(saved);
        ResponseEntity<Greeting> resp = controller.createGreeting(in);
        Assert.assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        Assert.assertSame(saved, resp.getBody());
    }

    @Test
    public void updateGreetingOkAnd500WhenNull() {
        Greeting in = new Greeting();
        in.setId(1L);
        Greeting out = new Greeting();
        Mockito.when(greetingService.update(in)).thenReturn(out);
        Assert.assertEquals(HttpStatus.OK,
                controller.updateGreeting(in).getStatusCode());
        Greeting other = new Greeting();
        other.setId(2L);
        Assert.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                controller.updateGreeting(other).getStatusCode());
    }

    @Test
    public void deleteGreetingReturns204() {
        ResponseEntity<Greeting> resp = controller.deleteGreeting(1L);
        Assert.assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());
        Mockito.verify(greetingService).delete(1L);
    }

    @Test
    public void sendGreetingNotFound() {
        Assert.assertEquals(HttpStatus.NOT_FOUND,
                controller.sendGreeting(1L, false).getStatusCode());
        Mockito.verifyZeroInteractions(emailService);
    }

    @Test
    public void sendGreetingAsyncNoWait() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        ResponseEntity<Greeting> resp = controller.sendGreeting(1L, false);
        Assert.assertEquals(HttpStatus.OK, resp.getStatusCode());
        Assert.assertSame(g, resp.getBody());
        Mockito.verify(emailService).sendAsync(g);
    }

    @Test
    public void sendGreetingWaitSuccess() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        Mockito.when(emailService.sendAsyncWithResult(g))
                .thenReturn(new AsyncResponse<Boolean>(Boolean.TRUE));
        ResponseEntity<Greeting> resp = controller.sendGreeting(1L, true);
        Assert.assertEquals(HttpStatus.OK, resp.getStatusCode());
        Assert.assertSame(g, resp.getBody());
    }

    @Test
    public void sendGreetingWaitFailureReturns500() {
        Greeting g = new Greeting();
        Mockito.when(greetingService.findOne(1L)).thenReturn(g);
        Mockito.when(emailService.sendAsyncWithResult(g)).thenReturn(
                new AsyncResponse<Boolean>(new RuntimeException("x")));
        ResponseEntity<Greeting> resp = controller.sendGreeting(1L, true);
        Assert.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                resp.getStatusCode());
        Assert.assertNull(resp.getBody());
    }
}
