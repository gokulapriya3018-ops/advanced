import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;

/**
 * ChatClient connects to the ChatServer, starts an asynchronous ReadThread
 * to listen for incoming messages from other clients, and runs a console loop
 * in the main thread to send user input.
 */
public class ChatClient {
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 12345;

    private final String host;
    private final int port;
    private Socket socket;
    private PrintWriter writer;
    private BufferedReader reader;
    private volatile boolean isRunning = true;

    public ChatClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Starts the client: connects to the server and runs input/output loops.
     */
    public void start() {
        try {
            System.out.println("Connecting to server at " + host + ":" + port + "...");
            socket = new Socket(host, port);
            System.out.println("Connected successfully!");

            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Launch background thread to listen for server broadcasts
            Thread readThread = new Thread(this::listenForServerMessages, "ChatClient-ReadThread");
            readThread.start();

            // Run console loop on main thread to send messages/commands
            runConsoleWriteLoop();

        } catch (UnknownHostException e) {
            System.err.println("Error: Unknown host '" + host + "'");
        } catch (IOException e) {
            System.err.println("Error: Could not connect to the server at " + host + ":" + port);
            System.err.println("Make sure the ChatServer is running and accessible.");
        } finally {
            closeResources();
        }
    }

    /**
     * Reads keyboard input from the user and writes it to the server socket.
     */
    private void runConsoleWriteLoop() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("================================================");
        System.out.println(" Welcome to the Multithreaded Console Chat App! ");
        System.out.println("================================================");

        try {
            while (isRunning) {
                // If scanner has next line, read it
                if (scanner.hasNextLine()) {
                    String userInput = scanner.nextLine();
                    
                    if (!isRunning) {
                        break;
                    }

                    // Send to server
                    if (writer != null) {
                        writer.println(userInput);
                    }

                    // If user manually typed /quit or /exit, break and close client
                    String trimmedInput = userInput.trim().toLowerCase();
                    if (trimmedInput.equals("/quit") || trimmedInput.equals("/exit")) {
                        isRunning = false;
                        break;
                    }
                } else {
                    // Stdin closed (e.g. Ctrl+D)
                    break;
                }
            }
        } catch (Exception e) {
            if (isRunning) {
                System.err.println("Console input error: " + e.getMessage());
            }
        } finally {
            scanner.close();
        }
    }

    /**
     * Background thread runner that listens for messages pushed from the server socket.
     */
    private void listenForServerMessages() {
        try {
            String serverMessage;
            while (isRunning && (serverMessage = reader.readLine()) != null) {
                // Intercept custom protocol triggers if we want special client handling
                if (serverMessage.startsWith("SUBMIT_NICKNAME:")) {
                    System.out.print(serverMessage.substring("SUBMIT_NICKNAME:".length()).trim() + " ");
                } else if (serverMessage.startsWith("ERROR:")) {
                    System.out.println("\u001B[31m" + serverMessage + "\u001B[0m"); // Print error in red
                } else if (serverMessage.startsWith("NICKNAME_ACCEPTED:")) {
                    System.out.println("\u001B[32m" + serverMessage + "\u001B[0m"); // Print acceptance in green
                } else if (serverMessage.startsWith("[SYSTEM]")) {
                    System.out.println("\u001B[36m" + serverMessage + "\u001B[0m"); // Print system msgs in cyan
                } else if (serverMessage.startsWith("[WHISPER]")) {
                    System.out.println("\u001B[35m" + serverMessage + "\u001B[0m"); // Print whispers in purple
                } else {
                    System.out.println(serverMessage);
                }
            }
        } catch (IOException e) {
            if (isRunning) {
                System.out.println("\n[SYSTEM] Lost connection to the server.");
            }
        } finally {
            if (isRunning) {
                isRunning = false;
                System.out.println("[SYSTEM] Connection closed. Press ENTER to exit.");
            }
        }
    }

    /**
     * Quietly closes socket connections and stream resources.
     */
    private void closeResources() {
        isRunning = false;
        try {
            if (reader != null) {
                reader.close();
            }
        } catch (IOException e) {
            // Ignored
        }

        if (writer != null) {
            writer.close();
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            // Ignored
        }
    }

    /**
     * Main entry point for the Chat Client.
     */
    public static void main(String[] args) {
        Scanner setupScanner = new Scanner(System.in);
        
        System.out.print("Enter server address [Default: localhost]: ");
        String hostInput = setupScanner.nextLine().trim();
        String host = hostInput.isEmpty() ? DEFAULT_HOST : hostInput;

        System.out.print("Enter server port [Default: 12345]: ");
        String portInput = setupScanner.nextLine().trim();
        int port = DEFAULT_PORT;
        if (!portInput.isEmpty()) {
            try {
                port = Integer.parseInt(portInput);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number format. Using default: " + DEFAULT_PORT);
            }
        }

        // Initialize and start client
        ChatClient client = new ChatClient(host, port);
        client.start();
        
        setupScanner.close();
    }
}
