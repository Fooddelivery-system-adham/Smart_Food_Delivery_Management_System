package SWProject;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class DriverNotifierTest {

    @Test
    void driverNotifications() {

        DriverNotifier notifier = new DriverNotifier();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));

            String[] statuses = {
                "CONFIRMED", "READY",
                "OUT_FOR_DELIVERY", "DELIVERED"
            };

            for (String status : statuses) {
                output.reset();

                notifier.onOrderStatusChanged(
                    1, "PENDING", status, "Test"
                );

                assertTrue(output.toString().contains(status));
            }

            output.reset();

            notifier.onOrderStatusChanged(
                1, "CONFIRMED", "PREPARING", "Test"
            );

            assertTrue(output.toString().isEmpty());

        } finally {
            System.setOut(original);
        }
    }
}