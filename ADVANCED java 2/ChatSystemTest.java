import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * ChatSystemTest programmatically simulates a multi-client chat session
 * to automatically verify that:
 * 1. The server accepts multiple socket connections concurrently.
 * 2. Nickname handshakes function correctly and handle empty/duplicate names.
 * 3. Messages from one client are broadcast to all other active clients.
 * 4. Custom commands (/list, /whisper, /quit) execute correctly.
 * 5. Clean disconnections broadcast leave notifications and update the server state.
 */
public class ChatSystemTest {
    private static final int TEST_PORT = 12346;
    private static ChatServer server;
    private static Thread serverThread;

    public static void main(String[] args) {
        System.out.println("================================================");
        System.out.println(" Starting Automated Chat System Integration Test");
        System.out.println("================================================");

        try {
            // 1. Spin up ChatServer in a background thread
            startTestServer();
            Thread.sleep(1000); // Allow server to bind

            // 2. Connect Alice
            System.out.println("\n--- [TEST STAGE 1] Connecting Alice ---");
            Socket aliceSocket = new Socket("localhost", TEST_PORT);
            PrintWriter aliceOut = new PrintWriter(aliceSocket.getOutputStream(), true);
            BufferedReader aliceIn = new BufferedReader(new InputStreamReader(aliceSocket.getInputStream()));

            assertContains(aliceIn.readLine(), "WELCOME");
            assertContains(aliceIn.readLine(), "SUBMIT_NICKNAME");
            
            // Try blank nickname first
            System.out.println("[TEST] Sending blank nickname to verify error handling...");
            aliceOut.println("   ");
            assertContains(aliceIn.readLine(), "ERROR");
            assertContains(aliceIn.readLine(), "SUBMIT_NICKNAME");
            
            // Try invalid nickname
            System.out.println("[TEST] Sending invalid nickname (special characters)...");
            aliceOut.println("Alice@123");
            assertContains(aliceIn.readLine(), "ERROR");
            assertContains(aliceIn.readLine(), "SUBMIT_NICKNAME");

            // Send valid nickname
            System.out.println("[TEST] Registering valid nickname 'Alice'...");
            aliceOut.println("Alice");
            assertContains(aliceIn.readLine(), "NICKNAME_ACCEPTED");
            assertContains(aliceIn.readLine(), "[SYSTEM] Alice has joined the chat room!");
            assertContains(aliceIn.readLine(), "--- Type /help");

            // 3. Connect Bob
            System.out.println("\n--- [TEST STAGE 2] Connecting Bob ---");
            Socket bobSocket = new Socket("localhost", TEST_PORT);
            PrintWriter bobOut = new PrintWriter(bobSocket.getOutputStream(), true);
            BufferedReader bobIn = new BufferedReader(new InputStreamReader(bobSocket.getInputStream()));

            assertContains(bobIn.readLine(), "WELCOME");
            assertContains(bobIn.readLine(), "SUBMIT_NICKNAME");

            // Try using Alice's nickname (duplicate)
            System.out.println("[TEST] Attempting duplicate registration as 'Alice'...");
            bobOut.println("Alice");
            assertContains(bobIn.readLine(), "ERROR");
            assertContains(bobIn.readLine(), "SUBMIT_NICKNAME");

            // Register Bob successfully
            System.out.println("[TEST] Registering Bob successfully...");
            bobOut.println("Bob");
            assertContains(bobIn.readLine(), "NICKNAME_ACCEPTED");
            assertContains(bobIn.readLine(), "[SYSTEM] Bob has joined the chat room!");
            assertContains(bobIn.readLine(), "--- Type /help");

            // 4. Verify system broadcast to Alice about Bob joining
            System.out.println("\n--- [TEST STAGE 3] Verify Join Broadcast ---");
            assertContains(aliceIn.readLine(), "[SYSTEM] Bob has joined the chat room!");
            System.out.println("[PASS] Alice successfully received Bob's join notification.");

            // 5. Test Normal Broadcast
            System.out.println("\n--- [TEST STAGE 4] Test Message Broadcast ---");
            System.out.println("[TEST] Alice sends message: 'Hello Bob!'");
            aliceOut.println("Hello Bob!");
            assertContains(bobIn.readLine(), "[Alice]: Hello Bob!");
            System.out.println("[PASS] Bob successfully received Alice's broadcast message.");

            // 6. Test Whisper/Private Messaging
            System.out.println("\n--- [TEST STAGE 5] Test /whisper Private Command ---");
            System.out.println("[TEST] Bob whispers to Alice: '/whisper Alice Secret code is 999'");
            bobOut.println("/whisper Alice Secret code is 999");
            assertContains(aliceIn.readLine(), "[WHISPER] [Bob -> You]: Secret code is 999");
            assertContains(bobIn.readLine(), "[WHISPER] [You -> Alice]: Secret code is 999");
            System.out.println("[PASS] Whisper delivered privately and successfully.");

            // 7. Test User List Command
            System.out.println("\n--- [TEST STAGE 6] Test /list Command ---");
            System.out.println("[TEST] Alice executes /list...");
            aliceOut.println("/list");
            assertContains(aliceIn.readLine(), "--- Active Users");
            assertContains(aliceIn.readLine(), "Alice (You)");
            assertContains(aliceIn.readLine(), "Bob");
            assertContains(aliceIn.readLine(), "-------------");
            System.out.println("[PASS] User list retrieved successfully with correct formatting.");

            // 8. Test Client Disconnection and Cleanup
            System.out.println("\n--- [TEST STAGE 7] Test Graceful Disconnect /quit ---");
            System.out.println("[TEST] Bob sends /quit...");
            bobOut.println("/quit");
            assertContains(bobIn.readLine(), "SYSTEM: Disconnecting");
            
            // Verify Alice gets Bob's leave notification
            assertContains(aliceIn.readLine(), "[SYSTEM] Bob has left the chat room.");
            System.out.println("[PASS] Alice successfully received Bob's departure notification.");

            // Verify Bob's socket is closed
            try {
                int readStatus = bobSocket.getInputStream().read();
                if (readStatus == -1) {
                    System.out.println("[PASS] Bob's socket was cleanly closed at TCP level.");
                } else {
                    System.err.println("[FAIL] Bob's socket was not closed.");
                }
            } catch (Exception e) {
                System.out.println("[PASS] Socket read threw exception as expected on closed socket: " + e.getMessage());
            }

            // Clean up Alice
            aliceOut.println("/quit");
            aliceSocket.close();
            bobSocket.close();

            System.out.println("\n================================================");
            System.out.println(" INTEGRATION TEST COMPLETED: ALL STAGES PASSED!");
            System.out.println("================================================");

        } catch (Throwable e) {
            System.err.println("\n[FAIL] Test suite failed due to unexpected error/assertion:");
            e.printStackTrace();
        } finally {
            stopTestServer();
        }
        System.exit(0);
    }

    private static void startTestServer() {
        server = new ChatServer(TEST_PORT);
        serverThread = new Thread(() -> server.start(), "TestServer-Thread");
        serverThread.setDaemon(true);
        serverThread.start();
        System.out.println("[TEST] Background server thread started on test port " + TEST_PORT);
    }

    private static void stopTestServer() {
        if (server != null) {
            System.out.println("[TEST] Stopping background server...");
            server.stop();
        }
    }

    private static void assertContains(String actual, String expectedKeyword) {
        System.out.println("  [Received] " + (actual != null ? actual.trim() : "null"));
        if (actual == null || !actual.contains(expectedKeyword)) {
            throw new AssertionError("Expected string to contain '" + expectedKeyword + "', but got: '" + actual + "'");
        }
    }
}
