package ejercicio3;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ReservationService")
class ReservationServiceTest {

    private GuestRepository repoReturning(Guest guest) {
        return new GuestRepository() {
            @Override
            public Guest getGuest(String id) {
                return guest;
            }
        };
    }

    private Guest guestWithRooms(Room... rooms) {
        Hotel hotel = new Hotel(new ArrayList<>(List.of(rooms)));
        return new Guest("G1", hotel, 0);
    }

    @Nested
    @DisplayName("createReservation()")
    class CreateReservation {

        @Test
        @DisplayName("huésped no encontrado → devuelve null")
        void createReservation_guestNotFound_returnsNull() throws Exception {
            ReservationService service = new ReservationService(repoReturning(null));
            assertNull(service.createReservation("G1", "R1", "1", "5"));
        }

        @Test
        @DisplayName("habitación no encontrada → devuelve null")
        void createReservation_roomNotFound_returnsNull() throws Exception {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertNull(service.createReservation("G1", "R999", "1", "5"));
        }

        @Test
        @DisplayName("habitación ocupada → lanza RuntimeException con 'no disponible'")
        void createReservation_roomOccupied_throwsRuntimeException() {
            Guest guest = guestWithRooms(new Room("R1", "OCCUPIED"));
            ReservationService service = new ReservationService(repoReturning(guest));
            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> service.createReservation("G1", "R1", "1", "5"));
            assertEquals("no disponible", ex.getMessage());
        }

        @Test
        @DisplayName("reserva válida → devuelve 'OK'")
        void createReservation_valid_returnsOK() throws Exception {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertEquals("OK", service.createReservation("G1", "R1", "1", "5"));
        }

        @Test
        @DisplayName("reserva válida → la habitación pasa a OCCUPIED")
        void createReservation_valid_roomBecomesOccupied() throws Exception {
            Room room = new Room("R1", "AVAILABLE");
            Guest guest = guestWithRooms(room);
            ReservationService service = new ReservationService(repoReturning(guest));
            service.createReservation("G1", "R1", "1", "5");
            assertEquals("OCCUPIED", room.getStatus());
        }

        @Test
        @DisplayName("reserva válida → incrementa el contador de reservas del huésped")
        void createReservation_valid_incrementsReservationCount() throws Exception {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            service.createReservation("G1", "R1", "1", "5");
            assertEquals(1, guest.getReservationCount());
        }

        @Test
        @DisplayName("checkout antes que checkin → lanza Exception con 'fechas incorrectas'")
        void createReservation_checkOutBeforeCheckIn_throwsException() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            Exception ex = assertThrows(Exception.class,
                    () -> service.createReservation("G1", "R1", "10", "5"));
            assertEquals("fechas incorrectas", ex.getMessage());
        }

        @Test
        @DisplayName("checkout igual a checkin → lanza Exception con 'fechas incorrectas'")
        void createReservation_checkOutEqualsCheckIn_throwsException() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            Exception ex = assertThrows(Exception.class,
                    () -> service.createReservation("G1", "R1", "5", "5"));
            assertEquals("fechas incorrectas", ex.getMessage());
        }

        @Test
        @DisplayName("fechas no numéricas → lanza NumberFormatException")
        void createReservation_nonNumericDates_throwsNumberFormatException() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertThrows(NumberFormatException.class,
                    () -> service.createReservation("G1", "R1", "abc", "xyz"));
        }
    }
}
