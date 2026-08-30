package com.dsaviz.visualizer;

import com.dsaviz.algorithms.searching.BinarySearch;
import com.dsaviz.algorithms.searching.LinearSearch;
import com.dsaviz.algorithms.searching.SearchAlgorithm;
import com.dsaviz.algorithms.sorting.*;
import com.dsaviz.model.ArrayStep;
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

import java.util.*;

/**
 * Full screen for the "Array" data structure: sorting (bubble/selection/
 * insertion/merge) and searching (linear/binary), rendered as an animated
 * bar chart on a Canvas. Bars are colored by role (comparing = orange,
 * swapping = red, sorted = green, found = purple) each frame.
 */
public class ArrayVisualizer extends BorderPane {

    private final Canvas canvas = new Canvas(760, 380);
    private final ControlPanel controlPanel = new ControlPanel();
    private final ComplexityPanel complexityPanel = new ComplexityPanel();
    private final ComboBox<String> algoChoice = new ComboBox<>();
    private final ComboBox<String> modeChoice = new ComboBox<>();
    private final TextField customInput = new TextField();
    private final TextField targetInput = new TextField();
    private final Label targetLabel = new Label("Target:");

    private final Map<String, SortAlgorithm> sortAlgos = new LinkedHashMap<>();
    private final Map<String, SearchAlgorithm> searchAlgos = new LinkedHashMap<>();

    private PlaybackEngine<ArrayStep> engine;
    private int[] currentArray;

    public ArrayVisualizer() {
        for (SortAlgorithm a : List.of(new BubbleSort(), new SelectionSort(), new InsertionSort(), new MergeSort())) {
            sortAlgos.put(a.getName(), a);
        }
        for (SearchAlgorithm a : List.of(new LinearSearch(), new BinarySearch())) {
            searchAlgos.put(a.getName(), a);
        }

        modeChoice.getItems().addAll("Sort", "Search");
        modeChoice.setValue("Sort");
        algoChoice.getItems().addAll(sortAlgos.keySet());
        algoChoice.setValue("Bubble Sort");

        modeChoice.setOnAction(e -> {
            algoChoice.getItems().setAll(
                    modeChoice.getValue().equals("Sort") ? sortAlgos.keySet() : searchAlgos.keySet());
            algoChoice.setValue(algoChoice.getItems().get(0));
            targetLabel.setVisible(modeChoice.getValue().equals("Search"));
            targetInput.setVisible(modeChoice.getValue().equals("Search"));
            updateComplexityLabels();
        });
        algoChoice.setOnAction(e -> updateComplexityLabels());

        customInput.setPromptText("e.g. 8,3,5,1,9,2,7  (blank = random)");
        customInput.setPrefWidth(240);
        targetInput.setPromptText("value to find");
        targetInput.setPrefWidth(80);
        targetLabel.setVisible(false);
        targetInput.setVisible(false);

        Button generateBtn = new Button("Generate / Apply");
        generateBtn.setOnAction(e -> generateArray());

        HBox topBar = new HBox(10, new Label("Mode:"), modeChoice, new Label("Algorithm:"), algoChoice,
                new Label("Data:"), customInput, targetLabel, targetInput, generateBtn);
        topBar.setPadding(new Insets(10));
        topBar.setAlignment(Pos.CENTER_LEFT);

        setTop(topBar);
        setCenter(canvas);
        HBox bottomWrap = new HBox(controlPanel);
        setBottom(bottomWrap);
        setRight(complexityPanel);

        engine = new PlaybackEngine<>((step, idx) -> {
            currentArray = step.getSnapshot();
            draw(step);
            complexityPanel.updateStep(idx + 1, engine.getTotalSteps(), step.getDescription());
        }, () -> controlPanel.getPlayPauseBtn().setText("Play"));

        wireControls();
        generateArray();
        updateComplexityLabels();
    }

