package sk.sivak.eldritchhorror.core.eventqueue;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;

public class EventQueueConcurrentModificationTest {

    @Test
    public void listenerCanUnregisterItselfDuringDispatchWithoutCme() {
        EventQueueImpl queue = new EventQueueImpl();
        AtomicInteger secondInvocations = new AtomicInteger();

        EventListener<Void> selfRemoving = new EventListener<Void>() {
            @Override
            public void onNotify(Void eventData) {
                queue.unregisterListener(this);
            }

            @Override
            public Class<Void> getDataClass() {
                return Void.class;
            }
        };
        EventListener<Void> second = new EventListener<Void>() {
            @Override
            public void onNotify(Void eventData) {
                secondInvocations.incrementAndGet();
            }

            @Override
            public Class<Void> getDataClass() {
                return Void.class;
            }
        };

        queue.addDirectEventListener(selfRemoving, DirectEvent.RECKONING_MONSTER);
        queue.addDirectEventListener(second, DirectEvent.RECKONING_MONSTER);

        queue.fireDirectEvent(DirectEvent.RECKONING_MONSTER, null);
        queue.fireDirectEvent(DirectEvent.RECKONING_MONSTER, null);

        assertEquals(2, secondInvocations.get());
    }
}
