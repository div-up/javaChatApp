import java.io.*;
import java.net.*;

class Server {

    private ServerSocket serverSocket;
    private Socket socket;
    private BufferedReader br; // from client
    private PrintWriter pw;    // to client
    private BufferedReader consoleReader; // from console
    private volatile boolean running = true; // shared flag

    public Server(int port) {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("Server is ready. Waiting for client...");
            socket = serverSocket.accept();
            System.out.println("Client connected: " + socket.getInetAddress());

            br = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            pw = new PrintWriter(socket.getOutputStream(), true); // autoFlush enabled
            consoleReader = new BufferedReader(new InputStreamReader(System.in));

            startReading();
            startWriting();

        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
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
                        System.out.println("Client ended the chat.");
                        running = false;
                        break;
                    }
                    System.out.println("Client: " + msg);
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
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        try { if (consoleReader != null) consoleReader.close(); } catch (IOException ignored) {}
        System.out.println("Server resources closed. Goodbye!");
    }

    public static void main(String[] args) {
        System.out.println("Starting server...");
        new Server(6969);
    }
}
