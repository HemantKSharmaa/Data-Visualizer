package com.dsaviz.model;

import java.util.Collections;
import java.util.Set;

/**
 * One frame of an array-based algorithm (sorting or searching).
 * Holds a full snapshot of the array at this point in time plus which
 * indices should be highlighted and in what "role" (compare / swap / sorted
 * / found), so the ArrayVisualizer can color bars accordingly.
 */
public class ArrayStep extends Step {

    public enum Role { COMPARE, SWAP, SORTED, PIVOT, FOUND, NONE }

    private final int[] snapshot;
    private final Set<Integer> compared;
    private final Set<Integer> swapped;
    private final Set<Integer> sortedIndices;
    private final int foundIndex; // -1 if not applicable

    public ArrayStep(int[] snapshot, Set<Integer> compared, Set<Integer> swapped,
                      Set<Integer> sortedIndices, int foundIndex, String description) {
        super(description);
        this.snapshot = snapshot.clone();
        this.compared = compared == null ? Collections.emptySet() : compared;
        this.swapped = swapped == null ? Collections.emptySet() : swapped;
        this.sortedIndices = sortedIndices == null ? Collections.emptySet() : sortedIndices;
        this.foundIndex = foundIndex;
    }

    public int[] getSnapshot() { return snapshot; }
    public Set<Integer> getCompared() { return compared; }
    public Set<Integer> getSwapped() { return swapped; }
    public Set<Integer> getSortedIndices() { return sortedIndices; }
    public int getFoundIndex() { return foundIndex; }
}
