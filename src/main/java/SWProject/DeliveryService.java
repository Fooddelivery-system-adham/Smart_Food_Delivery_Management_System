package SWProject;

import java.util.List;

public class DeliveryService {

    private final DriverRepository driverRepository;
    private final OrderRepository orderRepository;
    private final RestaurantRepository restaurantRepository;
    private final NotificationService notificationService;
    private DriverAssignmentStrategy assignmentStrategy;

    public DeliveryService(DriverRepository driverRepository, OrderRepository orderRepository,
                           RestaurantRepository restaurantRepository, NotificationService notificationService,
                           DriverAssignmentStrategy defaultStrategy) {
        this.driverRepository = driverRepository;
        this.orderRepository = orderRepository;
        this.restaurantRepository = restaurantRepository;
        this.notificationService = notificationService;
        this.assignmentStrategy = defaultStrategy;
    }
    // Add this method inside DeliveryService.java
    public List<Driver> getAllDriversStatus() {
        return driverRepository.getAllDrivers();
    }

    public void setStrategy(DriverAssignmentStrategy strategy) {
        if (strategy != null) {
            this.assignmentStrategy = strategy;
        }
    }

    public boolean assignDriverToOrder(int orderId, int restaurantId) {

        if (orderId <= 0 || restaurantId <= 0) {
            return false;
        }

        Restaurant restaurant =
                restaurantRepository.findById(restaurantId);

        if (restaurant == null) {
            return false;
        }

        double distance =
                orderRepository.findDeliveryDistance(orderId);

        if (!Double.isFinite(distance) || distance < 0) {
            return false;
        }

        List<Driver> availableDrivers =
                driverRepository.findAvailableDrivers();

        List<Driver> eligibleDrivers =
                new java.util.ArrayList<>();

        for (Driver driver : availableDrivers) {

            if (driver.isAvailable() &&
                driver.canDeliver(distance)) {

                eligibleDrivers.add(driver);
            }
        }

        if (eligibleDrivers.isEmpty()) {
            System.out.println("No eligible drivers available.");
            return false;
        }

        Driver selectedDriver = assignmentStrategy.selectDriver(
                eligibleDrivers,
                restaurant.getLatitude(),
                restaurant.getLongitude()
        );

        if (selectedDriver == null) {
            return false;
        }

        boolean assigned =
                orderRepository.assignAvailableDriverToOrder(
                    orderId,
                    restaurantId,
                    selectedDriver.getDriverId()
                );

        if (!assigned) {
            return false;
        }

        selectedDriver.setStatus("BUSY");

        notificationService.notifyStatusChange(
                orderId,
                "PENDING",
                "CONFIRMED",
                "Driver " + selectedDriver.getName()
                + " (" + selectedDriver.getDriverType()
                + ") assigned to your order."
        );

        return true;
    }
    
}
