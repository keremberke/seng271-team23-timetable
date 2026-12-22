import java.io.PrintStream;
import java.util.ArrayList;

public class ReportWriter {
    Planner planner;
    PrintStream out;

    public ReportWriter(Planner planner, PrintStream out) {
        this.planner = planner;
        this.out = out;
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

        out.println("=== WEEKLY TIMETABLE - YEAR " + year + " ===");
        out.println(line);
        out.printf("| %-11s ", "Time");
        for (String day : days) {
            out.printf("| %-14s ", day);
        }
        out.println("|");
        out.println(line);

        for (int row = 0; row < 8; row++) {
            out.printf("| %02d:00-%02d:00 ", row + 9, row + 10);
            for (int day = 0; day < 5; day++) {
                String cell = grid[row][day] == null ? "" : grid[row][day];
                out.printf("| %-14s ", cell);
            }
            out.println("|");
        }

        out.println(line);
        out.println("T = Theory, L = Laboratory");
        out.println();
        out.println("Session details:");

        for (Block block : planner.plan.blocks) {
            if (block.course.year == year) {
                printSession(block);
            }
        }

        for (Block block : planner.blocks) {
            if (block.course.year == year && !block.isPlaced()) {
                out.println("Not scheduled: " + block.name()
                        + " (" + block.hours + " h) -> see option 5");
            }
        }
        out.println();
    }

    public void printAll() {
        out.println("=== ALL SCHEDULED SESSIONS ===");

        for (int year = 1; year <= 4; year++) {
            out.println("Year " + year + ":");
            for (Block block : planner.plan.blocks) {
                if (block.course.year == year) {
                    printSession(block);
                }
            }
        }
    }

    public void printUnscheduled(ArrayList<Room> rooms) {
        out.println("=== UNSCHEDULED SESSIONS ===");
        out.printf("%-3s %-10s %-5s %-6s %-9s %-11s %s%n",
                "#", "Session", "Year", "Hours", "Students", "Problem", "Reason");
        int count = 0;

        for (Block block : planner.blocks) {
            if (!block.isPlaced()) {
                count++;
                out.printf("%-3d %-10s %-5d %-6d %-9d %-11s %s%n",
                        count, block.name(), block.course.year, block.hours,
                        block.course.students,
                        hasRoom(block, rooms) ? "CONSTRAINT" : "NO ROOM", block.problem);
            }
        }

        if (count == 0) {
            out.println("All sessions are scheduled.");
        } else {
            out.println("-> NO ROOM sessions can be solved with a classroom request (option 7).");
            out.println("-> CONSTRAINT sessions must be solved by the coordinator (option 6).");
        }

        out.println();
        out.println("=== SOFT-CONSTRAINT WARNINGS ===");
        count = 0;

        for (Block block : planner.plan.blocks) {
            if (block.problem != null) {
                count++;
                out.printf("- %-10s %s  %s%n", block.name(), block.time(), block.problem);
            }
        }

        if (count == 0) {
            out.println("No warnings.");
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

    public String email(Block block, String time) {
        return """
                Subject: Classroom Request - %s

                Dear Student Affairs Office,

                We are preparing the department course timetable for the upcoming semester.
                A suitable room could not be assigned for the following session:

                Course: %s - %s (%s)
                Number of Students: %d
                Required Room Type: %s
                Preferred Time: %s

                We kindly request your help in finding an available room
                that meets these requirements.

                Best regards,
                Department Timetable Coordinator
                """.formatted(block.course.code, block.course.code, block.course.title,
                block.type, block.course.students, block.roomType(),
                time == null ? "any available time" : time);
    }

    private void printSession(Block block) {
        out.printf("  %-10s %-38s %-12s %s  %s%n",
                block.name(), block.course.title, block.course.instructor.name,
                block.time(), block.room.id);
    }
}
