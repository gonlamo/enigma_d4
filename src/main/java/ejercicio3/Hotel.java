package ejercicio3;

import java.util.List;

public class Hotel {

    private List<Room> roomList;

    public Hotel(List<Room> roomList) {
        this.roomList = roomList;
    }

    public List<Room> getRoomList() {
        return roomList;
    }
}
