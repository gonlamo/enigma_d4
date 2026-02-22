package ejercicio2;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PaymentService")
class PaymentServiceTest {

    private UserRepository repoReturning(User user) {
        return new UserRepository() {
            @Override
            public Optional<User> findById(String id) {
                return Optional.ofNullable(user);
            }
        };
    }

    private User userWithBalance(double balance) {
        return new User("U1", "Alice", new Account(balance));
    }

    @Nested
    @DisplayName("processPayment()")
    class ProcessPayment {

        @Test
        @DisplayName("usuario no encontrado → lanza UserNotFoundException")
        void processPayment_userNotFound_returnsNull() {
            PaymentService service = new PaymentService(repoReturning(null));
            assertThrows(UserNotFoundException.class, () -> service.processPayment("U1", 50));
        }

        @Test
        @DisplayName("pago válido → devuelve Payment con campos correctos")
        void processPayment_validPayment_returnsPaymentWithCorrectFields() {
            PaymentService service = new PaymentService(repoReturning(userWithBalance(100)));
            Payment result = service.processPayment("U1", 30);
            assertNotNull(result);
            assertEquals("U1", result.getUserId());
            assertEquals(30.0, result.getAmount(), 0.001);
        }

        @Test
        @DisplayName("pago válido → descuenta el saldo correctamente")
        void processPayment_validPayment_deducesBalance() {
            User user = userWithBalance(100);
            PaymentService service = new PaymentService(repoReturning(user));
            service.processPayment("U1", 30);
            assertEquals(70.0, user.getAccount().getBalance(), 0.001);
        }

        @Test
        @DisplayName("importe cero → lanza InvalidAmountException")
        void processPayment_zeroAmount_returnsNull() {
            PaymentService service = new PaymentService(repoReturning(userWithBalance(100)));
            assertThrows(InvalidAmountException.class, () -> service.processPayment("U1", 0));
        }

        @Test
        @DisplayName("importe negativo → lanza InvalidAmountException")
        void processPayment_negativeAmount_returnsNull() {
            PaymentService service = new PaymentService(repoReturning(userWithBalance(100)));
            assertThrows(InvalidAmountException.class, () -> service.processPayment("U1", -10));
        }

        @Test
        @DisplayName("saldo insuficiente → lanza InsufficientBalanceException")
        void processPayment_insufficientBalance_returnsNull() {
            PaymentService service = new PaymentService(repoReturning(userWithBalance(20)));
            assertThrows(InsufficientBalanceException.class, () -> service.processPayment("U1", 50));
        }

        @Test
        @DisplayName("saldo insuficiente → no modifica el saldo")
        void processPayment_insufficientBalance_balanceUnchanged() {
            User user = userWithBalance(20);
            PaymentService service = new PaymentService(repoReturning(user));
            assertThrows(InsufficientBalanceException.class, () -> service.processPayment("U1", 50));
            assertEquals(20.0, user.getAccount().getBalance(), 0.001);
        }

        @Test
        @DisplayName("importe igual al saldo → devuelve Payment y saldo queda en cero")
        void processPayment_exactBalance_returnsPaymentAndBalanceZero() {
            User user = userWithBalance(50);
            PaymentService service = new PaymentService(repoReturning(user));
            Payment result = service.processPayment("U1", 50);
            assertNotNull(result);
            assertEquals(0.0, user.getAccount().getBalance(), 0.001);
        }
    }
}
