import java.util.ArrayList;

public class WeeklyPlan {
    ArrayList<Block> blocks = new ArrayList<>();

    public void add(Block block) {
        blocks.add(block);
    }

    public String hasConflict(Block block, int day, int hour, Room room) {
        int end = hour + block.hours;

        for (Block other : blocks) {
            boolean overlap = other.day == day
                    && other.startHour < end
                    && hour < other.startHour + other.hours;

            if (!overlap) {
                continue;
            }

            if (other.course.instructor == block.course.instructor) {
                return "HC-01 " + block.course.instructor.name + " is busy";
            }

            if (other.room == room) {
                return "HC-02 room " + room.id + " is busy";
            }

            if (other.course.year == block.course.year) {
                return "HC-03 year " + block.course.year + " has another class";
            }
        }

        return null;
    }
}
