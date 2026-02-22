package ejercicio3;

import java.util.List;
import java.util.Optional;

public class Hotel {

    private List<Room> roomList;

    public Hotel(List<Room> roomList) {
        this.roomList = roomList;
    }

    public List<Room> getRoomList() {
        return roomList;
    }

    public Optional<Room> findRoom(String id) {
        return roomList.stream().filter(r -> r.getId().equals(id)).findFirst();
    }
}
