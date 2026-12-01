import java.io.*;
import java.util.ArrayList;
import java.util.Scanner;

public class DataLoader {
    ArrayList<Course> courses = new ArrayList<>();
    ArrayList<Instructor> instructors = new ArrayList<>();
    ArrayList<Room> rooms = new ArrayList<>();
    ArrayList<SpecialRequest> requests = new ArrayList<>();

    public void loadAll(String folder) {
        courses.clear();
        instructors.clear();
        rooms.clear();
        requests.clear();

        loadInstructors(folder + "/instructors.txt");
        loadRooms(folder + "/rooms.csv");
        loadCourses(folder + "/courses.csv");
        loadRequests(folder + "/constraints.txt");
    }

    private void loadInstructors(String path) {
        try (Scanner sc = new Scanner(new File(path))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(";");

                try {
                    if ((parts.length != 2 && parts.length != 4)
                            || parts[0].isBlank()
                            || parts[1].isBlank()) {
                        throw new IllegalArgumentException();
                    }

                    Instructor instructor = new Instructor(parts[0], parts[1]);

                    if (parts.length == 4) {
                        int day = Integer.parseInt(parts[2]);
                        int hour = Integer.parseInt(parts[3]);

                        if (day < 0 || day > 4
                                || hour < 9 || hour > 16) {
                            throw new IllegalArgumentException();
                        }

                        instructor.unavailable[day][hour - 9] = true;
                    }

                    instructors.add(instructor);

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid instructor record: " + line);
                }
            }

            System.out.println(instructors.size() + " instructors loaded.");

        } catch (FileNotFoundException e) {
            System.out.println("Instructor file not found.");
        }
    }

    private void loadRooms(String path) {
        try (Scanner sc = new Scanner(new File(path))) {
            if (sc.hasNextLine()) {
                sc.nextLine();
            }

            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(",");

                try {
                    if (parts.length != 3) {
                        throw new IllegalArgumentException();
                    }

                    String id = parts[0];
                    String type = parts[1];
                    int capacity = Integer.parseInt(parts[2]);

                    if (capacity <= 0 || id.isBlank()) {
                        throw new IllegalArgumentException();
                    }

                    if (!type.equalsIgnoreCase("Theory")
                            && !type.equalsIgnoreCase("Lab")) {
                        throw new IllegalArgumentException();
                    }

                    rooms.add(new Room(id, type, capacity));

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid room record: " + line);
                }
            }

            System.out.println(rooms.size() + " rooms loaded.");

        } catch (FileNotFoundException e) {
            System.out.println("Room file not found.");
        }
    }

    private void loadCourses(String path) {
        try (Scanner sc = new Scanner(new File(path))) {
            if (sc.hasNextLine()) {
                sc.nextLine();
            }

            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(",");

                try {
                    if (parts.length != 7) {
                        throw new IllegalArgumentException();
                    }

                    Instructor instructor = findInstructor(parts[3]);

                    if (instructor == null) {
                        throw new IllegalArgumentException();
                    }

                    Course course = new Course(
                            parts[0],
                            parts[1],
                            Integer.parseInt(parts[2]),
                            instructor,
                            Integer.parseInt(parts[4]),
                            Integer.parseInt(parts[5]),
                            Integer.parseInt(parts[6]));

                    if (course.year < 1 || course.year > 4
                            || course.students <= 0
                            || course.theoryHours < 0
                            || course.labHours < 0) {
                        throw new IllegalArgumentException();
                    }

                    if (course.theoryHours > 0) {
                        course.blocks.add(new Block(
                                course, "Theory", course.theoryHours));
                    }

                    if (course.labHours > 0) {
                        course.blocks.add(new Block(
                                course, "Lab", course.labHours));
                    }

                    courses.add(course);

                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid course record: " + line);
                }
            }

            System.out.println(courses.size() + " courses loaded.");

        } catch (FileNotFoundException e) {
            System.out.println("Course file not found.");
        }
    }

    private Instructor findInstructor(String id) {
        for (Instructor instructor : instructors) {
            if (instructor.id.equals(id)) {
                return instructor;
            }
        }
        return null;
    }

    private void loadRequests(String path) {
        try (Scanner sc = new Scanner(new File(path))) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(";");

                if (parts.length != 4) {
                    System.out.println("Invalid request: " + line);
                    continue;
                }

                Course course = findCourse(parts[0]);

                if (course == null) {
                    System.out.println("Course not found: " + parts[0]);
                    continue;
                }

                if (!parts[3].equalsIgnoreCase("true")
                        && !parts[3].equalsIgnoreCase("false")) {
                    System.out.println("Invalid request: " + line);
                    continue;
                }

                boolean mandatory = Boolean.parseBoolean(parts[3]);

                requests.add(new SpecialRequest(
                        course, parts[1], parts[2], mandatory));
            }

            System.out.println(requests.size() + " requests loaded.");

        } catch (FileNotFoundException e) {
            System.out.println("Constraints file not found.");
        }
    }

    private Course findCourse(String code) {
        for (Course course : courses) {
            if (course.code.equals(code)) {
                return course;
            }
        }
        return null;
    }
}