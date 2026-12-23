import java.util.ArrayList;

public class Planner {
    WeeklyPlan plan = new WeeklyPlan();
    ArrayList<Block> blocks = new ArrayList<>();

    public void generate(DataLoader data) {
        plan = new WeeklyPlan();
        blocks = new ArrayList<>();

        for (Course course : data.courses) {
            for (Block block : course.blocks) {
                block.place(-1, -1, null);
                if (block.fixedTime != null) {
                    blocks.add(block);
                }
            }
        }
        for (Course course : data.courses) {
            for (Block block : course.blocks) {
                if (block.fixedTime == null) {
                    blocks.add(block);
                }
            }
        }

        System.out.println("=== AUTOMATIC TIMETABLE GENERATION ===");
        int unscheduled = 0;
        int warnings = 0;

        for (Block block : blocks) {
            String reason = search(block, data.rooms);

            if (!block.isPlaced()) {
                block.problem = reason;
                System.out.printf("  [FAIL] %-10s %s%n", block.name(), block.problem);
                unscheduled++;
                continue;
            }

            System.out.printf("  [OK]   %-10s %s  %s%n", block.name(), block.time(), block.room.id);

            if (block.problem != null) {
                System.out.printf("  [WARN] %-10s %s%n", block.name(), block.problem);
                warnings++;
            }
        }

        System.out.println("--------------------------------------------------");
        System.out.println("SUMMARY  Scheduled: " + plan.blocks.size()
                + " | Unscheduled: " + unscheduled + " | Warnings: " + warnings);
        System.out.println("--------------------------------------------------");
    }

    private String search(Block block, ArrayList<Room> rooms) {
        String reason = "no suitable room for " + block.course.students + " students";
        int bestDay = -1;
        int bestHour = -1;
        Room bestRoom = null;
        int bestCount = Integer.MAX_VALUE;

        for (int day = 0; day < 5; day++) {
            for (int hour = 9; hour + block.hours <= 17; hour++) {
                for (Room room : rooms) {
                    String problem = checkHardConstraints(block, day, hour, room);

                    if (problem == null) {
                        int count = softProblems(block, day, hour, room).size();

                        if (count < bestCount) {
                            bestDay = day;
                            bestHour = hour;
                            bestRoom = room;
                            bestCount = count;
                        }
                    } else if ((room.isSuitableFor(block) || room == block.fixedRoom)
                            && followsRequest(block, block.fixedTime, block.fixedRoom, day, hour, room)) {
                        reason = problem;
                    }
                }
            }
        }

        if (bestRoom == null) {
            return reason;
        }

        assign(block, bestDay, bestHour, bestRoom);
        return null;
    }

    public String move(Block block, int day, int hour, Room room) {
        plan.blocks.remove(block);
        String problem = checkHardConstraints(block, day, hour, room);

        if (problem != null) {
            if (block.isPlaced()) {
                plan.add(block);
            }
            return problem;
        }

        assign(block, day, hour, room);
        refreshWarnings();
        return null;
    }

    public String freeTime(Block block) {
        for (int day = 0; day < 5; day++) {
            for (int hour = 9; hour + block.hours <= 17; hour++) {
                boolean free = plan.hasConflict(block, day, hour, null) == null
                        && followsRequest(block, block.fixedTime, null, day, hour, null);

                for (int h = hour; h < hour + block.hours; h++) {
                    if (!block.course.instructor.isAvailable(day, h)) {
                        free = false;
                    }
                }

                if (free) {
                    return Block.time(day, hour, block.hours);
                }
            }
        }

        return null;
    }

    public boolean needsRoom(Block block, ArrayList<Room> rooms) {
        if (block.isPlaced() || block.fixedRoom != null || freeTime(block) == null) {
            return false;
        }

        for (int day = 0; day < 5; day++) {
            for (int hour = 9; hour + block.hours <= 17; hour++) {
                for (Room room : rooms) {
                    if (checkHardConstraints(block, day, hour, room) == null) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public void remove(Block block) {
        plan.blocks.remove(block);
        block.place(-1, -1, null);
        block.problem = "removed by the coordinator";
        refreshWarnings();
    }

    private void assign(Block block, int day, int hour, Room room) {
        block.place(day, hour, room);
        plan.add(block);
        ArrayList<String> soft = softProblems(block, day, hour, room);
        block.problem = soft.isEmpty() ? null : String.join(", ", soft);
    }

    private void refreshWarnings() {
        for (Block block : plan.blocks) {
            ArrayList<String> soft = softProblems(
                    block, block.day, block.startHour, block.room);
            block.problem = soft.isEmpty() ? null : String.join(", ", soft);
        }
    }

    public String checkHardConstraints(Block block, int day, int hour, Room room) {
        if (hour < 9 || hour > 17 - block.hours) {
            return "HC-04 outside working hours";
        }

        if (!followsRequest(block, block.fixedTime, block.fixedRoom, day, hour, room)) {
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

    public ArrayList<String> softProblems(Block block, int day, int hour, Room room) {
        ArrayList<String> problems = new ArrayList<>();
        Course course = block.course;

        if (course.blocks.size() == 2 && !course.labBeforeTheory) {
            Block theory = course.blocks.get(0);
            Block lab = course.blocks.get(1);
            Block other = block == theory ? lab : theory;

            if (other.isPlaced()) {
                int start = day * 24 + hour;
                int otherStart = other.day * 24 + other.startHour;
                int labStart = block == lab ? start : otherStart;
                int theoryEnd = (block == theory ? start : otherStart) + theory.hours;

                if (labStart < theoryEnd) {
                    problems.add("SC-01 lab is before the theory session");
                }
            }
        }

        if (!followsRequest(block, block.preferredTime, block.preferredRoom, day, hour, room)) {
            problems.add("preferred time or room of " + course.code + " is not used");
        }

        for (int h = hour; h < hour + block.hours; h++) {
            if (!course.instructor.isPreferred(day, h)) {
                problems.add("SC-02 " + course.instructor.name + " prefers other hours");
                break;
            }
        }

        return problems;
    }

    private boolean followsRequest(Block block, boolean[][] time, Room wanted,
            int day, int hour, Room room) {
        if (wanted != null && room != wanted) {
            return false;
        }

        if (time == null) {
            return true;
        }

        for (int h = hour; h < hour + block.hours; h++) {
            if (!time[day][h - 9]) {
                return false;
            }
        }

        return true;
    }
}
