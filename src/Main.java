import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.ArrayList;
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
            if (choice >= 3 && choice <= 8 && planner.blocks.isEmpty()) {
                System.out.println("Generate the timetable first.");
                continue;
            }
            ReportWriter writer = new ReportWriter(planner, System.out);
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
                        writer.printYear(Integer.parseInt(year));
                    } else {
                        System.out.println("Year must be 1, 2, 3 or 4.");
                    }
                }
                case 4 -> writer.printAll();
                case 5 -> writer.printUnscheduled(loader.rooms);
                case 6 -> modify(in, planner, loader);
                case 7 -> classroomRequest(in, planner, loader, writer);
                case 8 -> saveTimetable(planner, loader);
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void classroomRequest(Scanner in, Planner planner, DataLoader loader,
                                         ReportWriter writer) {
        System.out.println("=== CLASSROOM REQUEST ===");
        ArrayList<Block> noRoom = new ArrayList<>();

        for (Block block : planner.blocks) {
            if (!block.isPlaced() && !writer.hasRoom(block, loader.rooms)) {
                noRoom.add(block);
            }
        }

        if (noRoom.isEmpty()) {
            System.out.println("Every session has a suitable room.");
            return;
        }

        System.out.println("Sessions without a suitable room:");
        for (int i = 0; i < noRoom.size(); i++) {
            Block block = noRoom.get(i);
            System.out.printf("  %d. %s  (Year %d, %d students, %s, %d h)%n", i + 1,
                    block.name(), block.course.year, block.course.students,
                    block.roomType(), block.hours);
        }

        System.out.print("Select a session: ");
        int choice;
        try {
            choice = Integer.parseInt(in.nextLine().trim());
        } catch (NumberFormatException e) {
            choice = 0;
        }

        if (choice < 1 || choice > noRoom.size()) {
            System.out.println("Invalid choice.");
            return;
        }

        Block block = noRoom.get(choice - 1);
        String time = planner.freeTime(block);
        System.out.println("Suggested time (year group and instructor both free): "
                + (time == null ? "none" : time));

        String email = writer.email(block, time);
        System.out.println("------------------- EMAIL DRAFT -------------------");
        System.out.print(email);
        System.out.println("---------------------------------------------------");
        System.out.print("Save this email to a file? (y/n): ");

        if (in.nextLine().trim().equalsIgnoreCase("y")) {
            String name = "classroom_request_" + block.course.code + ".txt";
            try (PrintStream file = openOutput(name)) {
                file.print(email);
                System.out.println("Saved to output/" + name);
            } catch (FileNotFoundException e) {
                System.out.println("Could not save output/" + name);
            }
        }
    }

    private static void saveTimetable(Planner planner, DataLoader loader) {
        try (PrintStream file = openOutput("timetable.txt")) {
            ReportWriter writer = new ReportWriter(planner, file);
            for (int year = 1; year <= 4; year++) {
                writer.printYear(year);
            }
            writer.printUnscheduled(loader.rooms);
            System.out.println("Saved to output/timetable.txt");
        } catch (FileNotFoundException e) {
            System.out.println("Could not save output/timetable.txt");
        }
    }

    private static PrintStream openOutput(String name) throws FileNotFoundException {
        new File("output").mkdirs();
        return new PrintStream("output/" + name);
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
        System.out.println(" 7. Generate classroom request email");
        System.out.println(" 8. Save timetable to file");
        System.out.println(" 0. Exit");
        System.out.print("Select an option: ");
    }
}
