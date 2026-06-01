/**
 * Represents a single node in a Binary Search Tree (BST).
 * Each node stores an integer value (key) and pointers to its left and right children.
 */
public class TreeNode {
    public int val;
    public TreeNode left;
    public TreeNode right;

    /**
     * Constructs a new TreeNode with the specified value.
     * Left and right child pointers are initialized to null.
     *
     * @param val The integer value to be stored in this node.
     */
    public TreeNode(int val) {
        this.val = val;
        this.left = null;
        this.right = null;
    }

    @Override
    public String toString() {
        return String.valueOf(val);
    }
}
