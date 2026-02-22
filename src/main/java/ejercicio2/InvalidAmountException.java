package ejercicio2;

public class InvalidAmountException extends PaymentException {

    public InvalidAmountException(double amount) {
        super("Invalid amount: " + amount);
    }
}
