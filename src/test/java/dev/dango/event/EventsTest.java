package dev.dango.event;

import dev.dango.event.events.SendMessageEvent;
import dev.dango.event.events.TickEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventsTest {
    @Test
    void tickEventPreAndPostFlags() {
        assertTrue(TickEvent.pre().pre);
        assertTrue(TickEvent.post().pre == false);
    }

    @Test
    void sendMessageEventIsCancellable() {
        SendMessageEvent event = new SendMessageEvent("hello");
        assertFalse(event.isCancelled());
        event.cancel();
        assertTrue(event.isCancelled());
    }
}
