package org.example.ws.actuator.health;

import java.util.ArrayList;
import java.util.Collection;

import org.example.ws.model.Greeting;
import org.example.ws.service.GreetingService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for GreetingHealthIndicator.
 */
public class GreetingHealthIndicatorCharacterizationTest {

    private Health health(Collection<Greeting> greetings) {
        GreetingService service = Mockito.mock(GreetingService.class);
        Mockito.when(service.findAll()).thenReturn(greetings);
        GreetingHealthIndicator i = new GreetingHealthIndicator();
        ReflectionTestUtils.setField(i, "greetingService", service);
        return i.health();
    }

    @Test
    public void testNullIsDown() {
        Health h = health(null);
        Assert.assertEquals(Status.DOWN, h.getStatus());
        Assert.assertEquals(0, h.getDetails().get("count"));
    }

    @Test
    public void testEmptyIsDown() {
        Health h = health(new ArrayList<Greeting>());
        Assert.assertEquals(Status.DOWN, h.getStatus());
        Assert.assertEquals(0, h.getDetails().get("count"));
    }

    @Test
    public void testNonEmptyIsUp() {
        Collection<Greeting> l = new ArrayList<Greeting>();
        l.add(new Greeting());
        l.add(new Greeting());
        Health h = health(l);
        Assert.assertEquals(Status.UP, h.getStatus());
        Assert.assertEquals(2, h.getDetails().get("count"));
    }
}
