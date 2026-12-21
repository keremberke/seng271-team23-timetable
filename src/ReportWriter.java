import java.util.ArrayList;

public class ReportWriter {
    Planner planner;

    public ReportWriter(Planner planner) {
        this.planner = planner;
    }

    public void printYear(int year) {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        String[][] grid = new String[8][5];

        for (Block block : planner.plan.blocks) {
            if (block.course.year != year) {
                continue;
            }

            for (int hour = block.startHour; hour < block.startHour + block.hours; hour++) {
                grid[hour - 9][block.day] = block.name() + " " + block.room.id;
            }
        }

        String line = "+-------------" + "+----------------".repeat(5) + "+";

        System.out.println("=== WEEKLY TIMETABLE - YEAR " + year + " ===");
        System.out.println(line);
        System.out.printf("| %-11s ", "Time");
        for (String day : days) {
            System.out.printf("| %-14s ", day);
        }
        System.out.println("|");
        System.out.println(line);

        for (int row = 0; row < 8; row++) {
            System.out.printf("| %02d:00-%02d:00 ", row + 9, row + 10);
            for (int day = 0; day < 5; day++) {
                String cell = grid[row][day] == null ? "" : grid[row][day];
                System.out.printf("| %-14s ", cell);
            }
            System.out.println("|");
        }

        System.out.println(line);
        System.out.println("T = Theory, L = Laboratory");
        System.out.println();
        System.out.println("Session details:");

        for (Block block : planner.plan.blocks) {
            if (block.course.year == year) {
                printSession(block);
            }
        }

        for (Block block : planner.blocks) {
            if (block.course.year == year && !block.isPlaced()) {
                System.out.println("Not scheduled: " + block.name()
                        + " (" + block.hours + " h) -> see option 5");
            }
        }
    }

    public void printAll() {
        System.out.println("=== ALL SCHEDULED SESSIONS ===");

        for (int year = 1; year <= 4; year++) {
            System.out.println("Year " + year + ":");
            for (Block block : planner.plan.blocks) {
                if (block.course.year == year) {
                    printSession(block);
                }
            }
        }
    }

    public void printUnscheduled(ArrayList<Room> rooms) {
        System.out.println("=== UNSCHEDULED SESSIONS ===");
        System.out.printf("%-3s %-10s %-5s %-6s %-9s %-11s %s%n",
                "#", "Session", "Year", "Hours", "Students", "Problem", "Reason");
        int count = 0;

        for (Block block : planner.blocks) {
            if (!block.isPlaced()) {
                count++;
                System.out.printf("%-3d %-10s %-5d %-6d %-9d %-11s %s%n",
                        count, block.name(), block.course.year, block.hours,
                        block.course.students,
                        hasRoom(block, rooms) ? "CONSTRAINT" : "NO ROOM", block.problem);
            }
        }

        if (count == 0) {
            System.out.println("All sessions are scheduled.");
        }

        System.out.println();
        System.out.println("=== SOFT-CONSTRAINT WARNINGS ===");
        count = 0;

        for (Block block : planner.plan.blocks) {
            if (block.problem != null) {
                count++;
                System.out.printf("- %-10s %s  %s%n", block.name(), block.time(), block.problem);
            }
        }

        if (count == 0) {
            System.out.println("No warnings.");
        }
    }

    public boolean hasRoom(Block block, ArrayList<Room> rooms) {
        for (Room room : rooms) {
            if (room.isSuitableFor(block)) {
                return true;
            }
        }
        return false;
    }

    private void printSession(Block block) {
        System.out.printf("  %-10s %-38s %-12s %s  %s%n",
                block.name(), block.course.title, block.course.instructor.name,
                block.time(), block.room.id);
    }
}
