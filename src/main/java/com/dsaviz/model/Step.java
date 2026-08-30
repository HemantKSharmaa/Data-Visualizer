package com.dsaviz.model;

/**
 * Base class for a single "frame" of an algorithm's execution.
 * Every algorithm (sort, search, traversal, insert, delete...) is run once,
 * eagerly, BEFORE any animation starts. It records a list of Steps describing
 * what changed and why. The Visualizer then simply replays this list on a
 * JavaFX Timeline. This "record then replay" design decouples algorithm
 * logic from animation/timing logic completely (Single Responsibility).
 */
public abstract class Step {
    private final String description;

    protected Step(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
