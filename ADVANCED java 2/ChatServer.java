import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * ChatServer is the central server class for the multithreaded chat
 * application.
 * It listens for incoming TCP socket connections, manages connected clients in
 * a
 * thread-safe manner, and handles broadcasting messages to clients.
 */
public class ChatServer {
    private static final int DEFAULT_PORT = 12345;
    private final int port;

    // Thread-safe list to keep track of active ClientHandlers
    private final List<ClientHandler> activeClients = new CopyOnWriteArrayList<>();
    private ServerSocket serverSocket;
    private boolean isRunning = false;

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ChatServer(int port) {
        this.port = port;
    }

    /**
     * Starts the chat server.
     */
    public void start() {
        isRunning = true;
        try {
            serverSocket = new ServerSocket(port);
            log("Server successfully started on port " + port);
            log("Waiting for clients to connect...");

            // Add a shutdown hook to cleanly shut down server resources
            Runtime.getRuntime().addShutdownHook(new Thread(this::stop, "Shutdown-Hook"));

            while (isRunning) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    log("New connection attempt from: " + clientSocket.getRemoteSocketAddress());

                    // Create a handler for the connected client and spin it off in a new thread
                    ClientHandler handler = new ClientHandler(clientSocket, this);
                    Thread thread = new Thread(handler);
                    thread.start();
                } catch (IOException e) {
                    if (!isRunning) {
                        log("Server socket closed on shutdown.");
                    } else {
                        logError("Error accepting incoming connection: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            logError("Could not start server on port " + port + ": " + e.getMessage());
        } finally {
            stop();
        }
    }

    /**
     * Gracefully stops the server, notifying all connected clients and closing
     * resources.
     */
    public synchronized void stop() {
        if (!isRunning) {
            return;
        }
        isRunning = false;
        log("Initiating server shutdown sequence...");

        // Broadcast a shutdown notification to all clients
        systemBroadcast("SERVER_SHUTDOWN: The chat server is shutting down. Goodbye!");

        // Disconnect all clients
        for (ClientHandler client : activeClients) {
            client.closeConnection();
        }
        activeClients.clear();

        // Close the ServerSocket
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
                log("Server socket closed.");
            } catch (IOException e) {
                logError("Error closing server socket: " + e.getMessage());
            }
        }
        log("Server has stopped completely.");
    }

    /**
     * Broadcasts a message from a specific client to all other active clients.
     * 
     * @param message The message to send.
     * @param sender  The client handler that sent the message (so they don't
     *                receive it again).
     */
    public void broadcast(String message, ClientHandler sender) {
        for (ClientHandler client : activeClients) {
            // Send to all clients except the sender
            if (client != sender) {
                client.sendMessage(message);
            }
        }
    }

    /**
     * Broadcasts a system/administrative message to all connected clients.
     * 
     * @param message The system message.
     */
    public void systemBroadcast(String message) {
        String formattedMessage = "[SYSTEM] " + message;
        log(formattedMessage);
        for (ClientHandler client : activeClients) {
            client.sendMessage(formattedMessage);
        }
    }

    /**
     * Adds a newly registered client to the active list.
     * 
     * @param client The client handler to add.
     */
    public void addClient(ClientHandler client) {
        activeClients.add(client);
        log("Registered client: " + client.getNickname() + " (" + client.getClientAddress() + ")");
    }

    /**
     * Removes a disconnected client from the active list.
     * 
     * @param client The client handler to remove.
     */
    public void removeClient(ClientHandler client) {
        if (activeClients.remove(client)) {
            log("Deregistered client: " + client.getNickname());
        }
    }

    /**
     * Sends a private message to a specific client.
     * 
     * @param message        The message to send.
     * @param targetNickname The nickname of the recipient.
     * @param sender         The client handler sending the message.
     * @return true if the recipient was found and messaged, false otherwise.
     */
    public boolean sendPrivateMessage1(String message, String targetNickname, ClientHandler sender) {
        for (ClientHandler client : activeClients) {
            if (client.getNickname() != null && client.getNickname().equalsIgnoreCase(targetNickname.trim())) {
                client.sendMessage(String.format("[WHISPER] [%s -> You]: %s", sender.getNickname(), message));
                sender.sendMessage(String.format("[WHISPER] [You -> %s]: %s", targetNickname, message));
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if a nickname is already in use by another active client.
     * 
     * @param nicknam        name to check.
     * @return true if the n name is taken, false otherwise.
     */         
    public boolean isNicknameTaken(String nickname) {
        for (ClientHandler client : activeClients) {
            if (client.getNickname() != null && client.getNickname().equalsIgnoreCase(nickname.trim())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Gets a list of all active nicknames connected to the server.
     * 
     * @return List of usernames.
     */
    public List<String> getActiveNicknames() {
        List<String> names = new java.util.ArrayList<>();
        for (ClientHandler client : activeClients) {
            if (client.getNickname() != null) {
                names.add(client.getNickname());
            }
        }
        return names;
    }

    /**
     * Formatted logging utility for standard information.
     */
    public static void log(String message) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        System.out.println(String.format("[%s] [INFO] %s", timestamp, message));
    }

    /**
     * Formatted logging utility for error scenarios.
     */
    public static void logError(String error) {
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMAT);
        System.err.println(String.format("[%s] [ERROR] %s", timestamp, error));
    }

    /**
     * Main entry point to run the Chat Server.
     */
    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                logError("Invalid port argument: '" + args[0] + "'. Using default port " + DEFAULT_PORT);
            }
        }
        ChatServer server = new ChatServer(port);
        server.start();
    }
}
