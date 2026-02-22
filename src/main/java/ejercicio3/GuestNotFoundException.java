package ejercicio3;

public class GuestNotFoundException extends ReservationException {

    public GuestNotFoundException(String guestId) {
        super("Guest not found: " + guestId);
    }
}
