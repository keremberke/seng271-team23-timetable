public class ReportWriter {
    WeeklyPlan plan;

    public ReportWriter(WeeklyPlan plan) {
        this.plan = plan;
    }

    public void printYear(int year) {
        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
        String[][] grid = new String[8][5];

        for (Block block : plan.blocks) {
            if (block.course.year != year) {
                continue;
            }

            for (int hour = block.startHour; hour < block.startHour + block.hours; hour++) {
                grid[hour - 9][block.day] = block.course.code + "-"
                        + block.type.charAt(0) + " " + block.room.id;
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

        for (Block block : plan.blocks) {
            if (block.course.year == year) {
                System.out.printf("  %-10s %-38s %-12s %s %02d:00-%02d:00  %s%n",
                        block.course.code + "-" + block.type.charAt(0),
                        block.course.title, block.course.instructor.name,
                        days[block.day].substring(0, 3), block.startHour,
                        block.startHour + block.hours, block.room.id);
            }
        }
    }
}
