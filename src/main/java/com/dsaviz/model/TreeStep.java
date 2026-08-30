package com.dsaviz.model;

/**
 * One frame of a BST operation. We snapshot the whole tree (as a TreeNode
 * root, immutable-in-spirit clone) plus which value is currently highlighted
 * (the node the algorithm is "at" right now).
 */
public class TreeStep extends Step {
    private final TreeNode rootSnapshot; // deep copy of the tree at this instant
    private final Integer highlightValue; // null = none
    private final boolean isNewNode;

    public TreeStep(TreeNode rootSnapshot, Integer highlightValue, boolean isNewNode, String description) {
        super(description);
        this.rootSnapshot = rootSnapshot;
        this.highlightValue = highlightValue;
        this.isNewNode = isNewNode;
    }

    public TreeNode getRootSnapshot() { return rootSnapshot; }
    public Integer getHighlightValue() { return highlightValue; }
    public boolean isNewNode() { return isNewNode; }
}
