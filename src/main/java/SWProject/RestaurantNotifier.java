package SWProject;

public class RestaurantNotifier implements OrderObserver {

    @Override
    public void onOrderStatusChanged(int orderId, String oldStatus,
            String newStatus, String message) {

        System.out.println("RESTAURANT NOTIFICATION [Order #"
                + orderId + "]: " + oldStatus + " -> " + newStatus);
    }
}