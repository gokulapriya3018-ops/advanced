package model;

import java.sql.Timestamp;

/**
 * Model class representing a borrowing/returning transaction.
 */
public class Transaction {
    private int id;
    private int bookId;
    private int userId;
    private Timestamp borrowDate;
    private Timestamp returnDate;
    private String status;

    // Optional field join attributes for cleaner console display
    private String bookTitle;
    private String userName;

    // Constructors
    public Transaction() {}

    public Transaction(int bookId, int userId) {
        this.bookId = bookId;
        this.userId = userId;
        this.status = "BORROWED";
    }

    public Transaction(int id, int bookId, int userId, Timestamp borrowDate, Timestamp returnDate, String status) {
        this.id = id;
        this.bookId = bookId;
        this.userId = userId;
        this.borrowDate = borrowDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Timestamp getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(Timestamp borrowDate) {
        this.borrowDate = borrowDate;
    }

    public Timestamp getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(Timestamp returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    @Override
    public String toString() {
        String bookStr = bookTitle != null ? bookTitle : String.valueOf(bookId);
        String userStr = userName != null ? userName : String.valueOf(userId);
        
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("TX ID: %d | User: %s | Book: '%s' | Status: %s\n", id, userStr, bookStr, status));
        sb.append(String.format("   Borrowed: %s", borrowDate));
        if (returnDate != null) {
            sb.append(String.format(" | Returned: %s", returnDate));
        }
        return sb.toString();
    }
}
