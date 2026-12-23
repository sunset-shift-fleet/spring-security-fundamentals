package org.example.ws.batch;

import java.util.ArrayList;
import java.util.Collection;

import org.example.ws.model.Greeting;
import org.example.ws.service.GreetingService;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Characterization tests for GreetingBatchBean (the two timed jobs busy-wait
 * about 5 seconds each).
 */
public class GreetingBatchBeanTest {

    private GreetingBatchBean bean(GreetingService service) {
        GreetingBatchBean bean = new GreetingBatchBean();
        ReflectionTestUtils.setField(bean, "greetingService", service);
        return bean;
    }

    @Test
    public void cronJobQueriesAllGreetings() {
        GreetingService service = Mockito.mock(GreetingService.class);
        Collection<Greeting> list = new ArrayList<Greeting>();
        list.add(new Greeting());
        Mockito.when(service.findAll()).thenReturn(list);
        bean(service).cronJob();
        Mockito.verify(service).findAll();
    }

    @Test
    public void cronJobFailsWithNullPointerWhenServiceReturnsNull() {
        GreetingService service = Mockito.mock(GreetingService.class);
        Mockito.when(service.findAll()).thenReturn(null);
        try {
            bean(service).cronJob();
            Assert.fail("expected NullPointerException");
        } catch (NullPointerException e) {
            // current behavior
        }
    }

    @Test
    public void timedJobsComplete() {
        GreetingBatchBean b = bean(Mockito.mock(GreetingService.class));
        b.fixedRateJobWithInitialDelay();
        b.fixedDelayJobWithInitialDelay();
    }
}
