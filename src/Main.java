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
            switch (choice) {
                case 1 -> loader.loadAll(folder);
                case 2 -> {
                    if (loader.courses.isEmpty()) {
                        System.out.println("Load input data first.");
                    } else {
                        planner.generate(loader);
                        ReportWriter writer = new ReportWriter(planner.plan);
                        for (int year = 1; year <= 4; year++) {
                            writer.printYear(year);
                        }
                    }
                }
                case 0 -> System.out.println("Goodbye.");
                default -> System.out.println("Unknown option: " + choice);
            }
        }
    }

    private static void printMenu() {
        System.out.println("==================================================");
        System.out.println(" DEPARTMENT COURSE TIMETABLE MANAGEMENT SYSTEM");
        System.out.println("==================================================");
        System.out.println(" 1. Load input data");
        System.out.println(" 2. Generate timetable automatically");
        System.out.println(" 0. Exit");
        System.out.print("Select an option: ");
    }
}
