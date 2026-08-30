package com.dsaviz.algorithms.sorting;

import com.dsaviz.model.ArrayStep;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BubbleSort extends AbstractSortAlgorithm {

    @Override
    public List<ArrayStep> generateSteps(int[] input) {
        int[] arr = input.clone();
        List<ArrayStep> steps = newStepList();
        int n = arr.length;
        Set<Integer> sorted = new HashSet<>();

        for (int i = 0; i < n - 1; i++) {
            boolean swappedAny = false;
            for (int j = 0; j < n - 1 - i; j++) {
                recordCompare(arr, j, j + 1, sorted, "Comparing index " + j + " (" + arr[j] +
                        ") and index " + (j + 1) + " (" + arr[j + 1] + ")");
                if (arr[j] > arr[j + 1]) {
                    int tmp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = tmp;
                    swappedAny = true;
                    recordSwap(arr, j, j + 1, sorted, "Swapped -> " + arr[j] + " and " + arr[j + 1]);
                }
            }
            sorted.add(n - 1 - i);
            recordSorted(arr, sorted, "Largest of remaining unsorted bubbled to index " + (n - 1 - i));
            if (!swappedAny) break; // already sorted, early exit
        }
        for (int i = 0; i < n; i++) sorted.add(i);
        recordSorted(arr, sorted, "Array fully sorted");
        return steps;
    }

    @Override public String getName() { return "Bubble Sort"; }
    @Override public String getTimeComplexityBest() { return "O(n)"; }
    @Override public String getTimeComplexityAverage() { return "O(n^2)"; }
    @Override public String getTimeComplexityWorst() { return "O(n^2)"; }
    @Override public String getSpaceComplexity() { return "O(1)"; }
}
