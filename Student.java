import java.util.HashMap;
import java.util.Map;

public class Student {
    private final int studentId;
    private String name;
    private String major;
    // Map<CourseName, Grade>
    private final Map<String, String> enrolledCourses; 

    public Student(int studentId, String name, String major) {
        this.studentId = studentId;
        this.name = name;
        this.major = major;
        this.enrolledCourses = new HashMap<>();
    }

    // Getters and Setters
    public int getStudentId() { return studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public Map<String, String> getEnrolledCourses() { return enrolledCourses; }

    public void enrollInCourse(String courseName) {
        if (!enrolledCourses.containsKey(courseName)) {
            enrolledCourses.put(courseName, "N/A"); // Default grade
        }
    }

    public void setGrade(String courseName, String grade) {
        if (enrolledCourses.containsKey(courseName)) {
            enrolledCourses.put(courseName, grade);
        }
    }

    @Override
    public String toString() {
        return studentId + " - " + name;
    }
}