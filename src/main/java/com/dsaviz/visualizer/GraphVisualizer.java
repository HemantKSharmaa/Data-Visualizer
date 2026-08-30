package com.dsaviz.visualizer;

import com.dsaviz.model.GraphModel;
import com.dsaviz.model.GraphStep;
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
 * Full screen for the "Graph" data structure: BFS and DFS traversal from a
 * chosen start node, rendered on a circular layout (nodes placed evenly
 * around a circle so edges are easy to trace regardless of graph shape).
 */
public class GraphVisualizer extends BorderPane {

    private final Canvas canvas = new Canvas(760, 380);
    private final ControlPanel controlPanel = new ControlPanel();
    private final ComplexityPanel complexityPanel = new ComplexityPanel();
    private final ComboBox<String> algoChoice = new ComboBox<>();
    private final TextField startInput = new TextField();
    private final TextField edgeInput = new TextField();

    private final GraphModel model = new GraphModel();
    private final Map<Integer, double[]> positions = new HashMap<>();
    private PlaybackEngine<GraphStep> engine;

    public GraphVisualizer() {
        algoChoice.getItems().addAll("BFS", "DFS");
        algoChoice.setValue("BFS");
        algoChoice.setOnAction(e -> updateComplexityLabels());

        startInput.setPromptText("start node id");
        startInput.setPrefWidth(90);
        edgeInput.setPromptText("edges e.g. 0-1,0-2,1-3");
        edgeInput.setPrefWidth(220);

        Button applyEdgesBtn = new Button("Build Graph");
        applyEdgesBtn.setOnAction(e -> buildGraph());
        Button runBtn = new Button("Run Traversal");
        runBtn.setOnAction(e -> runTraversal());

        HBox topBar = new HBox(10, new Label("Edges:"), edgeInput, applyEdgesBtn,
                new Label("Algorithm:"), algoChoice, new Label("Start:"), startInput, runBtn);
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
        edgeInput.setText("0-1,0-2,1-3,2-3,3-4,4-5");
        buildGraph();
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
            drawGraph();
        });
        controlPanel.getSpeedSlider().valueProperty().addListener((obs, o, n) ->
                engine.setSpeedMultiplier(n.doubleValue()));
    }

    private void buildGraph() {
        model.clear();
        try {
            for (String edge : edgeInput.getText().trim().split(",")) {
                String[] parts = edge.trim().split("-");
                model.addEdge(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
            }
        } catch (Exception ex) {
            new Alert(Alert.AlertType.ERROR, "Please enter edges as a-b,c-d,... e.g. 0-1,1-2").showAndWait();
            return;
        }
        layoutNodesOnCircle();
        engine.load(List.of());
        drawGraph();
    }

    private void layoutNodesOnCircle() {
        positions.clear();
        List<Integer> nodes = new ArrayList<>(model.nodes());
        Collections.sort(nodes);
        double cx = canvas.getWidth() / 2, cy = canvas.getHeight() / 2, r = 140;
        int n = nodes.size();
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            positions.put(nodes.get(i), new double[]{cx + r * Math.cos(angle), cy + r * Math.sin(angle)});
        }
    }

    private void runTraversal() {
        int start;
        try {
            start = Integer.parseInt(startInput.getText().trim());
        } catch (NumberFormatException ex) {
            new Alert(Alert.AlertType.ERROR, "Please enter a valid start node id.").showAndWait();
            return;
        }
        if (!model.nodes().contains(start)) {
            new Alert(Alert.AlertType.ERROR, "Node " + start + " is not in the graph.").showAndWait();
            return;
        }
        List<GraphStep> steps = algoChoice.getValue().equals("BFS") ? model.bfs(start) : model.dfs(start);
        engine.load(steps);
        engine.play();
        controlPanel.getPlayPauseBtn().setText("Pause");
        updateComplexityLabels();
    }

    private void updateComplexityLabels() {
        String algo = algoChoice.getValue();
        complexityPanel.setComplexities(algo + " Traversal", "O(V + E)", "O(V + E)", "O(V + E)",
                algo.equals("BFS") ? "O(V) [queue]" : "O(V) [recursion stack]");
    }

    private void drawGraph() {
        drawStep(new GraphStep(Collections.emptySet(), -1, null, "Ready."));
    }

    private void drawStep(GraphStep step) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#1e1e2e"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Draw edges first.
        gc.setStroke(Color.web("#585b70"));
        gc.setLineWidth(1.5);
        Set<String> drawn = new HashSet<>();
        for (int node : model.nodes()) {
            double[] p1 = positions.get(node);
            for (int neighbor : model.neighbors(node)) {
                String key = Math.min(node, neighbor) + "-" + Math.max(node, neighbor);
                if (drawn.contains(key)) continue;
                drawn.add(key);
                double[] p2 = positions.get(neighbor);
                gc.strokeLine(p1[0], p1[1], p2[0], p2[1]);
            }
        }

        // Draw nodes.
        double r = 20;
        for (int node : model.nodes()) {
            double[] p = positions.get(node);
            Color fill = Color.web("#89b4fa");
            if (step.getVisited().contains(node)) fill = Color.web("#a6e3a1");
            if (node == step.getCurrent()) fill = Color.web("#f9e2af");
            gc.setFill(fill);
            gc.fillOval(p[0] - r, p[1] - r, 2 * r, 2 * r);
            gc.setStroke(Color.WHITE);
            gc.strokeOval(p[0] - r, p[1] - r, 2 * r, 2 * r);
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font(13));
            gc.fillText(String.valueOf(node), p[0] - 6, p[1] + 5);
        }
    }
}
