package SWProject;

import java.util.List;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class ScheduledOrder extends Order {

    private final String requestedTime;

    public static boolean isValidScheduledTime(String time) {

        if (time == null || time.trim().isEmpty()) {
            return false;
        }

        try {
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime requested;

            if (time.trim().length() == 5) {
                requested = now.toLocalDate().atTime(
                    LocalTime.parse(time.trim())
                );
            } else {
                requested = LocalDateTime.parse(
                    time.trim(),
                    DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
                        .withResolverStyle(
                            java.time.format.ResolverStyle.STRICT
                        )
                );
            }

            return requested.isAfter(now);

        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    public ScheduledOrder(int orderId, int customerId, int restaurantId, String status, 
                          String deliveryAddress, double deliveryDistanceKm, double subtotal, 
                          double deliveryFee, double discountAmount, double total, 
                          List<OrderItem> items, String requestedTime) {
        super(orderId, customerId, restaurantId, "SCHEDULED", status, deliveryAddress, 
              deliveryDistanceKm, subtotal, deliveryFee, discountAmount, total, items);
        this.requestedTime = requestedTime;
    }

    @Override
    public void applyTypeRules() {
        // Scheduled orders have no extra fee but enforce a future time
        this.additionalTypeFee = 0.0;
        this.scheduledTime = this.requestedTime;
    }
}