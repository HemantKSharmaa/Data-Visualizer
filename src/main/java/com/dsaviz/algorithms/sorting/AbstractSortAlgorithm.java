package com.dsaviz.algorithms.sorting;

import com.dsaviz.model.ArrayStep;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Template Method pattern: common bookkeeping (the growing list of steps,
 * and small helpers to record a "compare" / "swap" / "sorted" frame) lives
 * here once; concrete subclasses (BubbleSort, MergeSort, ...) only implement
 * the actual ordering logic and call these helpers as they go.
 */
public abstract class AbstractSortAlgorithm implements SortAlgorithm {

    protected List<ArrayStep> steps;

    protected void recordCompare(int[] arr, int i, int j, Set<Integer> sortedSoFar, String desc) {
        Set<Integer> compared = new HashSet<>();
        compared.add(i);
        compared.add(j);
        steps.add(new ArrayStep(arr, compared, null, sortedSoFar, -1, desc));
    }

    protected void recordSwap(int[] arr, int i, int j, Set<Integer> sortedSoFar, String desc) {
        Set<Integer> swapped = new HashSet<>();
        swapped.add(i);
        swapped.add(j);
        steps.add(new ArrayStep(arr, null, swapped, sortedSoFar, -1, desc));
    }

    protected void recordSorted(int[] arr, Set<Integer> sortedSoFar, String desc) {
        steps.add(new ArrayStep(arr, null, null, sortedSoFar, -1, desc));
    }

    protected void recordPlain(int[] arr, Set<Integer> sortedSoFar, String desc) {
        steps.add(new ArrayStep(arr, null, null, sortedSoFar, -1, desc));
    }

    protected List<ArrayStep> newStepList() {
        this.steps = new ArrayList<>();
        return steps;
    }
}
