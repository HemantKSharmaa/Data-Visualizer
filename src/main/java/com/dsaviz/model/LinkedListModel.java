package com.dsaviz.model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * A simple singly linked list wrapper. Holds the real state (so the app is
 * fully functional, not just an animation of fake data) and every mutating
 * operation returns the list of animation frames that occurred while
 * performing it. Uses java.util.LinkedList internally for correctness, but
 * the point of the tool is teaching pointer-chasing behavior, so each
 * operation is implemented step-by-step rather than calling library
 * shortcuts like remove(index) directly.
 */
public class LinkedListModel {

    private final LinkedList<Integer> data = new LinkedList<>();

    public List<Integer> snapshot() {
        return new ArrayList<>(data);
    }

    public List<LinkedListStep> insertAtEnd(int value) {
        List<LinkedListStep> steps = new ArrayList<>();
        for (int i = 0; i < data.size(); i++) {
            steps.add(new LinkedListStep(snapshot(), i, false, false,
                    "Traversing to find the end (node " + i + ")"));
        }
        data.addLast(value);
        steps.add(new LinkedListStep(snapshot(), data.size() - 1, true, false,
                "Inserted " + value + " at the tail"));
        return steps;
    }

    public List<LinkedListStep> insertAtHead(int value) {
        List<LinkedListStep> steps = new ArrayList<>();
        data.addFirst(value);
        steps.add(new LinkedListStep(snapshot(), 0, true, false,
                "Inserted " + value + " at the head; new node's next -> old head"));
        return steps;
    }

    public List<LinkedListStep> search(int value) {
        List<LinkedListStep> steps = new ArrayList<>();
        int idx = 0;
        for (int v : data) {
            steps.add(new LinkedListStep(snapshot(), idx, false, false,
                    "Visiting node " + idx + " (value " + v + ")"));
            if (v == value) {
                steps.add(new LinkedListStep(snapshot(), idx, false, false,
                        "Found " + value + " at node " + idx));
                return steps;
            }
            idx++;
        }
        steps.add(new LinkedListStep(snapshot(), -1, false, false,
                value + " not found -- reached null"));
        return steps;
    }

    public List<LinkedListStep> delete(int value) {
        List<LinkedListStep> steps = new ArrayList<>();
        int idx = 0;
        for (int v : data) {
            steps.add(new LinkedListStep(snapshot(), idx, false, false,
                    "Visiting node " + idx + " (value " + v + ")"));
            if (v == value) {
                steps.add(new LinkedListStep(snapshot(), idx, false, true,
                        "Found " + value + " -- relinking previous.next to skip this node"));
                data.remove(idx);
                steps.add(new LinkedListStep(snapshot(), -1, false, false,
                        "Node removed; memory freed (garbage collected)"));
                return steps;
            }
            idx++;
        }
        steps.add(new LinkedListStep(snapshot(), -1, false, false,
                value + " not found -- nothing deleted"));
        return steps;
    }

    public void clear() { data.clear(); }
    public int size() { return data.size(); }
}
