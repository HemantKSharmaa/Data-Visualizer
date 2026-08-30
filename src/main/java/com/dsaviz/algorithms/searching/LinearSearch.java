package com.dsaviz.algorithms.searching;

import com.dsaviz.model.ArrayStep;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LinearSearch implements SearchAlgorithm {

    @Override
    public List<ArrayStep> generateSteps(int[] arr, int target) {
        List<ArrayStep> steps = new ArrayList<>();
        for (int i = 0; i < arr.length; i++) {
            Set<Integer> cmp = new HashSet<>();
            cmp.add(i);
            steps.add(new ArrayStep(arr, cmp, null, new HashSet<>(), -1,
                    "Checking index " + i + " (" + arr[i] + ") against target " + target));
            if (arr[i] == target) {
                steps.add(new ArrayStep(arr, null, null, new HashSet<>(), i,
                        "Found target " + target + " at index " + i));
                return steps;
            }
        }
        steps.add(new ArrayStep(arr, null, null, new HashSet<>(), -1,
                "Target " + target + " not found in array"));
        return steps;
    }

    @Override public String getName() { return "Linear Search"; }
    @Override public String getTimeComplexityBest() { return "O(1)"; }
    @Override public String getTimeComplexityAverage() { return "O(n)"; }
    @Override public String getTimeComplexityWorst() { return "O(n)"; }
    @Override public String getSpaceComplexity() { return "O(1)"; }
    @Override public boolean requiresSortedInput() { return false; }
}
