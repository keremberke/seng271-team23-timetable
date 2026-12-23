import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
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
                String[] parts = line.split(",", -1);

                try {
                    if (parts.length != 4
                            || parts[0].isBlank()
                            || parts[1].isBlank()) {
                        throw new IllegalArgumentException();
                    }

                    Instructor instructor = new Instructor(parts[0], parts[1]);

                    loadTime(parts[2], instructor.unavailable);

                    if (parts[3].isBlank()) {
                        for (boolean[] day : instructor.preferred) {
                            Arrays.fill(day, true);
                        }
                    } else {
                        loadTime(parts[3], instructor.preferred);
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

    private void loadTime(String value, boolean[][] times) {
        if (value.isBlank()) {
            return;
        }

        for (String range : value.split(";")) {
            String[] parts = range.trim().split(" ");

            if (parts.length != 2) {
                throw new IllegalArgumentException();
            }

            int day = switch (parts[0]) {
                case "MON" -> 0;
                case "TUE" -> 1;
                case "WED" -> 2;
                case "THU" -> 3;
                case "FRI" -> 4;
                default -> throw new IllegalArgumentException();
            };

            String[] hours = parts[1].split("-");

            if (hours.length != 2) {
                throw new IllegalArgumentException();
            }

            int start = Integer.parseInt(hours[0]);
            int end = Integer.parseInt(hours[1]);

            if (start < 9 || end > 17 || start >= end) {
                throw new IllegalArgumentException();
            }

            for (int hour = start; hour < end; hour++) {
                times[day][hour - 9] = true;
            }
        }
    }

    private void loadRooms(String path) {
        try (Scanner sc = new Scanner(new File(path))) {
            if (sc.hasNextLine()) {
                sc.nextLine();
            }

            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                String[] parts = line.split(",", -1);

                try {
                    if (parts.length != 4) {
                        throw new IllegalArgumentException();
                    }

                    String id = parts[0];
                    String type = parts[1];
                    int capacity = Integer.parseInt(parts[2]);

                    if (capacity <= 0 || id.isBlank()) {
                        throw new IllegalArgumentException();
                    }

                    if (!type.equalsIgnoreCase("Classroom")
                            && !type.equalsIgnoreCase("Laboratory")) {
                        throw new IllegalArgumentException();
                    }

                    Room room = new Room(id, type, capacity);

                    loadTime(parts[3], room.unavailable);

                    rooms.add(room);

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
                String[] parts = line.split(",", -1);

                if (parts.length != 4) {
                    System.out.println("Invalid request: " + line);
                    continue;
                }

                Course course = findCourse(parts[0]);

                if (course == null) {
                    System.out.println("Course not found: " + parts[0]);
                    continue;
                }

                if (!parts[3].equals("MANDATORY")
                        && !parts[3].equals("PREFERRED")) {
                    System.out.println("Invalid request: " + line);
                    continue;
                }

                boolean mandatory = parts[3].equals("MANDATORY");

                try {
                    applyRequest(course, parts[1], parts[2], mandatory);
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid request: " + line);
                    continue;
                }

                requests.add(new SpecialRequest(
                        course, parts[1], parts[2], mandatory));
            }

            System.out.println(requests.size() + " requests loaded.");

        } catch (FileNotFoundException e) {
            System.out.println("Constraints file not found.");
        }
    }

    private void applyRequest(Course course, String type, String value, boolean mandatory) {
        if (type.equals("TIME")) {
            boolean[][] time = new boolean[5][8];
            loadTime(value, time);

            int hours = 0;
            for (boolean[] day : time) {
                for (boolean hour : day) {
                    if (hour) {
                        hours++;
                    }
                }
            }

            Block block = null;
            for (Block b : course.blocks) {
                boolean[][] current = mandatory ? b.fixedTime : b.preferredTime;
                if (block == null && current == null && b.hours <= hours) {
                    block = b;
                }
            }

            if (block == null) {
                throw new IllegalArgumentException();
            }

            if (mandatory) {
                block.fixedTime = time;
            } else {
                block.preferredTime = time;
            }

        } else if (type.equals("ROOM")) {
            Room room = findRoom(value);

            if (room == null) {
                throw new IllegalArgumentException();
            }

            boolean found = false;

            for (Block block : course.blocks) {
                if (room.type.equalsIgnoreCase(block.roomType())) {
                    if (mandatory) {
                        block.fixedRoom = room;
                    } else {
                        block.preferredRoom = room;
                    }
                    found = true;
                }
            }

            if (!found) {
                throw new IllegalArgumentException();
            }

        } else if (type.equals("LAB_BEFORE_THEORY")) {
            course.labBeforeTheory = true;

        } else {
            throw new IllegalArgumentException();
        }
    }

    public Room findRoom(String id) {
        for (Room room : rooms) {
            if (room.id.equals(id)) {
                return room;
            }
        }
        return null;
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