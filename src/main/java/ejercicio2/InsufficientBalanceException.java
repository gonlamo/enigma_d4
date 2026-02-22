package ejercicio2;

public class InsufficientBalanceException extends PaymentException {

    public InsufficientBalanceException(double balance, double amount) {
        super("Insufficient balance: " + balance + " < " + amount);
    }
}
