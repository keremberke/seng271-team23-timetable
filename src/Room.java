public class Room {
    String id;
    String type;
    int capacity;
    boolean[][] unavailable = new boolean[5][8];

    public Room(String id, String type, int capacity) {
        this.id = id;
        this.type = type;
        this.capacity = capacity;
    }

    public boolean isAvailable(int day, int hour) {
        return !unavailable[day][hour - 9];
    }

    public boolean isSuitableFor(Block block) {
        return type.equalsIgnoreCase(block.type)
                && capacity >= block.course.students;
    }
}