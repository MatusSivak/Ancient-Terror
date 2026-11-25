package sk.sivak.eldritchhorror.core.service;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java8.features.function.Function;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.commandqueue.Command;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueFacade;

import static org.junit.Assert.*;

public class EventCommandInputTest {
    @Test @SuppressWarnings("unchecked")
    public void functionRunsOnlyAfterQueueSuppliesInput() {
        List<Command> queued = new ArrayList<>();
        List<Object> inputs = new ArrayList<>();
        AbstractCommonService service = new AbstractCommonService() {};
        service.setCommandQueueFacade((CommandQueueFacade) Proxy.newProxyInstance(
                getClass().getClassLoader(), new Class[]{CommandQueueFacade.class}, (p, method, args) -> {
                    assertEquals("execute", method.getName());
                    for (Command command : (Command[]) args[0]) queued.add(command);
                    return null;
                }));
        service.addEventCommand((Function<Object, Single<Object>>) input -> {
            inputs.add(input);
            return Single.just(input);
        });
        assertTrue(inputs.isEmpty());
        Object input = new Object();
        queued.get(0).setInput(input);
        assertSame(input, queued.get(0).execute().toBlocking().value());
        assertEquals(1, inputs.size());
        assertSame(input, inputs.get(0));
    }
}
