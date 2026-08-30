package com.dsaviz.algorithms.searching;

import com.dsaviz.model.ArrayStep;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BinarySearch implements SearchAlgorithm {

    @Override
    public List<ArrayStep> generateSteps(int[] arr, int target) {
        List<ArrayStep> steps = new ArrayList<>();
        int lo = 0, hi = arr.length - 1;
        while (lo <= hi) {
            int mid = lo + (hi - lo) / 2;
            Set<Integer> cmp = new HashSet<>();
            cmp.add(mid);
            steps.add(new ArrayStep(arr, cmp, null, new HashSet<>(), -1,
                    "Checking midpoint index " + mid + " (" + arr[mid] + ") in range [" + lo + ".." + hi + "]"));
            if (arr[mid] == target) {
                steps.add(new ArrayStep(arr, null, null, new HashSet<>(), mid,
                        "Found target " + target + " at index " + mid));
                return steps;
            } else if (arr[mid] < target) {
                steps.add(new ArrayStep(arr, null, null, new HashSet<>(), -1,
                        arr[mid] + " < " + target + " -> searching right half"));
                lo = mid + 1;
            } else {
                steps.add(new ArrayStep(arr, null, null, new HashSet<>(), -1,
                        arr[mid] + " > " + target + " -> searching left half"));
                hi = mid - 1;
            }
        }
        steps.add(new ArrayStep(arr, null, null, new HashSet<>(), -1,
                "Target " + target + " not found in array"));
        return steps;
    }

    @Override public String getName() { return "Binary Search"; }
    @Override public String getTimeComplexityBest() { return "O(1)"; }
    @Override public String getTimeComplexityAverage() { return "O(log n)"; }
    @Override public String getTimeComplexityWorst() { return "O(log n)"; }
    @Override public String getSpaceComplexity() { return "O(1)"; }
    @Override public boolean requiresSortedInput() { return true; }
}
