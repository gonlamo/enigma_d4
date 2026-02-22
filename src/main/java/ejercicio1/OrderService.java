package ejercicio1;

public class OrderService {

    public String process(Order order) {
        String city = order.getCity();
        order.confirm();
        return city;
    }

    public double calculateTotal(Order order) {
        double total = 0;
        for (Item item : order.getItems()) {
            total += item.getPrice() * item.getQuantity();
        }
        if (order.hasCustomerDiscount()) {
            total = total * 0.9;
        }
        return total;
    }
}
