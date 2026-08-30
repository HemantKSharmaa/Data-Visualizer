package com.dsaviz.algorithms.sorting;

import com.dsaviz.model.ArrayStep;
import java.util.List;

/**
 * Strategy interface (GoF Strategy pattern). Every sorting algorithm is a
 * self-contained strategy that, given an input array, returns the ordered
 * list of ArrayStep frames describing its execution. This lets the UI treat
 * every algorithm identically -- pick a SortAlgorithm implementation, call
 * generateSteps(), hand the result to the visualizer.
 */
public interface SortAlgorithm {

    /** Runs the algorithm on a copy of arr and records every step. */
    List<ArrayStep> generateSteps(int[] arr);

    String getName();

    /** Big-O time complexity, worst case, shown in the complexity panel. */
    String getTimeComplexityBest();
    String getTimeComplexityAverage();
    String getTimeComplexityWorst();
    String getSpaceComplexity();
}
