package com.dsaviz.model;

import java.util.List;

/**
 * One frame of a linked-list operation (insert / delete / search / traverse).
 * We snapshot the node values (in list order) plus which index is currently
 * "pointed at" by the traversal cursor, so the visualizer can redraw boxes
 * and arrows and highlight the active node.
 */
public class LinkedListStep extends Step {
    private final List<Integer> values;
    private final int highlightIndex; // -1 = none
    private final boolean isNewNode;  // true if highlightIndex was just inserted
    private final boolean isRemoved;  // true if this step shows a node about to be removed

    public LinkedListStep(List<Integer> values, int highlightIndex, boolean isNewNode,
                           boolean isRemoved, String description) {
        super(description);
        this.values = values;
        this.highlightIndex = highlightIndex;
        this.isNewNode = isNewNode;
        this.isRemoved = isRemoved;
    }

    public List<Integer> getValues() { return values; }
    public int getHighlightIndex() { return highlightIndex; }
    public boolean isNewNode() { return isNewNode; }
    public boolean isRemoved() { return isRemoved; }
}
