import java.io.*;
import java.net.*;

class Client {

    private Socket socket;
    private BufferedReader br; // from server
    private PrintWriter pw;    // to server
    private BufferedReader consoleReader; // from console
    private volatile boolean running = true;

    public Client(String host, int port) {
        try {
            System.out.println("Connecting to server...");
            socket = new Socket(host, port);
            System.out.println("Connected to server: " + socket.getInetAddress());

            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            pw = new PrintWriter(socket.getOutputStream(), true);
            consoleReader = new BufferedReader(new InputStreamReader(System.in));

            startReading();
            startWriting();

        } catch (IOException e) {
            System.err.println("Error connecting to server: " + e.getMessage());
            closeResources();
        }
    }

    private void startReading() {
        Runnable readerTask = () -> {
            System.err.println("Reader thread started");
            try {
                String msg;
                while (running && (msg = br.readLine()) != null) {
                    if ("quit".equalsIgnoreCase(msg.trim())) {
                        System.out.println("Server ended the chat.");
                        running = false;
                        break;
                    }
                    System.out.println("Server: " + msg);
                }
            } catch (IOException e) {
                if (running) System.err.println("Reader error: " + e.getMessage());
            } finally {
                closeResources();
            }
        };
        new Thread(readerTask).start();
    }

    private void startWriting() {
        Runnable writerTask = () -> {
            System.err.println("Writer thread started");
            try {
                while (running) {
                    String content = consoleReader.readLine();
                    if (content == null) break;
                    pw.println(content);
                    if ("quit".equalsIgnoreCase(content.trim())) {
                        running = false;
                        break;
                    }
                }
            } catch (IOException e) {
                if (running) System.err.println("Writer error: " + e.getMessage());
            } finally {
                closeResources();
            }
        };
        new Thread(writerTask).start();
    }

    private void closeResources() {
        running = false;
        try { if (br != null) br.close(); } catch (IOException ignored) {}
        if (pw != null) pw.close();
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        try { if (consoleReader != null) consoleReader.close(); } catch (IOException ignored) {}
        System.out.println("Client resources closed. Goodbye!");
    }

    public static void main(String[] args) {
        new Client("127.0.0.1", 6969);
    }
}