    private void wireControls() {
        controlPanel.getPlayPauseBtn().setOnAction(e -> {
            if (engine.isPlaying()) {
                engine.pause();
                controlPanel.getPlayPauseBtn().setText("Play");
            } else {
                if (engine.getCurrentIndex() >= engine.getTotalSteps() - 1) {
                    runAlgorithm(); // regenerate steps if finished, then play
                }
                engine.play();
                controlPanel.getPlayPauseBtn().setText("Pause");
            }
        });
        controlPanel.getStepBtn().setOnAction(e -> {
            if (engine.getTotalSteps() == 0 || engine.getCurrentIndex() >= engine.getTotalSteps() - 1) {
                runAlgorithm();
            }
            engine.pause();
            controlPanel.getPlayPauseBtn().setText("Play");
            engine.stepForward();
        });
        controlPanel.getResetBtn().setOnAction(e -> {
            engine.reset();
            controlPanel.getPlayPauseBtn().setText("Play");
            drawPlain(currentArray);
            complexityPanel.updateStep(0, 0, "Reset. Press Play or Step to begin.");
        });
        controlPanel.getSpeedSlider().valueProperty().addListener((obs, o, n) ->
                engine.setSpeedMultiplier(n.doubleValue()));
    }

    private void generateArray() {
        String text = customInput.getText().trim();
        if (text.isEmpty()) {
            Random r = new Random();
            currentArray = new int[10 + r.nextInt(6)];
            for (int i = 0; i < currentArray.length; i++) currentArray[i] = 5 + r.nextInt(95);
        } else {
            try {
                String[] parts = text.split(",");
                currentArray = new int[parts.length];
                for (int i = 0; i < parts.length; i++) currentArray[i] = Integer.parseInt(parts[i].trim());
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Please enter comma-separated integers, e.g. 5,3,8,1").showAndWait();
                return;
            }
        }
        engine.reset();
        controlPanel.getPlayPauseBtn().setText("Play");
        drawPlain(currentArray);
        complexityPanel.updateStep(0, 0, "Ready. Press Play or Step to begin.");
    }

    private void runAlgorithm() {
        List<ArrayStep> steps;
        if (modeChoice.getValue().equals("Sort")) {
            SortAlgorithm algo = sortAlgos.get(algoChoice.getValue());
            steps = algo.generateSteps(currentArray);
        } else {
            SearchAlgorithm algo = searchAlgos.get(algoChoice.getValue());
            int[] arr = currentArray.clone();
            if (algo.requiresSortedInput()) Arrays.sort(arr);
            String targetText = targetInput.getText().trim();
            int target;
            try {
                target = targetText.isEmpty() ? arr[new Random().nextInt(arr.length)] : Integer.parseInt(targetText);
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Please enter a valid integer target.").showAndWait();
                return;
            }
            targetInput.setText(String.valueOf(target));
            currentArray = arr; // binary search requires sorted display too
            steps = algo.generateSteps(arr, target);
        }
        engine.load(steps);
        updateComplexityLabels();
    }

    private void updateComplexityLabels() {
        if (modeChoice.getValue().equals("Sort")) {
            SortAlgorithm a = sortAlgos.get(algoChoice.getValue());
            complexityPanel.setComplexities(a.getName(), a.getTimeComplexityBest(),
                    a.getTimeComplexityAverage(), a.getTimeComplexityWorst(), a.getSpaceComplexity());
        } else {
            SearchAlgorithm a = searchAlgos.get(algoChoice.getValue());
            complexityPanel.setComplexities(a.getName(), a.getTimeComplexityBest(),
                    a.getTimeComplexityAverage(), a.getTimeComplexityWorst(), a.getSpaceComplexity());
        }
    }

    private void drawPlain(int[] arr) {
        draw(new ArrayStep(arr, null, null, null, -1, ""));
    }

    private void draw(ArrayStep step) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#1e1e2e"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        int[] arr = step.getSnapshot();
        if (arr == null || arr.length == 0) return;
        int max = Arrays.stream(arr).max().orElse(1);
        double barWidth = canvas.getWidth() / arr.length;
        double chartHeight = canvas.getHeight() - 40;

        for (int i = 0; i < arr.length; i++) {
            double h = (arr[i] / (double) max) * chartHeight;
            double x = i * barWidth;
            double y = canvas.getHeight() - h - 20;

            Color color = Color.web("#89b4fa"); // default blue
            if (step.getSortedIndices().contains(i)) color = Color.web("#a6e3a1"); // green
            if (step.getCompared().contains(i)) color = Color.web("#f9e2af"); // yellow
            if (step.getSwapped().contains(i)) color = Color.web("#f38ba8"); // red
            if (i == step.getFoundIndex()) color = Color.web("#cba6f7"); // purple

            gc.setFill(color);
            gc.fillRect(x + 2, y, barWidth - 4, h);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(11));
            gc.fillText(String.valueOf(arr[i]), x + barWidth / 2 - 6, y - 4);
        }
    }
}
