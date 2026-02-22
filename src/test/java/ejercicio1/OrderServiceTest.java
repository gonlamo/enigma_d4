package ejercicio1;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private final OrderService service = new OrderService();

    private Order orderWith(String status, List<Item> items, Customer customer) {
        return new Order("ORD-1", status, items, customer);
    }

    private Customer customer(int membershipLevel) {
        return new Customer("Alice", new Address("Madrid", "Gran Vía", "28001"), membershipLevel);
    }

    // --- process() ---

    @Test
    void process_happyPath_returnsCity() {
        Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
        String city = service.process(order);
        assertEquals("Madrid", city);
    }

    @Test
    void process_happyPath_confirmsOrder() {
        Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
        service.process(order);
        assertEquals("CONFIRMED", order.getStatus());
    }

    @Test
    void process_happyPath_updatesTimestamp() {
        Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
        LocalDateTime before = LocalDateTime.now();
        service.process(order);
        assertNotNull(order.getUpdatedAt());
        assertTrue(order.getUpdatedAt().isAfter(before) || order.getUpdatedAt().isEqual(before));
    }

    @Test
    void process_nonPendingStatus_doesNotConfirm() {
        Order order = orderWith("SHIPPED", List.of(new Item(10, 1)), customer(0));
        service.process(order);
        assertEquals("SHIPPED", order.getStatus());
    }

    @Test
    void process_emptyItems_doesNotConfirm() {
        Order order = orderWith("PENDING", new ArrayList<>(), customer(0));
        service.process(order);
        assertEquals("PENDING", order.getStatus());
    }

    @Test
    void process_nullCustomer_throwsNPE() {
        Order order = orderWith("PENDING", List.of(new Item(10, 1)), null);
        assertThrows(NullPointerException.class, () -> service.process(order));
    }

    @Test
    void process_nullAddress_throwsNPE() {
        Customer customerNoAddr = new Customer("Alice", null, 0);
        Order order = orderWith("PENDING", List.of(new Item(10, 1)), customerNoAddr);
        assertThrows(NullPointerException.class, () -> service.process(order));
    }

    @Test
    void process_newStringPending_doesNotConfirm_bugIdentityComparison() {
        // The code uses == instead of .equals(), so new String("PENDING") won't match
        Order order = orderWith(new String("PENDING"), List.of(new Item(10, 1)), customer(0));
        service.process(order);
        assertNotEquals("CONFIRMED", order.getStatus());
    }

    // --- calculateTotal() ---

    @Test
    void calculateTotal_multipleItems_sumsCorrectly() {
        Order order = orderWith("PENDING", List.of(
                new Item(10.0, 2),
                new Item(5.0, 3)
        ), customer(0));
        assertEquals(35.0, service.calculateTotal(order), 0.001);
    }

    @Test
    void calculateTotal_membershipLevel1_applies10PercentDiscount() {
        Order order = orderWith("PENDING", List.of(new Item(100.0, 1)), customer(1));
        assertEquals(90.0, service.calculateTotal(order), 0.001);
    }

    @Test
    void calculateTotal_membershipLevelNot1_noDiscount() {
        Order order = orderWith("PENDING", List.of(new Item(100.0, 1)), customer(2));
        assertEquals(100.0, service.calculateTotal(order), 0.001);
    }

    @Test
    void calculateTotal_emptyItems_returnsZero() {
        Order order = orderWith("PENDING", new ArrayList<>(), customer(0));
        assertEquals(0.0, service.calculateTotal(order), 0.001);
    }
}
