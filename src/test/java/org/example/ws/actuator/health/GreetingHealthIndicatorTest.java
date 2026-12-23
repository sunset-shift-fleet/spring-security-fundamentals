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
public class GreetingHealthIndicatorTest {

    private Health health(Collection<Greeting> data) {
        GreetingService service = Mockito.mock(GreetingService.class);
        Mockito.when(service.findAll()).thenReturn(data);
        GreetingHealthIndicator indicator = new GreetingHealthIndicator();
        ReflectionTestUtils.setField(indicator, "greetingService", service);
        return indicator.health();
    }

    @Test
    public void nullIsDown() {
        Health h = health(null);
        Assert.assertEquals(Status.DOWN, h.getStatus());
        Assert.assertEquals(0, h.getDetails().get("count"));
    }

    @Test
    public void emptyIsDown() {
        Health h = health(new ArrayList<Greeting>());
        Assert.assertEquals(Status.DOWN, h.getStatus());
        Assert.assertEquals(0, h.getDetails().get("count"));
    }

    @Test
    public void nonEmptyIsUpWithCount() {
        Collection<Greeting> data = new ArrayList<Greeting>();
        data.add(new Greeting());
        data.add(new Greeting());
        Health h = health(data);
        Assert.assertEquals(Status.UP, h.getStatus());
        Assert.assertEquals(2, h.getDetails().get("count"));
    }
}
