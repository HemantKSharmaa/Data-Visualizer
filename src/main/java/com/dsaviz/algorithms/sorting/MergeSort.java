package com.dsaviz.algorithms.sorting;

import com.dsaviz.model.ArrayStep;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MergeSort extends AbstractSortAlgorithm {

    private int[] working;

    @Override
    public List<ArrayStep> generateSteps(int[] input) {
        working = input.clone();
        List<ArrayStep> steps = newStepList();
        recordPlain(working, new HashSet<>(), "Starting merge sort (divide and conquer)");
        mergeSort(0, working.length - 1);
        Set<Integer> all = new HashSet<>();
        for (int i = 0; i < working.length; i++) all.add(i);
        recordSorted(working, all, "Array fully sorted");
        return steps;
    }

    private void mergeSort(int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        recordPlain(working, new HashSet<>(), "Dividing range [" + lo + ".." + hi + "] at mid " + mid);
        mergeSort(lo, mid);
        mergeSort(mid + 1, hi);
        merge(lo, mid, hi);
    }

    private void merge(int lo, int mid, int hi) {
        int[] left = new int[mid - lo + 1];
        int[] right = new int[hi - mid];
        System.arraycopy(working, lo, left, 0, left.length);
        System.arraycopy(working, mid + 1, right, 0, right.length);

        int i = 0, j = 0, k = lo;
        while (i < left.length && j < right.length) {
            Set<Integer> cmp = new HashSet<>();
            cmp.add(lo + i);
            cmp.add(mid + 1 + j);
            steps.add(new ArrayStep(working, cmp, null, new HashSet<>(), -1,
                    "Comparing " + left[i] + " and " + right[j] + " during merge"));
            if (left[i] <= right[j]) {
                working[k] = left[i++];
            } else {
                working[k] = right[j++];
            }
            Set<Integer> sw = new HashSet<>();
            sw.add(k);
            steps.add(new ArrayStep(working, null, sw, new HashSet<>(), -1,
                    "Placed " + working[k] + " at index " + k));
            k++;
        }
        while (i < left.length) {
            working[k] = left[i++];
            Set<Integer> sw = new HashSet<>();
            sw.add(k);
            steps.add(new ArrayStep(working, null, sw, new HashSet<>(), -1,
                    "Copied remaining left value " + working[k]));
            k++;
        }
        while (j < right.length) {
            working[k] = right[j++];
            Set<Integer> sw = new HashSet<>();
            sw.add(k);
            steps.add(new ArrayStep(working, null, sw, new HashSet<>(), -1,
                    "Copied remaining right value " + working[k]));
            k++;
        }
        recordPlain(working, new HashSet<>(), "Merged range [" + lo + ".." + hi + "]");
    }

    @Override public String getName() { return "Merge Sort"; }
    @Override public String getTimeComplexityBest() { return "O(n log n)"; }
    @Override public String getTimeComplexityAverage() { return "O(n log n)"; }
    @Override public String getTimeComplexityWorst() { return "O(n log n)"; }
    @Override public String getSpaceComplexity() { return "O(n)"; }
}
