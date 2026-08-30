package com.dsaviz.ui;

import com.dsaviz.model.Step;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Generic playback engine used by every visualizer (Array/LinkedList/Tree/
 * Graph). It owns a pre-computed List<Step> (the "recording") and a JavaFX
 * Timeline that fires once per BASE_MS / speedMultiplier milliseconds,
 * advancing one index and invoking a callback to redraw.
 *
 * This is the piece that makes "adjustable animation speed" and "step
 * forward" trivial: speed just rebuilds the Timeline's KeyFrame duration;
 * stepping just calls the same advance() the timeline calls, once.
 */
public class PlaybackEngine<T extends Step> {

    private static final double BASE_MS = 700;

    private List<T> steps = Collections.emptyList();
    private int index = -1;
    private Timeline timeline;
    private double speedMultiplier = 1.0;

    private final BiConsumer<T, Integer> onStep; // (step, index)
    private final Runnable onFinish;

    public PlaybackEngine(BiConsumer<T, Integer> onStep, Runnable onFinish) {
        this.onStep = onStep;
        this.onFinish = onFinish;
    }

    public void load(List<T> newSteps) {
        pause();
        this.steps = newSteps;
        this.index = -1;
        rebuildTimeline();
    }

    public int getTotalSteps() { return steps.size(); }
    public int getCurrentIndex() { return index; }

    public void setSpeedMultiplier(double multiplier) {
        this.speedMultiplier = multiplier;
        boolean wasRunning = timeline != null && timeline.getStatus() == javafx.animation.Animation.Status.RUNNING;
        rebuildTimeline();
        if (wasRunning) timeline.play();
    }

    private void rebuildTimeline() {
        if (timeline != null) timeline.stop();
        timeline = new Timeline(new KeyFrame(Duration.millis(BASE_MS / speedMultiplier), e -> advance()));
        timeline.setCycleCount(Timeline.INDEFINITE);
    }

    public void play() {
        if (index >= steps.size() - 1) return; // already finished
        timeline.play();
    }

    public void pause() {
        if (timeline != null) timeline.pause();
    }

    public boolean isPlaying() {
        return timeline != null && timeline.getStatus() == javafx.animation.Animation.Status.RUNNING;
    }

    public void stepForward() {
        advance();
    }

    public void reset() {
        pause();
        index = -1;
    }

    private void advance() {
        if (index >= steps.size() - 1) {
            pause();
            if (onFinish != null) onFinish.run();
            return;
        }
        index++;
        onStep.accept(steps.get(index), index);
        if (index >= steps.size() - 1) {
            pause();
            if (onFinish != null) onFinish.run();
        }
    }
}
