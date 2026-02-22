package ejercicio1;

public abstract class BaseService {

    protected void logAction(String action, String id) {
        System.out.println("[LOG] " + action + " — id: " + id);
    }
}
