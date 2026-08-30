package com.dsaviz.visualizer;

import com.dsaviz.model.LinkedListModel;
import com.dsaviz.model.LinkedListStep;
import com.dsaviz.ui.ComplexityPanel;
import com.dsaviz.ui.ControlPanel;
import com.dsaviz.ui.PlaybackEngine;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.List;

/**
 * Full screen for the "Linked List" data structure: insert (head/tail),
 * delete, and search, rendered as boxes connected by arrows. The model is
 * a real, functioning singly linked list -- not a mock -- so operations
 * actually mutate state, and re-running an operation continues from where
 * the previous one left off.
 */
public class LinkedListVisualizer extends BorderPane {

    private final Canvas canvas = new Canvas(760, 260);
    private final ControlPanel controlPanel = new ControlPanel();
    private final ComplexityPanel complexityPanel = new ComplexityPanel();
    private final ComboBox<String> opChoice = new ComboBox<>();
    private final TextField valueInput = new TextField();

    private final LinkedListModel model = new LinkedListModel();
    private PlaybackEngine<LinkedListStep> engine;

    public LinkedListVisualizer() {
        opChoice.getItems().addAll("Insert at Head", "Insert at Tail", "Search", "Delete");
        opChoice.setValue("Insert at Tail");
        opChoice.setOnAction(e -> updateComplexityLabels());

        valueInput.setPromptText("value");
        valueInput.setPrefWidth(80);

        Button runBtn = new Button("Run Operation");
        runBtn.setOnAction(e -> runOperation());
        Button clearBtn = new Button("Clear List");
        clearBtn.setOnAction(e -> { model.clear(); engine.load(List.of()); drawList(); });

        HBox topBar = new HBox(10, new Label("Operation:"), opChoice, new Label("Value:"), valueInput, runBtn, clearBtn);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        setTop(topBar);
        setCenter(canvas);
        setBottom(new HBox(controlPanel));
        setRight(complexityPanel);

        engine = new PlaybackEngine<>((step, idx) -> {
            drawStep(step);
            complexityPanel.updateStep(idx + 1, engine.getTotalSteps(), step.getDescription());
        }, () -> controlPanel.getPlayPauseBtn().setText("Play"));

        wireControls();
        // Seed with a starter list so the screen isn't empty.
        for (int v : new int[]{10, 25, 7, 42}) model.insertAtEnd(v);
        drawList();
        updateComplexityLabels();
    }

    private void wireControls() {
        controlPanel.getPlayPauseBtn().setOnAction(e -> {
            if (engine.isPlaying()) {
                engine.pause();
                controlPanel.getPlayPauseBtn().setText("Play");
            } else {
                engine.play();
                controlPanel.getPlayPauseBtn().setText("Pause");
            }
        });
        controlPanel.getStepBtn().setOnAction(e -> {
            engine.pause();
            controlPanel.getPlayPauseBtn().setText("Play");
            engine.stepForward();
        });
        controlPanel.getResetBtn().setOnAction(e -> {
            engine.reset();
            controlPanel.getPlayPauseBtn().setText("Play");
            drawList();
        });
        controlPanel.getSpeedSlider().valueProperty().addListener((obs, o, n) ->
                engine.setSpeedMultiplier(n.doubleValue()));
    }

    private void runOperation() {
        int value;
        try {
            value = Integer.parseInt(valueInput.getText().trim());
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR, "Please enter a valid integer value.").showAndWait();
            return;
        }
        List<LinkedListStep> steps = switch (opChoice.getValue()) {
            case "Insert at Head" -> model.insertAtHead(value);
            case "Search" -> model.search(value);
            case "Delete" -> model.delete(value);
            default -> model.insertAtEnd(value);
        };
        engine.load(steps);
        engine.play();
        controlPanel.getPlayPauseBtn().setText("Pause");
        updateComplexityLabels();
    }

    private void updateComplexityLabels() {
        switch (opChoice.getValue()) {
            case "Insert at Head" -> complexityPanel.setComplexities("Insert at Head", "O(1)", "O(1)", "O(1)", "O(1)");
            case "Insert at Tail" -> complexityPanel.setComplexities("Insert at Tail", "O(1)", "O(n)", "O(n)", "O(1)");
            case "Search" -> complexityPanel.setComplexities("Search", "O(1)", "O(n)", "O(n)", "O(1)");
            case "Delete" -> complexityPanel.setComplexities("Delete", "O(1)", "O(n)", "O(n)", "O(1)");
        }
    }

    private void drawList() {
        drawStep(new LinkedListStep(model.snapshot(), -1, false, false, "Ready."));
    }

    private void drawStep(LinkedListStep step) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#1e1e2e"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        List<Integer> values = step.getValues();
        double boxW = 70, boxH = 50, gap = 40, startX = 30, y = 90;

        for (int i = 0; i < values.size(); i++) {
            double x = startX + i * (boxW + gap);
            Color fill = Color.web("#89b4fa");
            if (i == step.getHighlightIndex() && step.isRemoved()) fill = Color.web("#f38ba8");
            else if (i == step.getHighlightIndex() && step.isNewNode()) fill = Color.web("#a6e3a1");
            else if (i == step.getHighlightIndex()) fill = Color.web("#f9e2af");

            gc.setFill(fill);
            gc.fillRoundRect(x, y, boxW, boxH, 10, 10);
            gc.setStroke(Color.WHITE);
            gc.strokeRoundRect(x, y, boxW, boxH, 10, 10);
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font(16));
            gc.fillText(String.valueOf(values.get(i)), x + boxW / 2 - 8, y + boxH / 2 + 5);

            if (i < values.size() - 1) {
                double arrowStartX = x + boxW;
                double arrowEndX = arrowStartX + gap;
                double arrowY = y + boxH / 2;
                gc.setStroke(Color.web("#cdd6f4"));
                gc.setLineWidth(2);
                gc.strokeLine(arrowStartX, arrowY, arrowEndX, arrowY);
                gc.strokeLine(arrowEndX, arrowY, arrowEndX - 8, arrowY - 5);
                gc.strokeLine(arrowEndX, arrowY, arrowEndX - 8, arrowY + 5);
            }
        }
        gc.setFill(Color.web("#cdd6f4"));
        gc.setFont(Font.font(14));
        gc.fillText("HEAD", startX, y - 10);
        if (!values.isEmpty()) {
            double lastX = startX + (values.size() - 1) * (boxW + gap);
            gc.fillText("NULL", lastX + boxW + 10, y + boxH / 2 + 5);
        }
    }
}
