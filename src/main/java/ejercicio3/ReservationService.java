package ejercicio3;

public class ReservationService extends AbstractService {

    private GuestRepository guestRepository;

    public ReservationService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    public String createReservation(String guestId, String roomId, String checkIn, String checkOut) throws Exception {
        Guest guest = guestRepository.getGuest(guestId);
        if (guest == null) return null;

        Room room = guest.getHotel().getRoomList().stream()
            .filter(r -> r.getId().equals(roomId))
            .findFirst()
            .orElse(null);

        if (room == null) return null;

        if (room.getStatus().equals("OCCUPIED")) {
            throw new RuntimeException("no disponible");
        }

        if (Integer.parseInt(checkOut) <= Integer.parseInt(checkIn)) {
            throw new Exception("fechas incorrectas");
        }

        room.setStatus("OCCUPIED");
        guest.setReservationCount(guest.getReservationCount() + 1);

        return "OK";
    }
}
