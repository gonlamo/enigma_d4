package ejercicio2;

public class PaymentService {

    private UserRepository userRepository;

    public PaymentService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Payment processPayment(String userId, double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (amount <= 0) {
            throw new InvalidAmountException(amount);
        }

        Account account = user.getAccount();
        if (account.getBalance() < amount) {
            throw new InsufficientBalanceException(account.getBalance(), amount);
        }

        account.setBalance(account.getBalance() - amount);
        return new Payment(userId, amount);
    }
}
