package dao;

import model.Transaction;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for handling transactional borrowing/returning operations,
 * ensuring ACID properties using JDBC transaction commit/rollback controls.
 */
public class TransactionDAO {

    /**
     * Borrows a book for a user.
     * Decrements the book's available stock and inserts a borrowing record transactionally.
     * If there is no stock, or if an error occurs, the entire transaction is rolled back.
     * @param bookId The ID of the book to borrow.
     * @param userId The ID of the user borrowing the book.
     * @return true if borrowing succeeded, false otherwise.
     */
    public boolean borrowBook(int bookId, int userId) {
        Connection conn = null;
        PreparedStatement checkBookStmt = null;
        PreparedStatement checkUserStmt = null;
        PreparedStatement checkAlreadyBorrowedStmt = null;
        PreparedStatement updateBookStmt = null;
        PreparedStatement insertTxStmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            // Start Transaction
            conn.setAutoCommit(false);

            // 1. Verify user exists
            String checkUserSql = "SELECT name FROM users WHERE id = ?";
            checkUserStmt = conn.prepareStatement(checkUserSql);
            checkUserStmt.setInt(1, userId);
            try (ResultSet rs = checkUserStmt.executeQuery()) {
                if (!rs.next()) {
                    System.err.println("Transaction Failed: User with ID " + userId + " does not exist.");
                    conn.rollback();
                    return false;
                }
            }

            // 2. Verify book exists and get current available quantity
            String checkBookSql = "SELECT title, available_quantity FROM books WHERE id = ? FOR UPDATE";
            checkBookStmt = conn.prepareStatement(checkBookSql);
            checkBookStmt.setInt(1, bookId);
            int availableQuantity = 0;
            try (ResultSet rs = checkBookStmt.executeQuery()) {
                if (!rs.next()) {
                    System.err.println("Transaction Failed: Book with ID " + bookId + " does not exist.");
                    conn.rollback();
                    return false;
                }
                availableQuantity = rs.getInt("available_quantity");
            }

            // 3. Check if user already has an active borrow for this exact book
            // (Standard library rule: a user cannot borrow multiple copies of the exact same book at the same time)
            String checkAlreadyBorrowedSql = "SELECT id FROM transactions WHERE book_id = ? AND user_id = ? AND status = 'BORROWED'";
            checkAlreadyBorrowedStmt = conn.prepareStatement(checkAlreadyBorrowedSql);
            checkAlreadyBorrowedStmt.setInt(1, bookId);
            checkAlreadyBorrowedStmt.setInt(2, userId);
            try (ResultSet rs = checkAlreadyBorrowedStmt.executeQuery()) {
                if (rs.next()) {
                    System.err.println("Transaction Failed: User has already borrowed this book and hasn't returned it yet.");
                    conn.rollback();
                    return false;
                }
            }

            // 4. Check if book stock is available
            if (availableQuantity <= 0) {
                System.err.println("Transaction Failed: No copies of this book are currently available for borrowing.");
                conn.rollback();
                return false;
            }

            // 5. Decrement available quantity of the book
            String updateBookSql = "UPDATE books SET available_quantity = available_quantity - 1 WHERE id = ?";
            updateBookStmt = conn.prepareStatement(updateBookSql);
            updateBookStmt.setInt(1, bookId);
            updateBookStmt.executeUpdate();

            // 6. Insert new transaction record
            String insertTxSql = "INSERT INTO transactions (book_id, user_id, status) VALUES (?, ?, 'BORROWED')";
            insertTxStmt = conn.prepareStatement(insertTxSql);
            insertTxStmt.setInt(1, bookId);
            insertTxStmt.setInt(2, userId);
            insertTxStmt.executeUpdate();

            // All operations succeeded, commit the transaction
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction Error: Rollback triggered during borrow operation.");
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            // Clean close resources
            closeQuietly(checkUserStmt);
            closeQuietly(checkBookStmt);
            closeQuietly(checkAlreadyBorrowedStmt);
            closeQuietly(updateBookStmt);
            closeQuietly(insertTxStmt);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Returns a borrowed book.
     * Increments the book's available stock and updates the borrowing record status to 'RETURNED'.
     * @param bookId The ID of the book to return.
     * @param userId The ID of the user returning the book.
     * @return true if return succeeded, false otherwise.
     */
    public boolean returnBook(int bookId, int userId) {
        Connection conn = null;
        PreparedStatement checkTxStmt = null;
        PreparedStatement updateBookStmt = null;
        PreparedStatement updateTxStmt = null;

        try {
            conn = DatabaseConnection.getConnection();
            // Start Transaction
            conn.setAutoCommit(false);

            // 1. Verify active transaction exists
            String checkTxSql = "SELECT id FROM transactions WHERE book_id = ? AND user_id = ? AND status = 'BORROWED'";
            checkTxStmt = conn.prepareStatement(checkTxSql);
            checkTxStmt.setInt(1, bookId);
            checkTxStmt.setInt(2, userId);
            int transactionId = -1;
            try (ResultSet rs = checkTxStmt.executeQuery()) {
                if (rs.next()) {
                    transactionId = rs.getInt("id");
                } else {
                    System.err.println("Transaction Failed: No active borrow transaction found for user ID " + userId + " and book ID " + bookId);
                    conn.rollback();
                    return false;
                }
            }

            // 2. Increment available quantity of the book
            String updateBookSql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE id = ?";
            updateBookStmt = conn.prepareStatement(updateBookSql);
            updateBookStmt.setInt(1, bookId);
            updateBookStmt.executeUpdate();

            // 3. Mark the transaction status as 'RETURNED' and set return_date to current time
            String updateTxSql = "UPDATE transactions SET status = 'RETURNED', return_date = CURRENT_TIMESTAMP WHERE id = ?";
            updateTxStmt = conn.prepareStatement(updateTxSql);
            updateTxStmt.setInt(1, transactionId);
            updateTxStmt.executeUpdate();

            // All operations succeeded, commit the transaction
            conn.commit();
            return true;

        } catch (SQLException e) {
            System.err.println("Transaction Error: Rollback triggered during return operation.");
            e.printStackTrace();
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            closeQuietly(checkTxStmt);
            closeQuietly(updateBookStmt);
            closeQuietly(updateTxStmt);
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Lists all transactions in the library, including joined usernames and book titles.
     * @return List of all transactions.
     */
    public List<Transaction> getAllTransactions() {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title AS book_title, u.name AS user_name " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.id " +
                "JOIN users u ON t.user_id = u.id " +
                "ORDER BY t.borrow_date DESC";
                
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Transaction tx = new Transaction(
                    rs.getInt("id"),
                    rs.getInt("book_id"),
                    rs.getInt("user_id"),
                    rs.getTimestamp("borrow_date"),
                    rs.getTimestamp("return_date"),
                    rs.getString("status")
                );
                tx.setBookTitle(rs.getString("book_title"));
                tx.setUserName(rs.getString("user_name"));
                transactions.add(tx);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching transactions list");
            e.printStackTrace();
        }
        return transactions;
    }

    /**
     * Fetches all active (borrowed and not returned) transactions for a user.
     * @param userId The ID of the user.
     * @return List of active transactions.
     */
    public List<Transaction> getActiveTransactionsForUser(int userId) {
        List<Transaction> transactions = new ArrayList<>();
        String sql = "SELECT t.*, b.title AS book_title, u.name AS user_name " +
                "FROM transactions t " +
                "JOIN books b ON t.book_id = b.id " +
                "JOIN users u ON t.user_id = u.id " +
                "WHERE t.user_id = ? AND t.status = 'BORROWED' " +
                "ORDER BY t.borrow_date DESC";
                
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Transaction tx = new Transaction(
                        rs.getInt("id"),
                        rs.getInt("book_id"),
                        rs.getInt("user_id"),
                        rs.getTimestamp("borrow_date"),
                        rs.getTimestamp("return_date"),
                        rs.getString("status")
                    );
                    tx.setBookTitle(rs.getString("book_title"));
                    tx.setUserName(rs.getString("user_name"));
                    transactions.add(tx);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching active transactions for user: " + userId);
            e.printStackTrace();
        }
        return transactions;
    }

    private void closeQuietly(AutoCloseable stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (Exception ignored) {}
        }
    }
}
