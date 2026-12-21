import java.util.ArrayList;

public class Planner {
    WeeklyPlan plan = new WeeklyPlan();

    public void generate(DataLoader data) {
        String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri"};
        ArrayList<String> unplaced = new ArrayList<>();
        plan = new WeeklyPlan();

        ArrayList<Block> order = new ArrayList<>();
        for (Course course : data.courses) {
            for (Block block : course.blocks) {
                if (block.fixedTime != null) {
                    order.add(block);
                }
            }
        }
        for (Course course : data.courses) {
            for (Block block : course.blocks) {
                if (block.fixedTime == null) {
                    order.add(block);
                }
            }
        }

        System.out.println("=== AUTOMATIC TIMETABLE GENERATION ===");

        for (Block block : order) {
            Course course = block.course;
            block.place(-1, -1, null);
            String name = course.code + "-" + block.type.charAt(0);
            String reason = "no suitable room for " + course.students + " students";

            for (int day = 0; day < 5 && !block.isPlaced(); day++) {
                for (int hour = 9; hour + block.hours <= 17 && !block.isPlaced(); hour++) {
                    for (Room room : data.rooms) {
                        String problem = checkHardConstraints(block, day, hour, room);

                        if (problem == null) {
                            block.place(day, hour, room);
                            plan.add(block);
                            break;
                        }

                        if (room.isSuitableFor(block) && followsRequest(block, day, hour, room)) {
                            reason = problem;
                        }
                    }
                }
            }

            if (block.isPlaced()) {
                System.out.printf("  [OK]   %-10s %s %02d:00-%02d:00  %s%n", name,
                        days[block.day], block.startHour,
                        block.startHour + block.hours, block.room.id);
            } else {
                System.out.printf("  [FAIL] %-10s %s%n", name, reason);
                unplaced.add(name + " (year " + course.year + ", " + block.hours + " h): " + reason);
            }
        }

        System.out.println("--------------------------------------------------");
        System.out.println("SUMMARY  Scheduled: " + plan.blocks.size()
                + " | Unscheduled: " + unplaced.size());
        System.out.println("--------------------------------------------------");

        if (!unplaced.isEmpty()) {
            System.out.println("=== UNSCHEDULED SESSIONS ===");
            for (String line : unplaced) {
                System.out.println("  " + line);
            }
        }
    }

    public String checkHardConstraints(Block block, int day, int hour, Room room) {
        if (hour < 9 || hour + block.hours > 17) {
            return "HC-04 outside working hours";
        }

        if (!followsRequest(block, day, hour, room)) {
            return "HC-08 " + block.course.code + " has a fixed time or room";
        }

        if (!room.isSuitableFor(block)) {
            return "HC-05/HC-06 room " + room.id + " is too small or the wrong type";
        }

        for (int h = hour; h < hour + block.hours; h++) {
            if (!block.course.instructor.isAvailable(day, h)) {
                return "HC-07 " + block.course.instructor.name + " is not available";
            }

            if (!room.isAvailable(day, h)) {
                return "HC-09 room " + room.id + " is not available";
            }
        }

        return plan.hasConflict(block, day, hour, room);
    }

    private boolean followsRequest(Block block, int day, int hour, Room room) {
        if (block.fixedRoom != null && room != block.fixedRoom) {
            return false;
        }

        if (block.fixedTime == null) {
            return true;
        }

        for (int h = hour; h < hour + block.hours; h++) {
            if (!block.fixedTime[day][h - 9]) {
                return false;
            }
        }

        return true;
    }
}
