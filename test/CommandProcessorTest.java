import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

// Plain assert style tests. No JUnit, no build tool, just javac and java.
// Run: java -cp out CommandProcessorTest
public class CommandProcessorTest {
    private static int checks = 0;
    private static int failures = 0;

    private static void check(boolean ok, String what, int line) {
        checks++;
        if (!ok) {
            failures++;
            System.out.println("FAIL line " + line + ": " + what);
        }
    }

    private static Path tempDir;

    private static CommandProcessor freshProcessor() {
        return new CommandProcessor(new HashMap<>(), new DataStorage(tempDir.resolve("data.dat").toString()));
    }

    public static void main(String[] args) throws IOException {
        tempDir = Files.createTempDirectory("univtest");
        testStudentGrades();
        testRegister();
        testDuplicateRegister();
        testAddGrade();
        testBadGrades();
        testNameWithComma();
        testReport();
        testBadCommands();
        testPersistence();
        testCorruptFile();

        System.out.println((checks - failures) + "/" + checks + " checks passed");
        if (failures > 0) {
            System.out.println(failures + " FAILED");
            System.exit(1);
        }
        System.out.println("all tests passed");
    }

    private static void testStudentGrades() {
        Student s = new Student("1", "Test");
        check(s.addGrade(0), "grade 0 is accepted", 60);
        check(s.addGrade(100), "grade 100 is accepted", 61);
        check(s.calculateAverage() == 50.0, "average of 0 and 100 is 50", 62);
        check(s.gradeCount() == 2, "two grades stored", 63);

        Student empty = new Student("2", "Nobody");
        check(empty.calculateAverage() == 0.0, "average of no grades is 0", 66);
        check(empty.gradeCount() == 0, "no grades stored", 67);
    }

    private static void testRegister() {
        CommandProcessor p = freshProcessor();
        String reply = p.processCommand("REGISTER,101,Ali Hassan");
        check(reply.contains("Success"), "register succeeds", 75);
        check(reply.contains("Ali Hassan"), "reply names the student", 76);
        check(p.studentCount() == 1, "one student in the database", 77);
    }

    private static void testDuplicateRegister() {
        CommandProcessor p = freshProcessor();
        p.processCommand("REGISTER,101,Ali");
        p.processCommand("ADD_GRADE,101,90");
        String reply = p.processCommand("REGISTER,101,Someone Else");

        check(reply.contains("already registered"), "duplicate id is refused", 87);
        check(p.studentCount() == 1, "still one student", 88);
        check(p.processCommand("REPORT,101").contains("Ali"), "original name kept", 89);
        check(p.processCommand("REPORT,101").contains("90.00"), "grades not wiped", 90);
    }

    private static void testAddGrade() {
        CommandProcessor p = freshProcessor();
        p.processCommand("REGISTER,101,Ali");
        check(p.processCommand("ADD_GRADE,101,88.5").contains("Success"), "first grade", 96);
        check(p.processCommand("ADD_GRADE,101,72").contains("Success"), "second grade", 97);
        String report = p.processCommand("REPORT,101");
        check(report.contains("80.25"), "average is 80.25", 99);
        check(report.contains("Grades: 2"), "grade count is 2", 100);
    }

    private static void testBadGrades() {
        CommandProcessor p = freshProcessor();
        p.processCommand("REGISTER,101,Ali");

        check(p.processCommand("ADD_GRADE,101,-5").contains("Error"), "negative grade refused", 106);
        check(p.processCommand("ADD_GRADE,101,150").contains("Error"), "grade above 100 refused", 107);
        check(p.processCommand("ADD_GRADE,101,NaN").contains("Error"), "NaN refused", 108);
        check(p.processCommand("ADD_GRADE,101,abc").contains("valid number"), "text refused", 109);
        check(p.processCommand("ADD_GRADE,999,50").contains("Not Found"), "unknown student", 110);
        check(p.processCommand("REPORT,101").contains("Grades: 0"), "no bad grade was stored", 111);
    }

    private static void testNameWithComma() {
        CommandProcessor p = freshProcessor();
        p.processCommand("REGISTER,104,Ali, Jr");
        check(p.processCommand("REPORT,104").contains("Ali, Jr"), "comma kept inside the name", 117);
    }

    private static void testReport() {
        CommandProcessor p = freshProcessor();
        p.processCommand("REGISTER,101,Ali");
        p.processCommand("ADD_GRADE,101,75");
        String report = p.processCommand("REPORT,101");
        check(report.contains("Student ID: 101"), "report has the id", 124);
        check(report.contains("Ali"), "report has the name", 125);
        check(report.contains("Average: 75.00"), "report has the average", 126);
        check(p.processCommand("REPORT,999").contains("Not Found"), "missing student in report", 127);
    }

    private static void testBadCommands() {
        CommandProcessor p = freshProcessor();
        check(p.processCommand("").contains("Empty"), "empty command", 132);
        check(p.processCommand("   ").contains("Empty"), "blank command", 133);
        check(p.processCommand(null).contains("Empty"), "null command", 134);
        check(p.processCommand("FOO,1").contains("Unknown"), "unknown command", 135);
        check(p.processCommand("REGISTER,101").contains("Missing"), "missing name", 136);
        check(p.processCommand("REGISTER,,").contains("Missing"), "empty id and name", 137);
        check(p.processCommand("ADD_GRADE,101").contains("Missing"), "missing grade", 138);
        check(p.processCommand("REPORT,").contains("Please enter"), "missing id in report", 139);
    }

    private static void testPersistence() {
        Path file = tempDir.resolve("persist.dat");
        DataStorage storage = new DataStorage(file.toString());
        Map<String, Student> db = new HashMap<>();

        CommandProcessor writer = new CommandProcessor(db, storage);
        writer.processCommand("REGISTER,101,Ali");
        writer.processCommand("ADD_GRADE,101,91");

        check(new File(file.toString()).exists(), "data file written", 151);

        DataStorage reopened = new DataStorage(file.toString());
        CommandProcessor reader = new CommandProcessor(reopened.load(), reopened);
        check(reader.studentCount() == 1, "student reloaded", 155);
        check(reader.processCommand("REPORT,101").contains("91.00"), "grades reloaded", 156);
    }

    private static void testCorruptFile() throws IOException {
        Path file = tempDir.resolve("broken.dat");
        try (FileOutputStream out = new FileOutputStream(file.toFile())) {
            out.write("this is not a java object".getBytes());
        }

        DataStorage storage = new DataStorage(file.toString());
        Map<String, Student> loaded = storage.load();

        check(loaded.isEmpty(), "corrupt file loads as empty", 168);
        check(new File(file + ".corrupt").exists(), "corrupt file moved aside", 169);
        check(!new File(file.toString()).exists(), "corrupt file no longer in place", 170);
    }
}
