package dev.dango.event;

import dev.dango.event.events.DangoEvent;
import dev.dango.event.events.SendMessageEvent;
import dev.dango.event.events.TickEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusTest {
    private EventBus bus;

    @BeforeEach
    void setUp() {
        bus = new EventBus();
    }

    @Test
    void deliversEventToSubscriber() {
        List<TickEvent> received = new ArrayList<>();
        bus.subscribe(TickEvent.class, received::add);

        TickEvent event = TickEvent.pre();
        TickEvent returned = bus.post(event);

        assertSame(event, returned, "post 应原样返回事件对象");
        assertEquals(1, received.size());
        assertTrue(received.get(0).pre);
    }

    @Test
    void deliversToListenersOfSuperType() {
        AtomicInteger baseCount = new AtomicInteger();
        bus.subscribe(DangoEvent.class, event -> baseCount.incrementAndGet());

        bus.post(TickEvent.pre());
        bus.post(TickEvent.post());
        bus.post(new SendMessageEvent("hello"));

        assertEquals(3, baseCount.get());
    }

    @Test
    void cancelStopsDeliveryAndIsIdempotent() {
        AtomicInteger count = new AtomicInteger();
        EventBus.Subscription subscription = bus.subscribe(TickEvent.class, event -> count.incrementAndGet());

        bus.post(TickEvent.pre());
        subscription.cancel();
        subscription.cancel(); // 重复取消不应抛异常
        bus.post(TickEvent.post());

        assertEquals(1, count.get());
    }

    @Test
    void hasListenersReflectsSubscriptions() {
        assertFalse(bus.hasListeners(TickEvent.class));
        EventBus.Subscription subscription = bus.subscribe(TickEvent.class, event -> {
        });
        assertTrue(bus.hasListeners(TickEvent.class));
        subscription.cancel();
        assertFalse(bus.hasListeners(TickEvent.class));
    }

    @Test
    void clearRemovesAllListeners() {
        AtomicInteger count = new AtomicInteger();
        bus.subscribe(TickEvent.class, event -> count.incrementAndGet());

        bus.clear();
        bus.post(TickEvent.pre());

        assertEquals(0, count.get());
        assertFalse(bus.hasListeners(TickEvent.class));
    }

    @Test
    void multipleListenersOnSameTypeAllRun() {
        List<String> calls = new ArrayList<>();
        bus.subscribe(TickEvent.class, event -> calls.add("a"));
        bus.subscribe(TickEvent.class, event -> calls.add("b"));

        bus.post(TickEvent.post());

        assertEquals(List.of("a", "b"), calls);
    }
}
