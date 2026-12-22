public class Block {
    static final String[] DAYS = {"Mon", "Tue", "Wed", "Thu", "Fri"};

    Course course;
    String type;
    int hours;
    Room room;
    int day = -1;
    int startHour = -1;
    boolean[][] fixedTime;
    Room fixedRoom;
    boolean[][] preferredTime;
    Room preferredRoom;
    String problem;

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

    public String name() {
        return course.code + "-" + type.charAt(0);
    }

    public String time() {
        return time(day, startHour, hours);
    }

    public static String time(int day, int startHour, int hours) {
        return String.format("%s %02d:00-%02d:00", DAYS[day], startHour, startHour + hours);
    }

    public String roomType() {
        return type.equals("Lab") ? "Laboratory" : "Classroom";
    }
}
