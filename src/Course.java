import java.util.ArrayList;

public class Course {
    String code;
    String title;
    int year;
    Instructor instructor;
    int theoryHours;
    int labHours;
    int students;
    boolean labBeforeTheory;
    ArrayList<Block> blocks = new ArrayList<>();

    public Course(String code, String title, int year,
                  Instructor instructor, int theoryHours,
                  int labHours, int students) {
        this.code = code;
        this.title = title;
        this.year = year;
        this.instructor = instructor;
        this.theoryHours = theoryHours;
        this.labHours = labHours;
        this.students = students;
    }
}