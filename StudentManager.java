import java.util.ArrayList;
import java.util.List;

public class StudentManager {
    private static List<Student> students = new ArrayList<>();
    private static int nextId = 1001;

    // Static initializer for some initial data
    static {
        Student s1 = new Student(nextId++, "Alice Johnson", "Computer Science");
        s1.enrollInCourse(Course.AVAILABLE_COURSES[0]);
        s1.setGrade(Course.AVAILABLE_COURSES[0], "A-");
        
        Student s2 = new Student(nextId++, "Bob Smith", "Electrical Engineering");
        s2.enrollInCourse(Course.AVAILABLE_COURSES[1]);

        students.add(s1);
        students.add(s2);
    }

    public static List<Student> getAllStudents() {
        return students;
    }

    public static void addStudent(String name, String major) {
        Student newStudent = new Student(nextId++, name, major);
        students.add(newStudent);
    }
    
    public static Student getStudentById(int id) {
        for (Student s : students) {
            if (s.getStudentId() == id) {
                return s;
            }
        }
        return null;
    }
    
    // Simplistic update for demonstration
    public static boolean updateStudent(int id, String newName, String newMajor) {
        Student student = getStudentById(id);
        if (student != null) {
            student.setName(newName);
            student.setMajor(newMajor);
            return true;
        }
        return false;
    }
}