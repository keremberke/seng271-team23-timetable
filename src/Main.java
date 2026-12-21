import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        String folder = args.length > 0 ? args[0] : "data";
        DataLoader loader = new DataLoader();
        Planner planner = new Planner();
        int choice = -1;
        while (choice != 0) {
            printMenu();
            String line = in.nextLine().trim();
            try {
                choice = Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number from the menu.");
                continue;
            }
            if (choice >= 3 && choice <= 6 && planner.blocks.isEmpty()) {
                System.out.println("Generate the timetable first.");
                continue;
            }
            switch (choice) {
                case 1 -> {
                    loader.loadAll(folder);
                    planner = new Planner();
                }
                case 2 -> {
                    if (loader.courses.isEmpty()) {
                        System.out.println("Load input data first.");
                    } else {
                        planner.generate(loader);
                    }
                }
                case 3 -> {
                    System.out.print("Year group (1-4): ");
                    String year = in.nextLine().trim();
                    if (year.matches("[1-4]")) {
                        new ReportWriter(planner).printYear(Integer.parseInt(year));
                    } else {
                        System.out.println("Year must be 1, 2, 3 or 4.");
                    }
                }
                case 4 -> new ReportWriter(planner).printAll();
                case 5 -> new ReportWriter(planner).printUnscheduled(loader.rooms);
                case 6 -> modify(in, planner, loader);
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void modify(Scanner in, Planner planner, DataLoader loader) {
        System.out.println("=== MODIFY AN ASSIGNMENT ===");
        System.out.print("Session to modify (e.g. SENG203-L): ");
        String name = in.nextLine().trim();
        Block block = null;

        for (Block b : planner.blocks) {
            if (b.name().equalsIgnoreCase(name)) {
                block = b;
            }
        }

        if (block == null) {
            System.out.println("Session not found: " + name);
            return;
        }

        System.out.println("Current assignment: "
                + (block.isPlaced() ? block.time() + "  " + block.room.id : "not scheduled"));
        System.out.print("New day (Mon-Fri), or R to remove: ");
        String dayText = in.nextLine().trim();

        if (dayText.equalsIgnoreCase("R")) {
            planner.remove(block);
            System.out.println("Assignment removed: " + block.name());
            return;
        }

        int day = -1;
        for (int i = 0; i < 5; i++) {
            if (Block.DAYS[i].equalsIgnoreCase(dayText)) {
                day = i;
            }
        }

        if (day == -1) {
            System.out.println("Invalid day: " + dayText);
            return;
        }

        System.out.print("New start hour (9-16): ");
        int hour;
        try {
            hour = Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Hour must be a number.");
            return;
        }

        System.out.print("New room: ");
        String roomId = in.nextLine().trim();
        Room room = loader.findRoom(roomId);

        if (room == null) {
            System.out.println("Room not found: " + roomId);
            return;
        }

        System.out.println("Checking hard constraints...");
        String problem = planner.move(block, day, hour, room);

        if (problem != null) {
            System.out.println("  [X] " + problem);
            System.out.println("Modification REJECTED. The current assignment is kept.");
            return;
        }

        System.out.println("  [OK] All hard constraints satisfied.");
        if (block.problem != null) {
            System.out.println("  [!]  " + block.problem);
        }
        System.out.println("Assignment updated: " + block.name() + " -> "
                + block.time() + "  " + room.id);
    }

    private static void printMenu() {
        System.out.println("==================================================");
        System.out.println(" DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println(" 1. Load input data");
        System.out.println(" 2. Generate timetable automatically");
        System.out.println(" 3. View timetable by year group");
        System.out.println(" 4. View all scheduled sessions");
        System.out.println(" 5. View unscheduled sessions and warnings");
        System.out.println(" 6. Modify / remove an assignment");
        System.out.println(" 0. Exit");
        System.out.print("Select an option: ");
    }
}
