import dao.BookDAO;
import dao.UserDAO;
import dao.TransactionDAO;
import model.Book;
import model.User;
import model.Transaction;

import java.util.List;
import java.util.Scanner;

/**
 * Main application console driver for the Library Management System.
 */
public class LibraryApp {
    private static final BookDAO bookDAO = new BookDAO();
    private static final UserDAO userDAO = new UserDAO();
    private static final TransactionDAO transactionDAO = new TransactionDAO();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=================================================");
        System.out.println("   INITIALIZING LIBRARY MANAGEMENT SYSTEM...     ");
        System.out.println("=================================================");
        
        // This triggers static block in DatabaseConnection to setup tables
        try {
            Class.forName("util.DatabaseConnection");
        } catch (ClassNotFoundException e) {
            System.err.println("Fatal: Could not initialize database utilities.");
            System.exit(1);
        }

        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    handleBookMenu();
                    break;
                case 2:
                    handleUserMenu();
                    break;
                case 3:
                    handleBorrowBook();
                    break;
                case 4:
                    handleReturnBook();
                    break;
                case 5:
                    handleViewTransactions();
                    break;
                case 6:
                    running = false;
                    System.out.println("\nThank you for using the Library Management System! Goodbye.");
                    break;
                default:
                    printError("Invalid choice! Please select between 1 and 6.");
            }
        }
        scanner.close();
    }

    // ==========================================
    // MENUS
    // ==========================================

    private static void printMainMenu() {
        System.out.println("\n=================================================");
        System.out.println("      📚  LIBRARY MANAGEMENT SYSTEM  📚         ");
        System.out.println("=================================================");
        System.out.println("1. Book Management (CRUD)");
        System.out.println("2. User Management (CRUD)");
        System.out.println("3. Borrow a Book 📤");
        System.out.println("4. Return a Book 📥");
        System.out.println("5. View Transaction History 📋");
        System.out.println("6. Exit ❌");
        System.out.println("=================================================");
    }

    private static void handleBookMenu() {
        boolean inBookMenu = true;
        while (inBookMenu) {
            System.out.println("\n-------------------------------------------------");
            System.out.println("          📖  BOOK MANAGEMENT MENU  📖           ");
            System.out.println("-------------------------------------------------");
            System.out.println("1. Add/Stock Book");
            System.out.println("2. List All Books");
            System.out.println("3. Search Books");
            System.out.println("4. Update Book Details");
            System.out.println("5. Delete Book");
            System.out.println("6. Back to Main Menu");
            System.out.println("-------------------------------------------------");
            
            int choice = readIntInput("Select an option: ");
            switch (choice) {
                case 1:
                    addBookFlow();
                    break;
                case 2:
                    listBooksFlow();
                    break;
                case 3:
                    searchBooksFlow();
                    break;
                case 4:
                    updateBookFlow();
                    break;
                case 5:
                    deleteBookFlow();
                    break;
                case 6:
                    inBookMenu = false;
                    break;
                default:
                    printError("Invalid choice! Select between 1 and 6.");
            }
        }
    }

    private static void handleUserMenu() {
        boolean inUserMenu = true;
        while (inUserMenu) {
            System.out.println("\n-------------------------------------------------");
            System.out.println("          👤  USER MANAGEMENT MENU  👤           ");
            System.out.println("-------------------------------------------------");
            System.out.println("1. Add / Register User");
            System.out.println("2. List All Registered Users");
            System.out.println("3. Update User Information");
            System.out.println("4. Unregister / Delete User");
            System.out.println("5. Back to Main Menu");
            System.out.println("-------------------------------------------------");

            int choice = readIntInput("Select an option: ");
            switch (choice) {
                case 1:
                    addUserFlow();
                    break;
                case 2:
                    listUsersFlow();
                    break;
                case 3:
                    updateUserFlow();
                    break;
                case 4:
                    deleteUserFlow();
                    break;
                case 5:
                    inUserMenu = false;
                    break;
                default:
                    printError("Invalid choice! Select between 1 and 5.");
            }
        }
    }

    // ==========================================
    // BOOK OPERATIONS
    // ==========================================

    private static void addBookFlow() {
        System.out.println("\n--- [ Add New / Restock Book ] ---");
        String title = readStringInput("Enter Book Title: ");
        String author = readStringInput("Enter Author Name: ");
        String isbn = readStringInput("Enter Unique ISBN: ");
        int quantity = readIntInput("Enter Quantity to Add: ");

        if (title.isEmpty() || author.isEmpty() || isbn.isEmpty()) {
            printError("All fields (Title, Author, ISBN) are required!");
            return;
        }
        if (quantity <= 0) {
            printError("Quantity must be at least 1.");
            return;
        }

        Book book = new Book(title, author, isbn, quantity);
        boolean success = bookDAO.addBook(book);
        if (success) {
            printSuccess("Book stock successfully processed!");
        } else {
            printError("Failed to add or update book stock.");
        }
    }

    private static void listBooksFlow() {
        System.out.println("\n--- [ All Books in Library ] ---");
        List<Book> books = bookDAO.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("No books cataloged in the library yet.");
        } else {
            for (Book b : books) {
                System.out.println(b);
            }
        }
    }

    private static void searchBooksFlow() {
        System.out.println("\n--- [ Search Library Catalog ] ---");
        String keyword = readStringInput("Enter search keyword (Title, Author, or ISBN): ");
        if (keyword.isEmpty()) {
            printError("Keyword cannot be empty.");
            return;
        }

        List<Book> results = bookDAO.searchBooks(keyword);
        if (results.isEmpty()) {
            System.out.println("No books match the keyword: " + keyword);
        } else {
            System.out.println("Matches found: " + results.size());
            for (Book b : results) {
                System.out.println(b);
            }
        }
    }

    private static void updateBookFlow() {
        System.out.println("\n--- [ Update Catalog Book Details ] ---");
        int id = readIntInput("Enter Book Database ID to modify: ");
        Book existing = bookDAO.getBookById(id);
        if (existing == null) {
            printError("Book with ID " + id + " not found.");
            return;
        }

        System.out.println("Current details: " + existing);
        String title = readStringInput("Enter New Title (leave empty to keep current): ");
        String author = readStringInput("Enter New Author (leave empty to keep current): ");
        String isbn = readStringInput("Enter New ISBN (leave empty to keep current): ");
        
        System.out.println("Current Quantity: " + existing.getQuantity());
        String quantityStr = readStringInput("Enter New Total Quantity (leave empty to keep current): ");

        if (!title.isEmpty()) existing.setTitle(title);
        if (!author.isEmpty()) existing.setAuthor(author);
        if (!isbn.isEmpty()) existing.setIsbn(isbn);
        
        if (!quantityStr.isEmpty()) {
            try {
                int newQty = Integer.parseInt(quantityStr.trim());
                if (newQty < 0) {
                    printError("Quantity cannot be negative!");
                    return;
                }
                existing.setQuantity(newQty);
            } catch (NumberFormatException e) {
                printError("Invalid quantity number format. Details not updated.");
                return;
            }
        }

        boolean success = bookDAO.updateBook(existing);
        if (success) {
            printSuccess("Book updated successfully!");
        } else {
            printError("Failed to update book. (Check if stock reduction below current outstanding borrows was attempted)");
        }
    }

    private static void deleteBookFlow() {
        System.out.println("\n--- [ Delete Book from Catalog ] ---");
        int id = readIntInput("Enter Book Database ID to delete: ");
        
        Book book = bookDAO.getBookById(id);
        if (book == null) {
            printError("Book with ID " + id + " does not exist.");
            return;
        }

        System.out.println("Are you sure you want to permanently delete: '" + book.getTitle() + "'? (Y/N)");
        String confirm = readStringInput("> ");
        if (confirm.equalsIgnoreCase("y")) {
            boolean success = bookDAO.deleteBook(id);
            if (success) {
                printSuccess("Book was deleted from catalog successfully!");
            } else {
                printError("Failed to delete book. (It may be currently borrowed)");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ==========================================
    // USER OPERATIONS
    // ==========================================

    private static void addUserFlow() {
        System.out.println("\n--- [ Register New User ] ---");
        String name = readStringInput("Enter User Full Name: ");
        String email = readStringInput("Enter Email Address: ");

        if (name.isEmpty() || email.isEmpty()) {
            printError("Both Name and Email are required!");
            return;
        }

        User user = new User(name, email);
        boolean success = userDAO.addUser(user);
        if (success) {
            printSuccess("User " + name + " successfully registered with ID: " + user.getId());
        } else {
            printError("Failed to register user.");
        }
    }

    private static void listUsersFlow() {
        System.out.println("\n--- [ Registered Library Users ] ---");
        List<User> users = userDAO.getAllUsers();
        if (users.isEmpty()) {
            System.out.println("No registered users found.");
        } else {
            for (User u : users) {
                System.out.println(u);
            }
        }
    }

    private static void updateUserFlow() {
        System.out.println("\n--- [ Update User Profiles ] ---");
        int id = readIntInput("Enter User ID to modify: ");
        User existing = userDAO.getUserById(id);
        if (existing == null) {
            printError("User with ID " + id + " not found.");
            return;
        }

        System.out.println("Current Profile: " + existing);
        String name = readStringInput("Enter New Name (leave empty to keep current): ");
        String email = readStringInput("Enter New Email (leave empty to keep current): ");

        if (!name.isEmpty()) existing.setName(name);
        if (!email.isEmpty()) existing.setEmail(email);

        boolean success = userDAO.updateUser(existing);
        if (success) {
            printSuccess("User profile updated successfully!");
        } else {
            printError("Failed to update user. Email might be already in use.");
        }
    }

    private static void deleteUserFlow() {
        System.out.println("\n--- [ Unregister / Delete User ] ---");
        int id = readIntInput("Enter User ID to delete: ");

        User user = userDAO.getUserById(id);
        if (user == null) {
            printError("User with ID " + id + " not found.");
            return;
        }

        System.out.println("Are you sure you want to permanently delete user: " + user.getName() + "? (Y/N)");
        String confirm = readStringInput("> ");
        if (confirm.equalsIgnoreCase("y")) {
            boolean success = userDAO.deleteUser(id);
            if (success) {
                printSuccess("User successfully unregistered!");
            } else {
                printError("Failed to delete user. (User may have outstanding borrowed books that must be returned)");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ==========================================
    // BORROW / RETURN FLOWS
    // ==========================================

    private static void handleBorrowBook() {
        System.out.println("\n=================================================");
        System.out.println("               📤  BORROW A BOOK                 ");
        System.out.println("=================================================");
        int userId = readIntInput("Enter User ID: ");
        int bookId = readIntInput("Enter Book ID to Borrow: ");

        boolean success = transactionDAO.borrowBook(bookId, userId);
        if (success) {
            printSuccess("Transaction Successful! Book checked out successfully.");
        } else {
            printError("Transaction Aborted! Double check inputs and stock availability.");
        }
    }

    private static void handleReturnBook() {
        System.out.println("\n=================================================");
        System.out.println("               📥  RETURN A BOOK                 ");
        System.out.println("=================================================");
        int userId = readIntInput("Enter User ID: ");
        int bookId = readIntInput("Enter Book ID to Return: ");

        boolean success = transactionDAO.returnBook(bookId, userId);
        if (success) {
            printSuccess("Transaction Successful! Book checked back in successfully.");
        } else {
            printError("Transaction Aborted! Verify user actually holds an active borrow for this book.");
        }
    }

    private static void handleViewTransactions() {
        System.out.println("\n=================================================");
        System.out.println("          📋  LIBRARY TRANSACTION LOGS          ");
        System.out.println("=================================================");
        List<Transaction> transactions = transactionDAO.getAllTransactions();
        if (transactions.isEmpty()) {
            System.out.println("No transactional logs recorded in system database.");
        } else {
            for (Transaction tx : transactions) {
                System.out.println(tx);
                System.out.println("-------------------------------------------------");
            }
        }
    }

    // ==========================================
    // INPUT READING & VALIDATION UTILS
    // ==========================================

    private static int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                printError("Invalid input! Please enter a valid integer.");
            }
        }
    }

    private static String readStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    // Formatting helpers
    private static void printSuccess(String message) {
        System.out.println("\n✅ SUCCESS: " + message);
    }

    private static void printError(String message) {
        System.out.println("\n❌ ERROR: " + message);
    }
}
