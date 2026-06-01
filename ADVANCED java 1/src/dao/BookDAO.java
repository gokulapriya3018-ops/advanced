package dao;

import model.Book;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for handling CRUD operations on the Books table.
 */
public class BookDAO {

    /**
     * Adds a new book or increments quantity if ISBN already exists.
     * @param book The book details to add or update.
     * @return true if successful.
     */
    public boolean addBook(Book book) {
        Book existingBook = getBookByIsbn(book.getIsbn());
        
        if (existingBook != null) {
            // Book already exists! Let's increment its stock.
            int newQuantity = existingBook.getQuantity() + book.getQuantity();
            int newAvailable = existingBook.getAvailableQuantity() + book.getQuantity();
            
            String sql = "UPDATE books SET quantity = ?, available_quantity = ? WHERE isbn = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                
                pstmt.setInt(1, newQuantity);
                pstmt.setInt(2, newAvailable);
                pstmt.setString(3, book.getIsbn());
                
                return pstmt.executeUpdate() > 0;
            } catch (SQLException e) {
                System.err.println("Error incrementing stock for existing book ISBN: " + book.getIsbn());
                e.printStackTrace();
                return false;
            }
        } else {
            // New book, insert into database.
            String sql = "INSERT INTO books (title, author, isbn, quantity, available_quantity) VALUES (?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                
                pstmt.setString(1, book.getTitle());
                pstmt.setString(2, book.getAuthor());
                pstmt.setString(3, book.getIsbn());
                pstmt.setInt(4, book.getQuantity());
                pstmt.setInt(5, book.getQuantity()); // initially, all are available
                
                int affectedRows = pstmt.executeUpdate();
                if (affectedRows > 0) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            book.setId(rs.getInt(1));
                        }
                    }
                    return true;
                }
                return false;
            } catch (SQLException e) {
                System.err.println("Error adding new book: " + book.getTitle());
                e.printStackTrace();
                return false;
            }
        }
    }

    /**
     * Retrieves a book by its internal Database ID.
     * @param id The database ID of the book.
     * @return Book object if found, null otherwise.
     */
    public Book getBookById(int id) {
        String sql = "SELECT * FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching book with ID: " + id);
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves a book by its unique ISBN.
     * @param isbn The book ISBN.
     * @return Book object if found, null otherwise.
     */
    public Book getBookByIsbn(String isbn) {
        String sql = "SELECT * FROM books WHERE isbn = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, isbn.trim());
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBook(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching book with ISBN: " + isbn);
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves all books currently stored in the library database.
     * @return List of all books.
     */
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                books.add(mapResultSetToBook(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listing all books");
            e.printStackTrace();
        }
        return books;
    }

    /**
     * Searches for books matching a keyword in title, author, or ISBN.
     * @param keyword Search search-term.
     * @return List of matched books.
     */
    public List<Book> searchBooks(String keyword) {
        List<Book> books = new ArrayList<>();
        String sql = "SELECT * FROM books WHERE LOWER(title) LIKE ? OR LOWER(author) LIKE ? OR isbn LIKE ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + keyword.toLowerCase().trim() + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    books.add(mapResultSetToBook(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching for books with keyword: " + keyword);
            e.printStackTrace();
        }
        return books;
    }

    /**
     * Updates an existing book's details. Calculates and safety checks stock.
     * @param book Book with updated attributes.
     * @return true if updated successfully, false if not found or stock deduction invalid.
     */
    public boolean updateBook(Book book) {
        Book oldBook = getBookById(book.getId());
        if (oldBook == null) {
            System.err.println("Book with ID " + book.getId() + " does not exist.");
            return false;
        }

        int quantityDiff = book.getQuantity() - oldBook.getQuantity();
        int newAvailable = oldBook.getAvailableQuantity() + quantityDiff;

        // If we reduce quantity, ensure we don't reduce available stock below 0
        if (newAvailable < 0) {
            System.err.println("Cannot update book: Total quantity reduction exceeds currently available stock (some books are currently borrowed).");
            return false;
        }

        String sql = "UPDATE books SET title = ?, author = ?, isbn = ?, quantity = ?, available_quantity = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setString(3, book.getIsbn());
            pstmt.setInt(4, book.getQuantity());
            pstmt.setInt(5, newAvailable);
            pstmt.setInt(6, book.getId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating book: " + book.getTitle());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a book by ID. Refuses if there are active outstanding borrowings.
     * @param id The database ID of the book.
     * @return true if successfully deleted.
     */
    public boolean deleteBook(int id) {
        // Prevent deleting if the book is currently borrowed by any user
        String checkBorrowSql = "SELECT COUNT(*) FROM transactions WHERE book_id = ? AND status = 'BORROWED'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(checkBorrowSql)) {
            
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.err.println("Cannot delete book: This book is currently borrowed by one or more users.");
                    return false;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error verifying active borrowings for book ID: " + id);
            e.printStackTrace();
            return false;
        }

        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting book with ID: " + id);
            e.printStackTrace();
            return false;
        }
    }

    // Helper mapper
    private Book mapResultSetToBook(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("isbn"),
            rs.getInt("quantity"),
            rs.getInt("available_quantity")
        );
    }
}
