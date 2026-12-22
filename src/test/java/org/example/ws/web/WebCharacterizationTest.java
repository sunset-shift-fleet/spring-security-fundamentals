package org.example.ws.web;

import java.util.ArrayList;
import java.util.Date;
import java.util.Map;

import javax.persistence.NoResultException;

import org.example.ws.web.api.BaseController;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * Characterization tests for DefaultExceptionAttributes and BaseController.
 */
public class WebCharacterizationTest {

    private MockHttpServletRequest request() {
        MockHttpServletRequest r = new MockHttpServletRequest();
        r.setServletPath("/api/x");
        return r;
    }

    @Test
    public void testExceptionAttributes() {
        Map<String, Object> m = new DefaultExceptionAttributes()
                .getExceptionAttributes(new IllegalStateException("bad"),
                        request(), HttpStatus.BAD_REQUEST);
        Assert.assertEquals(
                "[timestamp, status, error, exception, message, path]",
                new ArrayList<String>(m.keySet()).toString());
        Assert.assertTrue(m.get("timestamp") instanceof Date);
        Assert.assertEquals(400, m.get("status"));
        Assert.assertEquals("Bad Request", m.get("error"));
        Assert.assertEquals("java.lang.IllegalStateException",
                m.get("exception"));
        Assert.assertEquals("bad", m.get("message"));
        Assert.assertEquals("/api/x", m.get("path"));
    }

    @Test
    public void testExceptionAttributesNullMessage() {
        Map<String, Object> m = new DefaultExceptionAttributes()
                .getExceptionAttributes(new RuntimeException(), request(),
                        HttpStatus.INTERNAL_SERVER_ERROR);
        Assert.assertTrue(m.containsKey("message"));
        Assert.assertNull(m.get("message"));
        Assert.assertEquals(500, m.get("status"));
    }

    @Test
    public void testHandleNoResultException() {
        ResponseEntity<Map<String, Object>> r = new BaseController()
                .handleNoResultException(new NoResultException("none"),
                        request());
        Assert.assertEquals(HttpStatus.NOT_FOUND, r.getStatusCode());
        Assert.assertEquals(404, r.getBody().get("status"));
        Assert.assertEquals("Not Found", r.getBody().get("error"));
        Assert.assertEquals("javax.persistence.NoResultException",
                r.getBody().get("exception"));
        Assert.assertEquals("none", r.getBody().get("message"));
        Assert.assertEquals("/api/x", r.getBody().get("path"));
    }

    @Test
    public void testHandleException() {
        ResponseEntity<Map<String, Object>> r = new BaseController()
                .handleException(new RuntimeException("oops"), request());
        Assert.assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                r.getStatusCode());
        Assert.assertEquals(500, r.getBody().get("status"));
        Assert.assertEquals("Internal Server Error",
                r.getBody().get("error"));
        Assert.assertEquals("oops", r.getBody().get("message"));
    }
}
