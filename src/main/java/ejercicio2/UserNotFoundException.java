package ejercicio2;

public class UserNotFoundException extends PaymentException {

    public UserNotFoundException(String userId) {
        super("User not found: " + userId);
    }
}
