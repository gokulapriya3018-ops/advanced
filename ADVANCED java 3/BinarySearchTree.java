import java.util.ArrayList;
import java.util.List;

/**
 * A robust implementation of a Binary Search Tree (BST) in Java.
 * Supports insertion, deletion, searching, in-order, pre-order,
 * and post-order traversals, and visual console rendering.
 */
public class BinarySearchTree {
    private TreeNode root;

    /**
     * Constructs an empty Binary Search Tree.
     */
    public BinarySearchTree() {
        this.root = null;
    }

    /**
     * Returns the root of the tree (for testing or external traversal inspection).
     *
     * @return The root TreeNode.
     */
    public TreeNode getRoot() {
        return root;
    }

    /* =========================================================================
       1. INSERTION
       ========================================================================= */

    /**
     * Inserts a new value into the Binary Search Tree.
     * If the value already exists, the insertion is ignored to prevent duplicates.
     *
     * @param val The value to insert.
     */
    public void insert(int val) {
        root = insertRec(root, val);
    }

    /**
     * Helper recursive method to insert a value in the BST.
     */
    private TreeNode insertRec(TreeNode current, int val) {
        // Base Case: If the tree/subtree is empty, return a new node
        if (current == null) {
            return new TreeNode(val);
        }

        // Otherwise, recur down the tree
        if (val < current.val) {
            current.left = insertRec(current.left, val);
        } else if (val > current.val) {
            current.right = insertRec(current.right, val);
        } else {
            // Duplicate value: BSTs typically do not allow duplicates.
            // We ignore it silently or could throw/log, we choose to do nothing.
            System.out.println("-> Note: Value " + val + " already exists in the BST. Skipping insertion.");
        }

        // Return the unchanged node pointer
        return current;
    }

    /* =========================================================================
       2. SEARCHING
       ========================================================================= */

    /**
     * Searches for a value in the Binary Search Tree.
     *
     * @param val The value to search for.
     * @return true if the value is found, false otherwise.
     */
    public boolean search(int val) {
        return searchRec(root, val);
    }

    /**
     * Helper recursive method to search for a value in the BST.
     */
    private boolean searchRec(TreeNode current, int val) {
        // Base Cases: root is null (not found) or val is present at root
        if (current == null) {
            return false;
        }
        if (current.val == val) {
            return true;
        }

        // Value is smaller than current's val: search in the left subtree
        if (val < current.val) {
            return searchRec(current.left, val);
        }

        // Value is greater than current's val: search in the right subtree
        return searchRec(current.right, val);
    }

    /* =========================================================================
       3. DELETION
       ========================================================================= */

    /**
     * Deletes a value from the Binary Search Tree if it exists.
     * Handles three deletion scenarios: leaf node, single-child node, and two-children node.
     *
     * @param val The value to delete.
     */
    public void delete(int val) {
        if (!search(val)) {
            System.out.println("-> Note: Value " + val + " not found in the BST. Deletion skipped.");
            return;
        }
        root = deleteRec(root, val);
    }

    /**
     * Helper recursive method to delete a value from the BST.
     */
    private TreeNode deleteRec(TreeNode current, int val) {
        // Base Case: Tree is empty
        if (current == null) {
            return null;
        }

        // Recur down the tree to find the node to delete
        if (val < current.val) {
            current.left = deleteRec(current.left, val);
        } else if (val > current.val) {
            current.right = deleteRec(current.right, val);
        } else {
            // Found the node! Handle the three cases:

            // Case 1 & 2: Node has one child or no children (leaf)
            if (current.left == null) {
                return current.right;
            } else if (current.right == null) {
                return current.left;
            }

            // Case 3: Node has two children.
            // Get the inorder successor (smallest value in the right subtree)
            current.val = minValue(current.right);

            // Delete the inorder successor from the right subtree
            current.right = deleteRec(current.right, current.val);
        }

        return current;
    }

    /**
     * Helper method to find the minimum value in a subtree.
     */
    private int minValue(TreeNode node) {
        int minv = node.val;
        while (node.left != null) {
            minv = node.left.val;
            node = node.left;
        }
        return minv;
    }

    /* =========================================================================
       4. TRAVERSALS
       ========================================================================= */

    /**
     * Performs an In-Order Traversal (Left -> Root -> Right).
     * This traversal prints the elements in sorted ascending order.
     *
     * @return List of integers in in-order sequence.
     */
    public List<Integer> inOrder() {
        List<Integer> result = new ArrayList<>();
        inOrderRec(root, result);
        return result;
    }

    private void inOrderRec(TreeNode node, List<Integer> result) {
        if (node != null) {
            inOrderRec(node.left, result);
            result.add(node.val);
            inOrderRec(node.right, result);
        }
    }

    /**
     * Performs a Pre-Order Traversal (Root -> Left -> Right).
     * Useful for creating a copy of the tree.
     *
     * @return List of integers in pre-order sequence.
     */
    public List<Integer> preOrder() {
        List<Integer> result = new ArrayList<>();
        preOrderRec(root, result);
        return result;
    }

    private void preOrderRec(TreeNode node, List<Integer> result) {
        if (node != null) {
            result.add(node.val);
            preOrderRec(node.left, result);
            preOrderRec(node.right, result);
        }
    }

    /**
     * Performs a Post-Order Traversal (Left -> Right -> Root).
     * Useful for deleting/freeing nodes or post-fix calculations.
     *
     * @return List of integers in post-order sequence.
     */
    public List<Integer> postOrder() {
        List<Integer> result = new ArrayList<>();
        postOrderRec(root, result);
        return result;
    }

    private void postOrderRec(TreeNode node, List<Integer> result) {
        if (node != null) {
            postOrderRec(node.left, result);
            postOrderRec(node.right, result);
            result.add(node.val);
        }
    }

    /* =========================================================================
       5. PREMIUM VISUAL TREE PRINTER
       ========================================================================= */

    /**
     * Prints the Binary Search Tree visually to the console.
     * Shows hierarchical parent-child connections in a vertical/sideways layout.
     */
    public void prettyPrint() {
        if (root == null) {
            System.out.println("  (Tree is Empty)");
            return;
        }
        System.out.println("  Visual Tree Structure:");
        prettyPrintRec(root, "", true);
    }

    private void prettyPrintRec(TreeNode node, String prefix, boolean isLeft) {
        if (node == null) {
            return;
        }

        // Print right subtree first with appropriate connector padding
        if (node.right != null) {
            prettyPrintRec(node.right, prefix + (isLeft ? "|   " : "    "), false);
        }

        // Print the current node
        System.out.print(prefix);
        if (node == root) {
            System.out.println("---[" + node.val + "] (Root)");
        } else {
            System.out.println((isLeft ? "\\--" : "/--") + "-[" + node.val + "]");
        }

        // Print left subtree
        if (node.left != null) {
            prettyPrintRec(node.left, prefix + (isLeft ? "    " : "|   "), true);
        }
    }
}
