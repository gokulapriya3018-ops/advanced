import java.util.List;
import java.util.Scanner;

/**
 * A highly interactive, educational console-based application to demonstrate
 * Binary Search Tree (BST) operations including insertion, searching, deletion,
 * traversals, and premium visual representation.
 */
public class BSTDemo {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printHeader();

        // 1. Start with the automated educational walkthrough
        runAutomatedWalkthrough();

        // 2. Ask the user if they want to enter the interactive workspace
        System.out.print("\n>>> Would you like to enter Interactive Mode to experiment with custom values? (y/n): ");
        String response = scanner.nextLine().trim().toLowerCase();

        if (response.startsWith("y")) {
            runInteractiveMode(scanner);
        } else {
            System.out.println("\n========================================================");
            System.out.println("   Thank you for exploring the Binary Search Tree!   ");
            System.out.println("========================================================\n");
        }
        scanner.close();
    }

    private static void printHeader() {
        System.out.println("========================================================");
        System.out.println("   [+] VISUAL BINARY SEARCH TREE (BST) DEMONSTRATOR     ");
        System.out.println("========================================================");
        System.out.println("This program showcases standard BST operations:\n"
                         + "  * Node Insertion & Deletion (handling all 3 cases)\n"
                         + "  * Traversals (In-Order, Pre-Order, Post-Order)\n"
                         + "  * Key Search\n"
                         + "  * Real-Time Horizontal Visual Tree Formatting\n");
    }

    /**
     * Executes a step-by-step educational walkthrough showing insertions,
     * traversals, search queries, and deletion of all three edge cases.
     */
    private static void runAutomatedWalkthrough() {
        System.out.println("========================================================");
        System.out.println("        PHASE 1: AUTOMATED EDUCATIONAL WALKTHROUGH      ");
        System.out.println("========================================================\n");

        BinarySearchTree bst = new BinarySearchTree();

        // --- Step 1: Insertion ---
        System.out.println("--- STEP 1: Building a Balanced-looking BST ---");
        int[] keysToInsert = {50, 30, 70, 20, 40, 60, 80};
        System.out.print("Inserting values: ");
        for (int key : keysToInsert) {
            System.out.print(key + " ");
            bst.insert(key);
        }
        System.out.println("\n");
        bst.prettyPrint();
        System.out.println();

        // --- Step 2: Traversals ---
        System.out.println("--- STEP 2: Performing Standard Traversals ---");
        
        List<Integer> inOrderList = bst.inOrder();
        System.out.println("  1. In-Order (Left -> Root -> Right)  [Sorted Output]:");
        System.out.println("     --> " + inOrderList);
        System.out.println("     *Note: Notice how this always prints keys in ascending sorted order.*");

        List<Integer> preOrderList = bst.preOrder();
        System.out.println("  2. Pre-Order (Root -> Left -> Right) [Structure-preserving]:");
        System.out.println("     --> " + preOrderList);

        List<Integer> postOrderList = bst.postOrder();
        System.out.println("  3. Post-Order (Left -> Right -> Root) [Bottom-Up deletion sequence]:");
        System.out.println("     --> " + postOrderList);
        System.out.println();

        // --- Step 3: Searching ---
        System.out.println("--- STEP 3: Searching Nodes ---");
        int searchKey1 = 40;
        int searchKey2 = 99;
        System.out.println("  * Searching for existing key " + searchKey1 + ": " + (bst.search(searchKey1) ? "[FOUND]" : "[NOT FOUND]"));
        System.out.println("  * Searching for non-existing key " + searchKey2 + ": " + (bst.search(searchKey2) ? "[FOUND]" : "[NOT FOUND]"));
        System.out.println();

        // --- Step 4: Deletion (All 3 cases) ---
        System.out.println("--- STEP 4: Demonstrating Deletion Edge Cases ---");

        // Case 1: Leaf Node Deletion
        System.out.println("[Case 1] Deleting leaf node: 20 (no children)");
        bst.delete(20);
        bst.prettyPrint();
        System.out.println();

        // Case 2: One Child Node Deletion
        System.out.println("[Case 2] Deleting single-child node: 30");
        System.out.println("         (30's only remaining child is 40, which should take its place)");
        bst.delete(30);
        bst.prettyPrint();
        System.out.println();

        // Case 3: Two Children Node Deletion
        System.out.println("[Case 3] Deleting root/two-children node: 50");
        System.out.println("         (50's inorder successor '60' should replace it)");
        bst.delete(50);
        bst.prettyPrint();
        System.out.println();

        System.out.println("Walkthrough completed successfully!");
    }

    /**
     * Interactive command loop allowing custom key modifications.
     */
    private static void runInteractiveMode(Scanner scanner) {
        BinarySearchTree customBst = new BinarySearchTree();
        boolean running = true;

        System.out.println("\n========================================================");
        System.out.println("        PHASE 2: INTERACTIVE BST WORKSPACE             ");
        System.out.println("========================================================");
        System.out.println("Construct your own tree, visualize structures, and run operations.");

        while (running) {
            printMenu();
            System.out.print("Enter choice (1-8): ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": // Insert
                    System.out.print("Enter integer value to insert: ");
                    Integer insertVal = readInteger(scanner);
                    if (insertVal != null) {
                        customBst.insert(insertVal);
                        System.out.println("[SUCCESS] Inserted " + insertVal);
                    }
                    break;

                case "2": // Delete
                    System.out.print("Enter integer value to delete: ");
                    Integer deleteVal = readInteger(scanner);
                    if (deleteVal != null) {
                        customBst.delete(deleteVal);
                        System.out.println("[SUCCESS] Deletion processed.");
                    }
                    break;

                case "3": // Search
                    System.out.print("Enter integer value to search: ");
                    Integer searchVal = readInteger(scanner);
                    if (searchVal != null) {
                        boolean found = customBst.search(searchVal);
                        if (found) {
                            System.out.println("[FOUND] Key " + searchVal + " is PRESENT in the tree.");
                        } else {
                            System.out.println("[NOT FOUND] Key " + searchVal + " is NOT present in the tree.");
                        }
                    }
                    break;

                case "4": // Display traversals
                    System.out.println("\n--- Traversals ---");
                    System.out.println("  In-Order  : " + customBst.inOrder());
                    System.out.println("  Pre-Order : " + customBst.preOrder());
                    System.out.println("  Post-Order: " + customBst.postOrder());
                    break;

                case "5": // Visual Tree structure
                    System.out.println();
                    customBst.prettyPrint();
                    break;

                case "6": // Prepopulate standard tree
                    System.out.println("Populating tree with: 100, 50, 150, 25, 75, 125, 175");
                    int[] preset = {100, 50, 150, 25, 75, 125, 175};
                    for (int k : preset) {
                        customBst.insert(k);
                    }
                    System.out.println("[SUCCESS] Prepopulation done!");
                    customBst.prettyPrint();
                    break;

                case "7": // Clear Tree
                    customBst = new BinarySearchTree();
                    System.out.println("[CLEARED] Tree cleared.");
                    break;

                case "8": // Exit
                    running = false;
                    System.out.println("\n========================================================");
                    System.out.println("   Thank you for exploring the Binary Search Tree!   ");
                    System.out.println("========================================================\n");
                    break;

                default:
                    System.out.println("[WARNING] Invalid choice. Please enter a number between 1 and 8.");
                    break;
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--------------------------------------------------------");
        System.out.println("  MAIN MENU:");
        System.out.println("  1. Insert a Value");
        System.out.println("  2. Delete a Value");
        System.out.println("  3. Search for a Value");
        System.out.println("  4. View All Traversals (In/Pre/Post-Order)");
        System.out.println("  5. Display Visual Tree Structure");
        System.out.println("  6. Pre-populate with Preset Values (Balanced Tree)");
        System.out.println("  7. Clear Tree (Reset Empty)");
        System.out.println("  8. Exit Program");
        System.out.println("--------------------------------------------------------");
    }

    /**
     * Safely reads an integer from scanner, avoiding program crashes.
     */
    private static Integer readInteger(Scanner scanner) {
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("[INPUT ERROR] '" + input + "' is not a valid integer. Please enter numeric digits only.");
            return null;
        }
    }
}
