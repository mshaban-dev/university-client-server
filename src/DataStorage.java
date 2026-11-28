import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;

// Saves and loads the student database with Java serialization.
public class DataStorage {
    private final File file;

    public DataStorage(String path) {
        this.file = new File(path);
    }

    public File getFile() { return file; }

    // Writes to a temporary file first and then moves it into place, so a crash
    // halfway through cannot leave a half written database behind.
    public synchronized void save(Map<String, Student> db) {
        File temp = new File(file.getPath() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(temp))) {
            out.writeObject(new HashMap<>(db));
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
            return;
        }

        if (!temp.renameTo(file)) {
            System.out.println("Error saving data: could not replace " + file.getPath());
        }
    }

    // An unreadable file is moved aside instead of being silently ignored.
    // The old version returned an empty map on any error, and the next save
    // then overwrote the file, which lost the whole database.
    @SuppressWarnings("unchecked")
    public synchronized Map<String, Student> load() {
        if (!file.exists()) {
            return new HashMap<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object data = in.readObject();
            if (data instanceof Map) {
                return (Map<String, Student>) data;
            }
            System.out.println("Warning: " + file.getPath() + " did not contain a database.");
        } catch (Exception e) {
            System.out.println("Warning: could not read " + file.getPath() + ": " + e.getMessage());
        }

        File broken = new File(file.getPath() + ".corrupt");
        if (file.renameTo(broken)) {
            System.out.println("Moved unreadable file to " + broken.getPath());
        }
        return new HashMap<>();
    }
}
