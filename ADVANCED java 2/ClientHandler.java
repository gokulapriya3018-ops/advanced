import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

/**
 * ClientHandler is responsible for managing a single connected client socket.
 * It implements Runnable to run on a dedicated thread, reading incoming
 * messages
 * from the client and broadcasting them or executing commands.
 */
public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ChatServer server;
    private BufferedReader reader;
    private PrintWriter writer;
    private String nickname;
    private boolean isConnected = true;
    private boolean isClosed = false;

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            // Establish auto-flushing output stream and buffered input stream
            writer = new PrintWriter(socket.getOutputStream(), true);
            reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Perform nickname handshake
            if (!handleHandshake()) {
                closeConnection();
                return;
            }

            // Chat loop
            String clientMessage;
            while (isConnected && (clientMessage = reader.readLine()) != null) {
                // Ignore empty messages
                if (clientMessage.trim().isEmpty()) {
                    continue;
                }

                // Handle commands starting with '/'
                if (clientMessage.startsWith("/")) {
                    handleCommand(clientMessage);
                } else {
                    // Standard message: broadcast to all other clients
                    String formattedMessage = String.format("[%s]: %s", nickname, clientMessage);
                    server.broadcast(formattedMessage, this);
                }
            }
        } catch (IOException e) {
            // Handle expected socket disconnects gracefully without massive stack traces
            if (isConnected) {
                ChatServer.logError("Connection error with client '" + nickname + "': " + e.getMessage());
            }
        } finally {
            closeConnection();
        }
    }

    /**
     * Conducts the initial handshake with the client to register a unique nickname.
     * 
     * @return true if successful, false if the connection was terminated.
     */
    private boolean handleHandshake() throws IOException {
        sendMessage("WELCOME to the Multithreaded Chat Server!");

        while (isConnected) {
            sendMessage("SUBMIT_NICKNAME: Please enter a unique nickname (letters/numbers/underscores only):");
            String inputName = reader.readLine();

            if (inputName == null) {
                return false; // Client disconnected early
            }

            inputName = inputName.trim();

            if (inputName.isEmpty()) {
                sendMessage("ERROR: Nickname cannot be empty.");
                continue;
            }

            // Validate alphanumeric nickname structure
            if (!inputName.matches("^[a-zA-Z0-9_]{1,15}$")) {
                sendMessage("ERROR: Nickname must be alphanumeric (1-15 characters, underscores allowed).");
                continue;
            }

            // Check uniqueness
            if (server.isNicknameTaken(inputName)) {
                sendMessage("ERROR: The nickname '" + inputName + "' is already taken. Please choose another.");
                continue;
            }

            // Nickname accepted
            this.nickname = inputName;
            sendMessage("NICKNAME_ACCEPTED: Successfully registered as " + nickname + ".");

            // Register with server and announce to others
            server.addClient(this);
            server.systemBroadcast(nickname + " has joined the chat room!");
            sendMessage("--- Type /help to view available commands ---");
            return true;
        }
        return false;
    }

    /**
     * Parses and executes client slash commands.
     * 
     * @param commandStr The command entered by the client.
     */
    private void handleCommand(String commandStr) {
        String[] parts = commandStr.split("\\s+", 2);
        String command = parts[0].toLowerCase();

        switch (command) {
            case "/quit":
            case "/exit":
                sendMessage("SYSTEM: Disconnecting... Goodbye!");
                isConnected = false;
                break;

            case "/list":
                List<String> users = server.getActiveNicknames();
                sendMessage("--- Active Users (" + users.size() + ") ---");
                for (String user : users) {
                    sendMessage(user.equals(this.nickname) ? "  * " + user + " (You)" : "    " + user);
                }
                sendMessage("------------------------");
                break;

            case "/help":
                sendMessage("--- Available Commands ---");
                sendMessage("  /list                    - View all connected active users");
                sendMessage("  /whisper <user> <msg>    - Send a private message to a specific user");
                sendMessage("  /quit or /exit           - Leave the chat server");
                sendMessage("  /help                    - Show this commands list");
                sendMessage("--------------------------");
                break;

            case "/whisper":
            case "/pm":
                if (parts.length < 2) {
                    sendMessage("ERROR: Invalid command syntax. Use /whisper <username> <message>");
                    break;
                }

                String[] whisperParts = parts[1].split("\\s+", 2);
                if (whisperParts.length < 2) {
                    sendMessage("ERROR: Please specify a message. Use /whisper <username> <message>");
                    break;
                }

                String recipient = whisperParts[0];
                String secretMessage = whisperParts[1];

                if (recipient.equalsIgnoreCase(this.nickname)) {
                    sendMessage("ERROR: You cannot whisper to yourself!");
                    break;
                }

                // Delegate private message delivery to the server
                boolean sent = server.sendPrivateMessage1(secretMessage, recipient, this);
                if (!sent) {
                    sendMessage("ERROR: User '" + recipient + "' is not online or doesn't exist.");
                }
                break;

            default:
                sendMessage("ERROR: Unknown command '" + command + "'. Type /help to see all commands.");
                break;
        }
    }

    /**
     * Sends a raw line of text to this client's output socket.
     * 
     * @param message Text to send.
     */
    public void sendMessage(String message) {
        if (writer != null) {
            writer.println(message);
        }
    }

    /**
     * Safely closes all underlying socket and thread stream resources for this
     * client.
     */
    public synchronized void closeConnection() {
        if (isClosed) {
            return;
        }
        isClosed = true;
        isConnected = false;

        // Deregister client from the server list
        if (nickname != null) {
            server.removeClient(this);
            server.systemBroadcast(nickname + " has left the chat room.");
        }

        // Close streams and socket
        try {
            if (reader != null) {
                reader.close();
            }
        } catch (IOException e) {
            ChatServer.logError("Error closing reader for " + nickname + ": " + e.getMessage());
        }

        if (writer != null) {
            writer.close();
        }

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            ChatServer.logError("Error closing socket for " + nickname + ": " + e.getMessage());
        }
    }

    public String getNickname() {
        return nickname;
    }

    public String getClientAddress() {
        return socket != null ? socket.getRemoteSocketAddress().toString() : "Unknown";
    }
}
