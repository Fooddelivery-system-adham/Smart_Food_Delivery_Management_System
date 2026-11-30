package SWProject;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class ScheduledOrderTest {

    private final DateTimeFormatter formatter =
        DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm");

    @Test
    void futureTimeAccepted() {
        String future = LocalDateTime.now()
                .plusDays(1).format(formatter);

        assertTrue(ScheduledOrder.isValidScheduledTime(future));
    }

    @Test
    void pastTimeRejected() {
        String past = LocalDateTime.now()
                .minusDays(1).format(formatter);

        assertFalse(ScheduledOrder.isValidScheduledTime(past));
    }

    @Test
    void invalidTimeRejected() {
        assertFalse(ScheduledOrder.isValidScheduledTime("hello"));
        assertFalse(ScheduledOrder.isValidScheduledTime("25:99"));
        assertFalse(ScheduledOrder.isValidScheduledTime("2026-02-30 15:00"));
    }

    @Test
    void emptyTimeRejected() {
        assertFalse(ScheduledOrder.isValidScheduledTime(null));
        assertFalse(ScheduledOrder.isValidScheduledTime(""));
        assertFalse(ScheduledOrder.isValidScheduledTime("   "));
    }

    @Test
    void shortTimeFormat() {
        assertFalse(ScheduledOrder.isValidScheduledTime("00:00"));
    }
}