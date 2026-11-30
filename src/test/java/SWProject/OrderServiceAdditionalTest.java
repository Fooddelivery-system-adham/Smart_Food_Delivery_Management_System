package SWProject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceAdditionalTest {

    private OrderRepository orderRepo;
    private MenuItemRepository menuRepo;
    private RestaurantRepository restaurantRepo;
    private EmailService emailService;
    private OrderService service;
    private User customer;
    private List<OrderService.CartItem> cart;

    @BeforeEach
    void setUp() {
        orderRepo = mock(OrderRepository.class);
        menuRepo = mock(MenuItemRepository.class);
        restaurantRepo = mock(RestaurantRepository.class);
        emailService = mock(EmailService.class);

        service = new OrderService(
                orderRepo, menuRepo, restaurantRepo, emailService);

        customer = new User(
                1, "ahmad", "ahmad@mail.com",
                "pass123", "CUSTOMER", 32.22, 35.25);

        cart = Collections.singletonList(
                new OrderService.CartItem(1, 1));

        when(restaurantRepo.findById(1)).thenReturn(
                new Restaurant(1, "Burger King", "OPEN",
                        15.0, 10.0, 32.25, 35.25));

        when(menuRepo.findAvailableByRestaurantId(1))
                .thenReturn(Collections.singletonList(
                        new MenuItem(1, 1, "Burger",
                                25.0, "AVAILABLE")));

        when(orderRepo.saveOrder(any(Order.class)))
                .thenReturn(true);
    }

    @Test
    void testNullCart() {
        assertNull(service.placeOrder(
                customer, 1, "Nablus Street", null));
    }

    @Test
    void testNullAddress() {
        assertNull(service.placeOrder(
                customer, 1, null, cart));
    }

    @Test
    void testRestaurantNotFound() {
        when(restaurantRepo.findById(1)).thenReturn(null);

        assertNull(service.placeOrder(
                customer, 1, "Nablus Street", cart));
    }

    @Test
    void testClosedRestaurant() {
        when(restaurantRepo.findById(1)).thenReturn(
                new Restaurant(1, "Burger King", "CLOSED",
                        15.0, 10.0, 32.25, 35.25));

        assertNull(service.placeOrder(
                customer, 1, "Nablus Street", cart));
    }

    @Test
    void testBelowMinimumOrder() {
        when(menuRepo.findAvailableByRestaurantId(1))
                .thenReturn(Collections.singletonList(
                        new MenuItem(1, 1, "Burger",
                                5.0, "AVAILABLE")));

        assertNull(service.placeOrder(
                customer, 1, "Nablus Street", cart));
    }

    @Test
    void testExpressOrder() {
        Order order = service.placeOrder(
                customer, 1, "Nablus Street",
                cart, "EXPRESS", null);

        assertNotNull(order);
        assertTrue(order instanceof ExpressOrder);
        assertEquals(5.0,
                order.getAdditionalTypeFee(), 0.001);
    }

    @Test
    void testValidScheduledOrder() {
        String future = LocalDateTime.now()
                .plusDays(1)
                .format(DateTimeFormatter.ofPattern(
                        "uuuu-MM-dd HH:mm"));

        Order order = service.placeOrder(
                customer, 1, "Nablus Street",
                cart, "SCHEDULED", future);

        assertNotNull(order);
        assertTrue(order instanceof ScheduledOrder);
        assertEquals(future, order.getScheduledTime());
    }

    @Test
    void testInvalidScheduledOrder() {
        assertNull(service.placeOrder(
                customer, 1, "Nablus Street",
                cart, "SCHEDULED", "invalid"));

        verify(orderRepo, never()).saveOrder(any(Order.class));
    }

    @Test
    void testNullOrderType() {
        Order order = service.placeOrder(
                customer, 1, "Nablus Street",
                cart, null, null);

        assertNotNull(order);
        assertTrue(order instanceof StandardOrder);
    }

    @Test
    void testSaveOrderFailure() {
        when(orderRepo.saveOrder(any(Order.class)))
                .thenReturn(false);

        assertNull(service.placeOrder(
                customer, 1, "Nablus Street", cart));
    }

    @Test
    void testDeliveryFeeStrategy() {
        service.setDeliveryFeeStrategy(distance -> 10.0);
        service.setDeliveryFeeStrategy(null);

        Order order = service.placeOrder(
                customer, 1, "Nablus Street", cart);

        assertNotNull(order);
        assertEquals(10.0, order.getDeliveryFee(), 0.001);
    }

    @Test
    void testPricingStrategy() {

        PricingStrategy strategy = mock(PricingStrategy.class);

        when(strategy.apply(anyDouble(), anyDouble()))
                .thenAnswer(invocation ->
                        invocation.getArgument(0, Double.class)
                        + invocation.getArgument(1, Double.class)
                        - 5.0);

        service.setPricingStrategy(strategy);
        service.setPricingStrategy(null);

        Order order = service.placeOrder(
                customer, 1, "Nablus Street", cart);

        assertNotNull(order);
        assertEquals(5.0, order.getDiscountAmount(), 0.001);
    }

    @Test
    void testInvalidCancellationId() {
        assertEquals(
                OrderService.CancellationResult.INVALID_ORDER_ID,
                service.cancelOrder(1, 0));
    }

    @Test
    void testCancelMissingOrder() {
        when(orderRepo.findOrderStatus(99, 1))
                .thenReturn(null);

        assertEquals(
                OrderService.CancellationResult.NOT_FOUND,
                service.cancelOrder(1, 99));
    }

    @Test
    void testAlreadyCancelled() {
        when(orderRepo.findOrderStatus(1, 1))
                .thenReturn("CANCELLED");

        assertEquals(
                OrderService.CancellationResult.ALREADY_CANCELLED,
                service.cancelOrder(1, 1));
    }

    @Test
    void testCancellationDatabaseError() {
        when(orderRepo.findOrderStatus(1, 1))
                .thenReturn("PENDING");

        when(orderRepo.updateOrderStatus(
                1, 1, "CANCELLED")).thenReturn(false);

        assertEquals(
                OrderService.CancellationResult.DATABASE_ERROR,
                service.cancelOrder(1, 1));
    }

    @Test
    void testHasPendingOrder() {
        when(orderRepo.hasPendingOrder(1)).thenReturn(true);
        assertTrue(service.hasPendingOrder(1));
    }

    @Test
    void testGetPendingOrders() {
        when(orderRepo.findPendingOrders())
                .thenReturn(Collections.emptyList());

        assertTrue(service.getPendingOrders().isEmpty());
        verify(orderRepo).findPendingOrders();
    }

    @Test
    void testGetActiveOrdersForManager() {
        when(orderRepo.findActiveOrdersForManager())
                .thenReturn(Collections.emptyList());

        assertTrue(service.getActiveOrdersForManager().isEmpty());
        verify(orderRepo).findActiveOrdersForManager();
    }

    @Test
    void testGetActiveOrdersByCustomer() {
        when(orderRepo.findActiveOrdersByCustomer(1))
                .thenReturn(Collections.emptyList());

        assertTrue(service.getActiveOrdersByCustomer(1).isEmpty());
        verify(orderRepo).findActiveOrdersByCustomer(1);
    }
}