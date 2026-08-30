package com.dsaviz.algorithms.sorting;

import com.dsaviz.model.ArrayStep;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SelectionSort extends AbstractSortAlgorithm {

    @Override
    public List<ArrayStep> generateSteps(int[] input) {
        int[] arr = input.clone();
        List<ArrayStep> steps = newStepList();
        int n = arr.length;
        Set<Integer> sorted = new HashSet<>();

        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                recordCompare(arr, minIdx, j, sorted, "Comparing current min index " + minIdx +
                        " (" + arr[minIdx] + ") with index " + j + " (" + arr[j] + ")");
                if (arr[j] < arr[minIdx]) {
                    minIdx = j;
                }
            }
            if (minIdx != i) {
                int tmp = arr[i];
                arr[i] = arr[minIdx];
                arr[minIdx] = tmp;
                recordSwap(arr, i, minIdx, sorted, "Swapped smallest found (" + arr[i] +
                        ") into position " + i);
            }
            sorted.add(i);
            recordSorted(arr, sorted, "Index " + i + " finalized");
        }
        for (int i = 0; i < n; i++) sorted.add(i);
        recordSorted(arr, sorted, "Array fully sorted");
        return steps;
    }

    @Override public String getName() { return "Selection Sort"; }
    @Override public String getTimeComplexityBest() { return "O(n^2)"; }
    @Override public String getTimeComplexityAverage() { return "O(n^2)"; }
    @Override public String getTimeComplexityWorst() { return "O(n^2)"; }
    @Override public String getSpaceComplexity() { return "O(1)"; }
}
