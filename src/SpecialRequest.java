public class SpecialRequest {
    Course course;
    String type;
    String value;
    boolean mandatory;

    public SpecialRequest(Course course, String type,
                          String value, boolean mandatory) {
        this.course = course;
        this.type = type;
        this.value = value;
        this.mandatory = mandatory;
    }
}