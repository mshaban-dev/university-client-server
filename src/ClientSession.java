import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Handles one connected client on its own thread.
public class ClientSession implements Runnable {
    private final Socket socket;
    private final CommandProcessor processor;

    public ClientSession(Socket socket, CommandProcessor processor) {
        this.socket = socket;
        this.processor = processor;
    }

    @Override
    public void run() {
        String client = socket.getRemoteSocketAddress().toString();

        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String request;
            while ((request = in.readLine()) != null) {
                if (request.equals("EXIT")) {
                    break;
                }
                out.println(processor.processCommand(request));
            }
            System.out.println("[Server Logs]: Client disconnected: " + client);

        } catch (IOException e) {
            System.out.println("[Server Logs]: Connection lost with " + client);
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
                // nothing useful to do here
            }
        }
    }
}
