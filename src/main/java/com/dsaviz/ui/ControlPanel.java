package com.dsaviz.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;

/**
 * Reusable playback control bar: Play/Pause, Step, Reset, and a speed
 * slider. Every visualizer screen (array/list/tree/graph) embeds one of
 * these and wires its buttons to its own PlaybackEngine instance, so the
 * control UI is written exactly once (DRY) and behaves identically
 * everywhere in the app.
 */
public class ControlPanel extends HBox {

    private final Button playPauseBtn = new Button("Play");
    private final Button stepBtn = new Button("Step >");
    private final Button resetBtn = new Button("Reset");
    private final Slider speedSlider = new Slider(0.25, 4.0, 1.0);
    private final Label speedLabel = new Label("Speed: 1.0x");

    public ControlPanel() {
        setSpacing(12);
        setPadding(new Insets(10));
        setAlignment(Pos.CENTER_LEFT);
        speedSlider.setPrefWidth(160);
        speedSlider.valueProperty().addListener((obs, oldV, newV) ->
                speedLabel.setText(String.format("Speed: %.2fx", newV.doubleValue())));
        getChildren().addAll(playPauseBtn, stepBtn, resetBtn, new Separator(), speedLabel, speedSlider);
    }

    public Button getPlayPauseBtn() { return playPauseBtn; }
    public Button getStepBtn() { return stepBtn; }
    public Button getResetBtn() { return resetBtn; }
    public Slider getSpeedSlider() { return speedSlider; }
}
