public class Block {
    Course course;
    String type;
    int hours;
    Room room;
    int day = -1;
    int startHour = -1;
    boolean[][] fixedTime;
    Room fixedRoom;

    public Block(Course course, String type, int hours) {
        this.course = course;
        this.type = type;
        this.hours = hours;
    }

    public void place(int day, int startHour, Room room) {
        this.day = day;
        this.startHour = startHour;
        this.room = room;
    }

    public boolean isPlaced() {
        return room != null;
    }
}