package ejercicio3;

public class ReservationService {

    private GuestRepository guestRepository;

    public ReservationService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    public String createReservation(String guestId, String roomId, String checkIn, String checkOut) {
        Guest guest = guestRepository.findById(guestId)
                .orElseThrow(() -> new GuestNotFoundException(guestId));

        Room room = guest.findRoom(roomId)
                .orElseThrow(() -> new RoomNotFoundException(roomId));

        if (!room.isAvailable()) {
            throw new RoomNotAvailableException(roomId);
        }

        if (Integer.parseInt(checkOut) <= Integer.parseInt(checkIn)) {
            throw new InvalidDateRangeException(checkIn, checkOut);
        }

        room.occupy();
        guest.incrementReservationCount();

        return "OK";
    }
}
