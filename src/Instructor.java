public class Instructor {
    String id;
    String name;
    boolean[][] unavailable = new boolean[5][8];
    boolean[][] preferred = new boolean[5][8];

    public Instructor(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public boolean isAvailable(int day, int hour) {
        return !unavailable[day][hour - 9];
    }

    public boolean isPreferred(int day, int hour) {
        return preferred[day][hour - 9];
    }
}