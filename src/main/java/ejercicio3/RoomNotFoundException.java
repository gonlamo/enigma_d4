package ejercicio3;

public class RoomNotFoundException extends ReservationException {

    public RoomNotFoundException(String roomId) {
        super("Room not found: " + roomId);
    }
}
