package dao;

import model.User;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for handling CRUD operations on the Users table.
 */
public class UserDAO {

    /**
     * Registers a new user.
     * @param user The user details.
     * @return true if added successfully.
     */
    public boolean addUser(User user) {
        User existingUser = getUserByEmail(user.getEmail());
        if (existingUser != null) {
            System.err.println("Cannot add user: A user with email " + user.getEmail() + " is already registered.");
            return false;
        }

        String sql = "INSERT INTO users (name, email) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail().trim().toLowerCase());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        user.setId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Error adding new user: " + user.getName());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves a user by their Database ID.
     * @param id The database ID.
     * @return User object if found, null otherwise.
     */
    public User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user with ID: " + id);
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves a user by their email address.
     * @param email The email address to search.
     * @return User object if found, null otherwise.
     */
    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM users WHERE LOWER(email) = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user with email: " + email);
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all registered users.
     * @return List of all users.
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listing all users");
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Updates an existing user's details.
     * @param user The user object with updated fields.
     * @return true if updated successfully.
     */
    public boolean updateUser(User user) {
        User existingUser = getUserByEmail(user.getEmail());
        if (existingUser != null && existingUser.getId() != user.getId()) {
            System.err.println("Cannot update user: Email " + user.getEmail() + " is already taken by another user.");
            return false;
        }

        String sql = "UPDATE users SET name = ?, email = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail().trim().toLowerCase());
            pstmt.setInt(3, user.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user with ID: " + user.getId());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a user by ID. Refuses if they have books currently borrowed.
     * @param id The database ID of the user.
     * @return true if successfully deleted.
     */
    public boolean deleteUser(int id) {
        // Prevent deleting if the user has borrowed books that aren't returned yet
        String checkBorrowSql = "SELECT COUNT(*) FROM transactions WHERE user_id = ? AND status = 'BORROWED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(checkBorrowSql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.err.println("Cannot delete user: This user has borrowed books that have not been returned yet.");
                    return false;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error verifying outstanding borrowings for user ID: " + id);
            e.printStackTrace();
            return false;
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user with ID: " + id);
            e.printStackTrace();
            return false;
        }
    }

    // Helper mapper
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email")
        );
    }
}
