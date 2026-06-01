package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility class to manage H2 database connections and automatically
 * initialize database tables if they do not exist.
 */
public class DatabaseConnection {
    // Database connection URL.
    // AUTO_SERVER=TRUE allows multiple processes/sessions to access the database concurrently.
    private static final String URL = "jdbc:h2:./db/library_db;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    static {
        try {
            // Load the H2 Driver class
            Class.forName("org.h2.Driver");
            // Setup DB tables
            initializeDatabaseSchema();
        } catch (ClassNotFoundException e) {
            System.err.println("CRITICAL ERROR: H2 Database Driver not found. Make sure lib/h2.jar is on the classpath.");
            e.printStackTrace();
        }
    }

    /**
     * Gets a connection to the local H2 embedded database.
     * @return a Connection object
     * @throws SQLException if a database access error occurs
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Creates required database tables for books, users, and transactions
     * if they do not already exist.
     */
    private static void initializeDatabaseSchema() {
        // Ensure target directory exists for database file
        java.io.File dbDir = new java.io.File("./db");
        if (!dbDir.exists()) {
            dbDir.mkdirs();
        }

        String createBooksTable = "CREATE TABLE IF NOT EXISTS books (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "title VARCHAR(255) NOT NULL, " +
                "author VARCHAR(255) NOT NULL, " +
                "isbn VARCHAR(50) UNIQUE NOT NULL, " +
                "quantity INT NOT NULL DEFAULT 1, " +
                "available_quantity INT NOT NULL DEFAULT 1" +
                ");";

        String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "email VARCHAR(255) UNIQUE NOT NULL" +
                ");";

        String createTransactionsTable = "CREATE TABLE IF NOT EXISTS transactions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "book_id INT NOT NULL, " +
                "user_id INT NOT NULL, " +
                "borrow_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "return_date TIMESTAMP, " +
                "status VARCHAR(50) NOT NULL DEFAULT 'BORROWED', " +
                "FOREIGN KEY (book_id) REFERENCES books(id) ON DELETE CASCADE, " +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(createBooksTable);
            stmt.execute(createUsersTable);
            stmt.execute(createTransactionsTable);
            
        } catch (SQLException e) {
            System.err.println("CRITICAL ERROR: Failed to initialize database schema.");
            e.printStackTrace();
        }
    }
}
