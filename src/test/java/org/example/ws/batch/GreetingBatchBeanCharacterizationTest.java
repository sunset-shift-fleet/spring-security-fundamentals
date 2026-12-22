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
 * Characterization tests for GreetingBatchBean. Only cronJob is exercised; the
 * other jobs busy-wait for five seconds each.
 */
public class GreetingBatchBeanCharacterizationTest {

    @Test
    public void testCronJobQueriesAllGreetings() {
        GreetingService service = Mockito.mock(GreetingService.class);
        Collection<Greeting> greetings = new ArrayList<Greeting>();
        greetings.add(new Greeting());
        Mockito.when(service.findAll()).thenReturn(greetings);

        GreetingBatchBean bean = new GreetingBatchBean();
        ReflectionTestUtils.setField(bean, "greetingService", service);
        bean.cronJob();

        Mockito.verify(service, Mockito.times(1)).findAll();
        Mockito.verifyNoMoreInteractions(service);
    }

    @Test
    public void testCronJobWithNullCollectionThrowsNpe() {
        GreetingService service = Mockito.mock(GreetingService.class);
        Mockito.when(service.findAll()).thenReturn(null);
        GreetingBatchBean bean = new GreetingBatchBean();
        ReflectionTestUtils.setField(bean, "greetingService", service);
        try {
            bean.cronJob();
            Assert.fail("expected NullPointerException");
        } catch (NullPointerException e) {
            // current behavior
        }
    }
}
