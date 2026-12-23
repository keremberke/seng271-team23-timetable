import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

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

    private ArrayList<String> readLines(String path, String header) throws IOException {
        String text = new String(Files.readAllBytes(Path.of(path)), StandardCharsets.UTF_8);
        ArrayList<String> lines = new ArrayList<>();

        for (String line : text.replace("﻿", "").split("\\R")) {
            if (!line.isBlank()) {
                lines.add(line);
            }
        }

        if (header != null && !lines.isEmpty()
                && fields(lines.get(0))[0].equalsIgnoreCase(header)) {
            lines.remove(0);
        }

        return lines;
    }

    private String[] fields(String line) {
        String[] parts = line.split(",", -1);
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

    private void invalid(String record, String line, IllegalArgumentException e) {
        System.out.println("Invalid " + record + " record: " + line
                + (e.getMessage() == null ? "" : " (" + e.getMessage() + ")"));
    }

    private void loadInstructors(String path) {
        try {
            for (String line : readLines(path, null)) {
                String[] parts = fields(line);

                try {
                    if (parts.length != 4
                            || parts[0].isBlank()
                            || parts[1].isBlank()) {
                        throw new IllegalArgumentException();
                    }

                    if (findInstructor(parts[0]) != null) {
                        throw new IllegalArgumentException("duplicate id " + parts[0]);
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
                    invalid("instructor", line, e);
                }
            }

            System.out.println(instructors.size() + " instructors loaded.");

        } catch (IOException e) {
            System.out.println("Instructor file not found.");
        }
    }

    private void loadTime(String value, boolean[][] times) {
        if (value.isBlank()) {
            return;
        }

        for (String range : value.split(";")) {
            String[] parts = range.trim().split("\\s+");

            if (parts.length != 2) {
                throw new IllegalArgumentException("invalid time " + range.trim());
            }

            int day = switch (parts[0].toUpperCase(Locale.ROOT)) {
                case "MON" -> 0;
                case "TUE" -> 1;
                case "WED" -> 2;
                case "THU" -> 3;
                case "FRI" -> 4;
                default -> throw new IllegalArgumentException("invalid time " + range.trim());
            };

            String[] hours = parts[1].split("-");

            if (hours.length != 2) {
                throw new IllegalArgumentException("invalid time " + range.trim());
            }

            int start = Integer.parseInt(hours[0]);
            int end = Integer.parseInt(hours[1]);

            if (start < 9 || end > 17 || start >= end) {
                throw new IllegalArgumentException("invalid time " + range.trim());
            }

            for (int hour = start; hour < end; hour++) {
                times[day][hour - 9] = true;
            }
        }
    }

    private void loadRooms(String path) {
        try {
            for (String line : readLines(path, "id")) {
                String[] parts = fields(line);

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

                    if (findRoom(id) != null) {
                        throw new IllegalArgumentException("duplicate id " + id);
                    }

                    Room room = new Room(id, type, capacity);

                    loadTime(parts[3], room.unavailable);

                    rooms.add(room);

                } catch (IllegalArgumentException e) {
                    invalid("room", line, e);
                }
            }

            System.out.println(rooms.size() + " rooms loaded.");

        } catch (IOException e) {
            System.out.println("Room file not found.");
        }
    }

    private void loadCourses(String path) {
        try {
            for (String line : readLines(path, "code")) {
                String[] parts = fields(line);

                try {
                    if (parts.length != 7) {
                        throw new IllegalArgumentException();
                    }

                    Instructor instructor = findInstructor(parts[3]);

                    if (instructor == null) {
                        throw new IllegalArgumentException("unknown instructor " + parts[3]);
                    }

                    if (findCourse(parts[0]) != null) {
                        throw new IllegalArgumentException("duplicate code " + parts[0]);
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
                            || course.theoryHours < 0 || course.theoryHours > 8
                            || course.labHours < 0 || course.labHours > 8
                            || course.theoryHours + course.labHours == 0) {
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
                    invalid("course", line, e);
                }
            }

            System.out.println(courses.size() + " courses loaded.");

        } catch (IOException e) {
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
        try {
            for (String line : readLines(path, null)) {
                String[] parts = fields(line);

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

        } catch (IOException e) {
            System.out.println("Constraints file not found.");
        }
    }

    private void applyRequest(Course course, String type, String value, boolean mandatory) {
        if (type.equals("TIME")) {
            boolean[][] time = new boolean[5][8];
            loadTime(value, time);

            int hours = 0;
            for (boolean[] day : time) {
                int run = 0;
                for (boolean hour : day) {
                    run = hour ? run + 1 : 0;
                    hours = Math.max(hours, run);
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
