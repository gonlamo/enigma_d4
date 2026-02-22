package ejercicio3;

public class Room {

    private String id;
    private String status;

    public Room(String id, String status) {
        this.id = id;
        this.status = status;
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

    public boolean isAvailable() {
        return !"OCCUPIED".equals(status);
    }

    public void occupy() {
        this.status = "OCCUPIED";
    }
}
