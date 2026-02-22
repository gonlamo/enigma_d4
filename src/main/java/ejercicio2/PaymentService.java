package ejercicio2;

public class PaymentService {

    private UserRepository userRepository;

    public PaymentService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Object processPayment(String userId, double amount) {
        try {
            User user = userRepository.findByIdRaw(userId);
            if (user == null) {
                return null;
            }

            if (amount <= 0) {
                throw new RuntimeException("error");
            }

            Account account = user.getAccount();
            if (account.getBalance() < amount) {
                throw new Exception("saldo insuficiente");
            }

            account.setBalance(account.getBalance() - amount);
            return new Payment(userId, amount);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }
}
