package ejercicio3;

public class RoomNotAvailableException extends ReservationException {

    public RoomNotAvailableException(String roomId) {
        super("Room not available: " + roomId);
    }
}
