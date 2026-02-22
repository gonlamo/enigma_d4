package ejercicio3;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ReservationService")
class ReservationServiceTest {

    private GuestRepository repoReturning(Guest guest) {
        return new GuestRepository() {
            @Override
            public Optional<Guest> findById(String id) {
                return Optional.ofNullable(guest);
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
        @DisplayName("huésped no encontrado → lanza GuestNotFoundException")
        void createReservation_guestNotFound_returnsNull() {
            ReservationService service = new ReservationService(repoReturning(null));
            assertThrows(GuestNotFoundException.class,
                    () -> service.createReservation("G1", "R1", "1", "5"));
        }

        @Test
        @DisplayName("habitación no encontrada → lanza RoomNotFoundException")
        void createReservation_roomNotFound_returnsNull() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertThrows(RoomNotFoundException.class,
                    () -> service.createReservation("G1", "R999", "1", "5"));
        }

        @Test
        @DisplayName("habitación ocupada → lanza RoomNotAvailableException")
        void createReservation_roomOccupied_throwsRuntimeException() {
            Guest guest = guestWithRooms(new Room("R1", "OCCUPIED"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertThrows(RoomNotAvailableException.class,
                    () -> service.createReservation("G1", "R1", "1", "5"));
        }

        @Test
        @DisplayName("reserva válida → devuelve 'OK'")
        void createReservation_valid_returnsOK() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertEquals("OK", service.createReservation("G1", "R1", "1", "5"));
        }

        @Test
        @DisplayName("reserva válida → la habitación pasa a OCCUPIED")
        void createReservation_valid_roomBecomesOccupied() {
            Room room = new Room("R1", "AVAILABLE");
            Guest guest = guestWithRooms(room);
            ReservationService service = new ReservationService(repoReturning(guest));
            service.createReservation("G1", "R1", "1", "5");
            assertEquals("OCCUPIED", room.getStatus());
        }

        @Test
        @DisplayName("reserva válida → incrementa el contador de reservas del huésped")
        void createReservation_valid_incrementsReservationCount() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            service.createReservation("G1", "R1", "1", "5");
            assertEquals(1, guest.getReservationCount());
        }

        @Test
        @DisplayName("checkout antes que checkin → lanza InvalidDateRangeException")
        void createReservation_checkOutBeforeCheckIn_throwsException() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertThrows(InvalidDateRangeException.class,
                    () -> service.createReservation("G1", "R1", "10", "5"));
        }

        @Test
        @DisplayName("checkout igual a checkin → lanza InvalidDateRangeException")
        void createReservation_checkOutEqualsCheckIn_throwsException() {
            Guest guest = guestWithRooms(new Room("R1", "AVAILABLE"));
            ReservationService service = new ReservationService(repoReturning(guest));
            assertThrows(InvalidDateRangeException.class,
                    () -> service.createReservation("G1", "R1", "5", "5"));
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
