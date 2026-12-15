package uz.sentinel.engine.manager;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AlertMergeTest {
    @Test
    void firstAlertGoesOutAtOnceRepeatsAreFoldedIntoTheNext() {
        UUID p = UUID.randomUUID();
        assertEquals("a", AlertMerge.merge(p, "Timer", "a", 0));
        assertNull(AlertMerge.merge(p, "Timer", "b", 1000));
        assertNull(AlertMerge.merge(p, "Timer", "c", 2999));
        assertEquals("d <gray>(+2)</gray>", AlertMerge.merge(p, "Timer", "d", 3000));
        assertEquals("e", AlertMerge.merge(p, "Timer", "e", 7000));
    }

    @Test
    void otherChecksAndPlayersAreIndependent() {
        UUID p = UUID.randomUUID();
        assertEquals("a", AlertMerge.merge(p, "Timer", "a", 0));
        assertEquals("b", AlertMerge.merge(p, "Reach", "b", 1));
        assertEquals("c", AlertMerge.merge(UUID.randomUUID(), "Timer", "c", 2));
    }
}
