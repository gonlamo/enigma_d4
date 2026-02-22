package ejercicio3;

import java.util.Optional;

public class Guest {

    private String id;
    private Hotel hotel;
    private int reservationCount;

    public Guest(String id, Hotel hotel, int reservationCount) {
        this.id = id;
        this.hotel = hotel;
        this.reservationCount = reservationCount;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    public int getReservationCount() {
        return reservationCount;
    }

    public void setReservationCount(int reservationCount) {
        this.reservationCount = reservationCount;
    }

    public Optional<Room> findRoom(String id) {
        return hotel.findRoom(id);
    }

    public void incrementReservationCount() {
        this.reservationCount++;
    }
}
