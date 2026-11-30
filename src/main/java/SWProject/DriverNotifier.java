package SWProject;

public class DriverNotifier implements OrderObserver {

    @Override
    public void onOrderStatusChanged(int orderId, String oldStatus,
            String newStatus, String message) {

        if ("CONFIRMED".equals(newStatus)
                || "READY".equals(newStatus)
                || "OUT_FOR_DELIVERY".equals(newStatus)
                || "DELIVERED".equals(newStatus)) {

            System.out.println("DRIVER NOTIFICATION [Order #"
                    + orderId + "]: " + oldStatus + " -> " + newStatus);
        }
    }
}
