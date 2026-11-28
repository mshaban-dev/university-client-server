import java.util.Map;

// Turns one line of client text into one line of reply.
// Kept separate from the server so the tests can call it without a socket.
public class CommandProcessor {
    private final Map<String, Student> database;
    private final DataStorage storage;

    public CommandProcessor(Map<String, Student> database, DataStorage storage) {
        this.database = database;
        this.storage = storage;
    }

    public int studentCount() { return database.size(); }

    // One command at a time, because every command can touch the shared map
    // and the data file.
    public synchronized String processCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return "Error: Empty Command";
        }

        // Limit 3 keeps a name that contains commas together: "Ali, Jr".
        String[] parts = command.split(",", 3);
        String action = parts[0].trim();

        try {
            if (action.equals("REGISTER")) {
                if (parts.length < 3 || parts[1].trim().isEmpty() || parts[2].trim().isEmpty()) {
                    return "Error: Missing ID or Name!";
                }
                String id = parts[1].trim();
                String name = parts[2].trim();

                if (database.containsKey(id)) {
                    return "Error: Student ID already registered!";
                }

                database.put(id, new Student(id, name));
                storage.save(database);
                return "Success: Student (" + name + ") Registered.";

            } else if (action.equals("ADD_GRADE")) {
                if (parts.length < 3 || parts[1].trim().isEmpty() || parts[2].trim().isEmpty()) {
                    return "Error: Missing ID or Grade!";
                }
                String id = parts[1].trim();
                Student student = database.get(id);
                if (student == null) {
                    return "Error: Student Not Found!";
                }

                double grade = Double.parseDouble(parts[2].trim());
                if (!student.addGrade(grade)) {
                    return "Error: Grade must be a number between " + (int) Student.MIN_GRADE
                            + " and " + (int) Student.MAX_GRADE + "!";
                }
                storage.save(database);
                return "Success: Grade Added.";

            } else if (action.equals("REPORT")) {
                if (parts.length < 2 || parts[1].trim().isEmpty()) {
                    return "Error: Please enter Student ID first!";
                }
                Student student = database.get(parts[1].trim());
                return (student != null) ? student.generateReport() : "Error: Student Not Found!";
            }
        } catch (NumberFormatException e) {
            return "Error: Grade must be a valid number!";
        } catch (Exception e) {
            return "Error Processing Command.";
        }
        return "Unknown Command";
    }
}
