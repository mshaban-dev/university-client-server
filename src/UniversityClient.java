import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

// Usage: java UniversityClient [host] [port]
public class UniversityClient extends JFrame {
    private static final long serialVersionUID = 1L;

    private final JTextField idInput = new JTextField();
    private final JTextField nameInput = new JTextField();
    private final JTextField gradeInput = new JTextField();
    private final JTextArea statusLog = new JTextArea(12, 30);

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;

    public UniversityClient(String host, int port) {
        setTitle("University Data System");
        setSize(450, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        inputPanel.add(new JLabel("Student ID:"));
        inputPanel.add(idInput);
        inputPanel.add(new JLabel("Student Name:"));
        inputPanel.add(nameInput);
        inputPanel.add(new JLabel("Course Grade:"));
        inputPanel.add(gradeInput);
        add(inputPanel, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton btnRegister = new JButton("Register Student");
        JButton btnAddGrade = new JButton("Add Grade");
        JButton btnReport = new JButton("Get Report");
        btnPanel.add(btnRegister);
        btnPanel.add(btnAddGrade);
        btnPanel.add(btnReport);
        add(btnPanel, BorderLayout.CENTER);

        statusLog.setEditable(false);
        add(new JScrollPane(statusLog), BorderLayout.SOUTH);

        connectToServer(host, port);

        btnRegister.addActionListener(e -> sendCommand("REGISTER," + idInput.getText() + "," + nameInput.getText()));
        btnAddGrade.addActionListener(e -> sendCommand("ADD_GRADE," + idInput.getText() + "," + gradeInput.getText()));
        btnReport.addActionListener(e -> sendCommand("REPORT," + idInput.getText()));

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                if (out != null) {
                    out.println("EXIT");
                }
                try {
                    if (socket != null) {
                        socket.close();
                    }
                } catch (IOException ignored) {
                    // closing on the way out
                }
            }
        });

        setVisible(true);
    }

    private void connectToServer(String host, int port) {
        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            statusLog.append("[System]: Connected to " + host + ":" + port + "\n");
        } catch (Exception e) {
            statusLog.append("[Error]: Cannot connect! Make sure UniversityServer is running first.\n");
        }
    }

    // The network call runs on its own thread. Doing it on the Swing event
    // thread froze the whole window until the server answered.
    private void sendCommand(String cmd) {
        if (out == null || in == null) {
            statusLog.append("[Error]: Not connected to server.\n");
            return;
        }

        new Thread(() -> {
            try {
                out.println(cmd);
                String response = in.readLine();
                SwingUtilities.invokeLater(() ->
                        statusLog.append(">> " + (response == null ? "(no response)" : response) + "\n"));
            } catch (IOException e) {
                SwingUtilities.invokeLater(() -> statusLog.append("[Error]: Communication lost!\n"));
            }
        }, "client-send").start();
    }

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        SwingUtilities.invokeLater(() -> new UniversityClient(host, port));
    }
}
