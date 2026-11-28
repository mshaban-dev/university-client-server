import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Usage: java UniversityServer [port] [datafile]
// Defaults: port 8080, datafile university_data.dat
public class UniversityServer {
    // A fixed pool instead of one unbounded thread per client.
    private static final int MAX_CLIENTS = 20;

    public static void main(String[] args) {
        int port = 8080;
        String dataFile = "university_data.dat";

        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        if (args.length > 1) {
            dataFile = args[1];
        }

        DataStorage storage = new DataStorage(dataFile);
        Map<String, Student> database = storage.load();
        CommandProcessor processor = new CommandProcessor(database, storage);

        ExecutorService pool = Executors.newFixedThreadPool(MAX_CLIENTS);

        // Binding without a host address means every network interface can reach
        // the server. That is fine for a lab on one machine and wrong on a shared
        // network, which is part of why there is no login here yet.
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("=== University Server Started on Port " + port + " ===");
            System.out.println("Loaded " + processor.studentCount() + " students from " + storage.getFile().getPath());

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[Server Logs]: New client connected: " + clientSocket.getRemoteSocketAddress());
                pool.submit(new ClientSession(clientSocket, processor));
            }
        } catch (IOException e) {
            System.out.println("Server stopped: " + e.getMessage());
        } finally {
            pool.shutdown();
        }
    }
}
