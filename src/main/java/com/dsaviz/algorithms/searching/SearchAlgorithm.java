package com.dsaviz.algorithms.searching;

import com.dsaviz.model.ArrayStep;
import java.util.List;

public interface SearchAlgorithm {
    List<ArrayStep> generateSteps(int[] arr, int target);
    String getName();
    String getTimeComplexityBest();
    String getTimeComplexityAverage();
    String getTimeComplexityWorst();
    String getSpaceComplexity();
    /** Whether this algorithm requires the array to be pre-sorted. */
    boolean requiresSortedInput();
}
