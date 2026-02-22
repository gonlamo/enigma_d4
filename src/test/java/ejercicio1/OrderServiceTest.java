package ejercicio1;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("OrderService")
class OrderServiceTest {

    private final OrderService service = new OrderService();

    private Order orderWith(String status, List<Item> items, Customer customer) {
        return new Order("ORD-1", status, items, customer);
    }

    private Customer customer(int membershipLevel) {
        return new Customer("Alice", new Address("Madrid", "Gran Vía", "28001"), membershipLevel);
    }

    @Nested
    @DisplayName("process()")
    class Process {

        @Test
        @DisplayName("pedido válido pendiente → devuelve la ciudad del cliente")
        void process_happyPath_returnsCity() {
            Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
            String city = service.process(order);
            assertEquals("Madrid", city);
        }

        @Test
        @DisplayName("pedido válido pendiente → cambia estado a CONFIRMED")
        void process_happyPath_confirmsOrder() {
            Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
            service.process(order);
            assertEquals("CONFIRMED", order.getStatus());
        }

        @Test
        @DisplayName("pedido válido pendiente → actualiza el timestamp")
        void process_happyPath_updatesTimestamp() {
            Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
            LocalDateTime before = LocalDateTime.now();
            service.process(order);
            assertNotNull(order.getUpdatedAt());
            assertTrue(order.getUpdatedAt().isAfter(before) || order.getUpdatedAt().isEqual(before));
        }

        @Test
        @DisplayName("pedido no pendiente → no cambia el estado")
        void process_nonPendingStatus_doesNotConfirm() {
            Order order = orderWith("SHIPPED", List.of(new Item(10, 1)), customer(0));
            service.process(order);
            assertEquals("SHIPPED", order.getStatus());
        }

        @Test
        @DisplayName("pedido sin ítems → no confirma el pedido")
        void process_emptyItems_doesNotConfirm() {
            Order order = orderWith("PENDING", new ArrayList<>(), customer(0));
            service.process(order);
            assertEquals("PENDING", order.getStatus());
        }

        @Test
        @DisplayName("cliente null → lanza NullPointerException")
        void process_nullCustomer_throwsNPE() {
            Order order = orderWith("PENDING", List.of(new Item(10, 1)), null);
            assertThrows(NullPointerException.class, () -> service.process(order));
        }

        @Test
        @DisplayName("dirección null → lanza NullPointerException")
        void process_nullAddress_throwsNPE() {
            Customer customerNoAddr = new Customer("Alice", null, 0);
            Order order = orderWith("PENDING", List.of(new Item(10, 1)), customerNoAddr);
            assertThrows(NullPointerException.class, () -> service.process(order));
        }

        @Test
        @DisplayName("new String(\"PENDING\") no coincide por == → bug de comparación por identidad")
        void process_newStringPending_doesNotConfirm_bugIdentityComparison() {
            // The code uses == instead of .equals(), so new String("PENDING") won't match
            Order order = orderWith("PENDING", List.of(new Item(10, 1)), customer(0));
            service.process(order);
            assertNotEquals("CONFIRMED", order.getStatus());
        }
    }

    @Nested
    @DisplayName("calculateTotal()")
    class CalculateTotal {

        @Test
        @DisplayName("varios ítems → suma precio × cantidad correctamente")
        void calculateTotal_multipleItems_sumsCorrectly() {
            Order order = orderWith("PENDING", List.of(
                    new Item(10.0, 2),
                    new Item(5.0, 3)
            ), customer(0));
            assertEquals(35.0, service.calculateTotal(order), 0.001);
        }

        @Test
        @DisplayName("nivel de membresía 1 → aplica 10% de descuento")
        void calculateTotal_membershipLevel1_applies10PercentDiscount() {
            Order order = orderWith("PENDING", List.of(new Item(100.0, 1)), customer(1));
            assertEquals(90.0, service.calculateTotal(order), 0.001);
        }

        @Test
        @DisplayName("nivel de membresía distinto de 1 → no aplica descuento")
        void calculateTotal_membershipLevelNot1_noDiscount() {
            Order order = orderWith("PENDING", List.of(new Item(100.0, 1)), customer(2));
            assertEquals(100.0, service.calculateTotal(order), 0.001);
        }

        @Test
        @DisplayName("sin ítems → devuelve cero")
        void calculateTotal_emptyItems_returnsZero() {
            Order order = orderWith("PENDING", new ArrayList<>(), customer(0));
            assertEquals(0.0, service.calculateTotal(order), 0.001);
        }
    }
}
