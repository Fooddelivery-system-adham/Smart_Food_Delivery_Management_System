package SWProject;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

class RestaurantNotifierTest {

    @Test
    void restaurantReceivesNotification() {

        RestaurantNotifier notifier = new RestaurantNotifier();

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;

        try {
            System.setOut(new PrintStream(output));

            notifier.onOrderStatusChanged(
                1, "PENDING", "CONFIRMED", "Test"
            );

            assertTrue(output.toString().contains("RESTAURANT"));
            assertTrue(output.toString().contains("CONFIRMED"));

        } finally {
            System.setOut(original);
        }
    }
}