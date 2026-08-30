package com.dsaviz.algorithms.sorting;

import com.dsaviz.model.ArrayStep;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InsertionSort extends AbstractSortAlgorithm {

    @Override
    public List<ArrayStep> generateSteps(int[] input) {
        int[] arr = input.clone();
        List<ArrayStep> steps = newStepList();
        int n = arr.length;
        Set<Integer> sorted = new HashSet<>();
        if (n > 0) sorted.add(0);
        recordSorted(arr, sorted, "Index 0 trivially sorted");

        for (int i = 1; i < n; i++) {
            int key = arr[i];
            int j = i - 1;
            recordCompare(arr, i, j, sorted, "Picking key " + key + " at index " + i);
            while (j >= 0 && arr[j] > key) {
                arr[j + 1] = arr[j];
                recordSwap(arr, j, j + 1, sorted, "Shifting " + arr[j + 1] + " right");
                j--;
            }
            arr[j + 1] = key;
            sorted.add(i);
            recordSorted(arr, sorted, "Inserted key " + key + " at index " + (j + 1));
        }
        for (int i = 0; i < n; i++) sorted.add(i);
        recordSorted(arr, sorted, "Array fully sorted");
        return steps;
    }

    @Override public String getName() { return "Insertion Sort"; }
    @Override public String getTimeComplexityBest() { return "O(n)"; }
    @Override public String getTimeComplexityAverage() { return "O(n^2)"; }
    @Override public String getTimeComplexityWorst() { return "O(n^2)"; }
    @Override public String getSpaceComplexity() { return "O(1)"; }
}
