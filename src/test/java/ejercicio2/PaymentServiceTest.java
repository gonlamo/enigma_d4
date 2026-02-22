package ejercicio2;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {

    private UserRepository repoReturning(User user) {
        return new UserRepository() {
            @Override
            public User findByIdRaw(String id) {
                return user;
            }
        };
    }

    private User userWithBalance(double balance) {
        return new User("U1", "Alice", new Account(balance));
    }

    // --- processPayment() ---

    @Test
    void processPayment_userNotFound_returnsNull() {
        PaymentService service = new PaymentService(repoReturning(null));
        assertNull(service.processPayment("U1", 50));
    }

    @Test
    void processPayment_validPayment_returnsPaymentWithCorrectFields() {
        PaymentService service = new PaymentService(repoReturning(userWithBalance(100)));
        Object result = service.processPayment("U1", 30);
        assertNotNull(result);
        assertInstanceOf(Payment.class, result);
        Payment payment = (Payment) result;
        assertEquals("U1", payment.getUserId());
        assertEquals(30.0, payment.getAmount(), 0.001);
    }

    @Test
    void processPayment_validPayment_deducesBalance() {
        User user = userWithBalance(100);
        PaymentService service = new PaymentService(repoReturning(user));
        service.processPayment("U1", 30);
        assertEquals(70.0, user.getAccount().getBalance(), 0.001);
    }

    @Test
    void processPayment_zeroAmount_returnsNull() {
        PaymentService service = new PaymentService(repoReturning(userWithBalance(100)));
        assertNull(service.processPayment("U1", 0));
    }

    @Test
    void processPayment_negativeAmount_returnsNull() {
        PaymentService service = new PaymentService(repoReturning(userWithBalance(100)));
        assertNull(service.processPayment("U1", -10));
    }

    @Test
    void processPayment_insufficientBalance_returnsNull() {
        PaymentService service = new PaymentService(repoReturning(userWithBalance(20)));
        assertNull(service.processPayment("U1", 50));
    }

    @Test
    void processPayment_insufficientBalance_balanceUnchanged() {
        User user = userWithBalance(20);
        PaymentService service = new PaymentService(repoReturning(user));
        service.processPayment("U1", 50);
        assertEquals(20.0, user.getAccount().getBalance(), 0.001);
    }

    @Test
    void processPayment_exactBalance_returnsPaymentAndBalanceZero() {
        User user = userWithBalance(50);
        PaymentService service = new PaymentService(repoReturning(user));
        Object result = service.processPayment("U1", 50);
        assertNotNull(result);
        assertInstanceOf(Payment.class, result);
        assertEquals(0.0, user.getAccount().getBalance(), 0.001);
    }
}
