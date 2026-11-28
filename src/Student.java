import java.util.ArrayList;
import java.util.List;

public class Student extends User implements Reportable {
    private static final long serialVersionUID = 1L;

    // Lowest and highest grade the system accepts.
    public static final double MIN_GRADE = 0;
    public static final double MAX_GRADE = 100;

    private final ArrayList<Double> grades = new ArrayList<>();

    public Student(String id, String name) {
        super(id, name);
    }

    // Returns false instead of quietly ignoring the value, so the server can
    // tell the client the truth. The old version accepted NaN and negatives
    // and still answered "Success".
    public boolean addGrade(double grade) {
        if (Double.isNaN(grade) || Double.isInfinite(grade)) {
            return false;
        }
        if (grade < MIN_GRADE || grade > MAX_GRADE) {
            return false;
        }
        grades.add(grade);
        return true;
    }

    // Mean of the stored grades on the 0-100 scale.
    // This used to be called calculateGPA, which was wrong: a GPA is a
    // credit weighted average on a 4.0 scale, this is a plain average.
    public double calculateAverage() {
        if (grades.isEmpty()) {
            return 0;
        }
        double sum = 0;
        for (double g : grades) {
            sum += g;
        }
        return sum / grades.size();
    }

    public int gradeCount() { return grades.size(); }

    public List<Double> getGrades() { return new ArrayList<>(grades); }

    @Override
    public String getRole() { return "University Student"; }

    @Override
    public String generateReport() {
        return "Student ID: " + id
                + " | Name: " + name
                + " | Average: " + String.format("%.2f", calculateAverage())
                + " | Grades: " + grades.size();
    }
}
