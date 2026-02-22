package ejercicio2;

public class Payment {

    private String userId;
    private double amount;

    public Payment(String userId, double amount) {
        this.userId = userId;
        this.amount = amount;
    }

    public String getUserId() {
        return userId;
    }

    public double getAmount() {
        return amount;
    }
}
