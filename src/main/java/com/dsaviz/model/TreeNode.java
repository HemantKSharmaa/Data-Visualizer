package com.dsaviz.model;

public class TreeNode {
    public int value;
    public TreeNode left;
    public TreeNode right;

    public TreeNode(int value) {
        this.value = value;
    }

    /** Deep copy so each recorded TreeStep is an independent snapshot in time. */
    public static TreeNode deepCopy(TreeNode node) {
        if (node == null) return null;
        TreeNode copy = new TreeNode(node.value);
        copy.left = deepCopy(node.left);
        copy.right = deepCopy(node.right);
        return copy;
    }
}
