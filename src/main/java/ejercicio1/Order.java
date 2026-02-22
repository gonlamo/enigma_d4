package ejercicio1;

import java.time.LocalDateTime;
import java.util.List;

public class Order {

    private String id;
    private String status;
    private List<Item> items;
    private Customer customer;
    private LocalDateTime updatedAt;

    public Order(String id, String status, List<Item> items, Customer customer) {
        this.id = id;
        this.status = status;
        this.items = items;
        this.customer = customer;
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
