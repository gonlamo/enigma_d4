package ejercicio1;

import java.time.LocalDateTime;

public class OrderService extends BaseService {

    public String process(Order order) {
        // Cadena de llamadas
        String city = order.getCustomer().getAddress().getCity();

        // Lógica de dominio fuera del objeto
        if (order.getStatus() == "PENDING" && order.getItems().size() > 0) {
            order.setStatus("CONFIRMED");
            order.setUpdatedAt(LocalDateTime.now());
        }

        // Herencia sin justificación
        super.logAction("order_confirmed", order.getId());

        return city;
    }

    public double calculateTotal(Order order) {
        double total = 0;
        for (Item item : order.getItems()) {
            total += item.getPrice() * item.getQuantity();
        }
        // Aplica descuento accediendo a estructura interna del cliente
        if (order.getCustomer().getMembershipLevel() == 1) {
            total = total * 0.9;
        }
        return total;
    }
}
