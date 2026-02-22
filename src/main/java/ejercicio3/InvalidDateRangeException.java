package ejercicio3;

public class InvalidDateRangeException extends ReservationException {

    public InvalidDateRangeException(String checkIn, String checkOut) {
        super("Invalid date range: checkIn=" + checkIn + ", checkOut=" + checkOut);
    }
}
