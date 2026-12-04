package rpg.world;

import java.util.List;

/** The rooms in the order the player must clear them. The last one is the boss room. */
public class Dungeon {

    private final List<Room> rooms;
    private int currentIndex;

    public Dungeon(List<Room> rooms) {
        this.rooms = List.copyOf(rooms);
    }

    public Room currentRoom() {
        return rooms.get(currentIndex);
    }

    /** Moves to the next room. Returns false when there is no next room. */
    public boolean advance() {
        if (isLastRoom()) {
            return false;
        }
        currentIndex++;
        return true;
    }

    public boolean isLastRoom() {
        return currentIndex >= rooms.size() - 1;
    }

    public int getCurrentIndex() { return currentIndex; }
    public int getRoomCount() { return rooms.size(); }
}
