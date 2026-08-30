package com.dsaviz.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree with recursive insert / search / delete, each of which
 * records a TreeStep every time the cursor moves to a new node, so the
 * visualizer can animate the descent (and, for delete, the successor swap).
 */
public class BSTModel {

    private TreeNode root;

    public TreeNode getRoot() { return root; }

    private TreeNode snap() { return TreeNode.deepCopy(root); }

    public List<TreeStep> insert(int value) {
        List<TreeStep> steps = new ArrayList<>();
        root = insertRec(root, value, steps);
        steps.add(new TreeStep(snap(), value, true, "Inserted " + value));
        return steps;
    }

    private TreeNode insertRec(TreeNode node, int value, List<TreeStep> steps) {
        if (node == null) {
            return new TreeNode(value);
        }
        steps.add(new TreeStep(snap(), node.value, false,
                "At node " + node.value + " -- comparing with " + value));
        if (value < node.value) {
            node.left = insertRec(node.left, value, steps);
        } else if (value > node.value) {
            node.right = insertRec(node.right, value, steps);
        } else {
            steps.add(new TreeStep(snap(), node.value, false, value + " already exists -- no duplicate inserted"));
        }
        return node;
    }

    public List<TreeStep> search(int value) {
        List<TreeStep> steps = new ArrayList<>();
        TreeNode cur = root;
        while (cur != null) {
            steps.add(new TreeStep(snap(), cur.value, false,
                    "At node " + cur.value + " -- comparing with target " + value));
            if (cur.value == value) {
                steps.add(new TreeStep(snap(), cur.value, false, "Found " + value));
                return steps;
            }
            cur = value < cur.value ? cur.left : cur.right;
        }
        steps.add(new TreeStep(snap(), null, false, value + " not found -- reached a null child"));
        return steps;
    }

    public List<TreeStep> delete(int value) {
        List<TreeStep> steps = new ArrayList<>();
        root = deleteRec(root, value, steps);
        steps.add(new TreeStep(snap(), null, false, "Delete of " + value + " complete"));
        return steps;
    }

    private TreeNode deleteRec(TreeNode node, int value, List<TreeStep> steps) {
        if (node == null) {
            steps.add(new TreeStep(snap(), null, false, value + " not found -- nothing to delete"));
            return null;
        }
        steps.add(new TreeStep(snap(), node.value, false, "At node " + node.value + " -- comparing with " + value));
        if (value < node.value) {
            node.left = deleteRec(node.left, value, steps);
        } else if (value > node.value) {
            node.right = deleteRec(node.right, value, steps);
        } else {
            // Node found.
            if (node.left == null && node.right == null) {
                steps.add(new TreeStep(snap(), node.value, false, "Leaf node -- simply removed"));
                return null;
            } else if (node.left == null) {
                steps.add(new TreeStep(snap(), node.value, false, "One child (right) -- replaced by child"));
                return node.right;
            } else if (node.right == null) {
                steps.add(new TreeStep(snap(), node.value, false, "One child (left) -- replaced by child"));
                return node.left;
            } else {
                // Two children: find in-order successor (min of right subtree).
                TreeNode successor = node.right;
                while (successor.left != null) {
                    steps.add(new TreeStep(snap(), successor.value, false, "Finding in-order successor..."));
                    successor = successor.left;
                }
                steps.add(new TreeStep(snap(), successor.value, false,
                        "In-order successor is " + successor.value + " -- copying value up"));
                node.value = successor.value;
                node.right = deleteRec(node.right, successor.value, steps);
            }
        }
        return node;
    }

    /** In-order, pre-order, post-order traversal, each recording a visit step per node. */
    public List<TreeStep> traverse(String order) {
        List<TreeStep> steps = new ArrayList<>();
        switch (order) {
            case "preorder" -> preorder(root, steps);
            case "postorder" -> postorder(root, steps);
            default -> inorder(root, steps);
        }
        return steps;
    }

    private void inorder(TreeNode node, List<TreeStep> steps) {
        if (node == null) return;
        inorder(node.left, steps);
        steps.add(new TreeStep(snap(), node.value, false, "Visit " + node.value));
        inorder(node.right, steps);
    }

    private void preorder(TreeNode node, List<TreeStep> steps) {
        if (node == null) return;
        steps.add(new TreeStep(snap(), node.value, false, "Visit " + node.value));
        preorder(node.left, steps);
        preorder(node.right, steps);
    }

    private void postorder(TreeNode node, List<TreeStep> steps) {
        if (node == null) return;
        postorder(node.left, steps);
        postorder(node.right, steps);
        steps.add(new TreeStep(snap(), node.value, false, "Visit " + node.value));
    }

    public void clear() { root = null; }
}
