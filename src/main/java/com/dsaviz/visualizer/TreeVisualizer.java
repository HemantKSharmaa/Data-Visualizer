package com.dsaviz.visualizer;

import com.dsaviz.model.BSTModel;
import com.dsaviz.model.TreeNode;
import com.dsaviz.model.TreeStep;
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
 * Full screen for the "Tree" data structure (Binary Search Tree): insert,
 * search, delete, and the three DFS traversal orders, rendered as circles
 * connected by lines. Node x-position is computed by an in-order-style
 * recursive layout so the BST property (left < node < right) is visually
 * obvious.
 */
public class TreeVisualizer extends BorderPane {

    private final Canvas canvas = new Canvas(760, 380);
    private final ControlPanel controlPanel = new ControlPanel();
    private final ComplexityPanel complexityPanel = new ComplexityPanel();
    private final ComboBox<String> opChoice = new ComboBox<>();
    private final TextField valueInput = new TextField();

    private final BSTModel model = new BSTModel();
    private PlaybackEngine<TreeStep> engine;

    public TreeVisualizer() {
        opChoice.getItems().addAll("Insert", "Search", "Delete", "Inorder Traversal",
                "Preorder Traversal", "Postorder Traversal");
        opChoice.setValue("Insert");
        opChoice.setOnAction(e -> {
            boolean needsValue = List.of("Insert", "Search", "Delete").contains(opChoice.getValue());
            valueInput.setVisible(needsValue);
            updateComplexityLabels();
        });

        valueInput.setPromptText("value");
        valueInput.setPrefWidth(80);

        Button runBtn = new Button("Run Operation");
        runBtn.setOnAction(e -> runOperation());
        Button clearBtn = new Button("Clear Tree");
        clearBtn.setOnAction(e -> { model.clear(); engine.load(List.of()); drawTree(); });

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
        for (int v : new int[]{50, 30, 70, 20, 40, 60, 80}) model.insert(v);
        drawTree();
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
            drawTree();
        });
        controlPanel.getSpeedSlider().valueProperty().addListener((obs, o, n) ->
                engine.setSpeedMultiplier(n.doubleValue()));
    }

    private void runOperation() {
        List<TreeStep> steps;
        String op = opChoice.getValue();
        if (List.of("Insert", "Search", "Delete").contains(op)) {
            int value;
            try {
                value = Integer.parseInt(valueInput.getText().trim());
            } catch (NumberFormatException ex) {
                new Alert(Alert.AlertType.ERROR, "Please enter a valid integer value.").showAndWait();
                return;
            }
            steps = switch (op) {
                case "Search" -> model.search(value);
                case "Delete" -> model.delete(value);
                default -> model.insert(value);
            };
        } else {
            String order = op.equals("Preorder Traversal") ? "preorder"
                    : op.equals("Postorder Traversal") ? "postorder" : "inorder";
            steps = model.traverse(order);
        }
        engine.load(steps);
        engine.play();
        controlPanel.getPlayPauseBtn().setText("Pause");
        updateComplexityLabels();
    }

    private void updateComplexityLabels() {
        String op = opChoice.getValue();
        if (op.equals("Insert") || op.equals("Search") || op.equals("Delete")) {
            complexityPanel.setComplexities(op + " (BST)", "O(log n)", "O(log n)", "O(n) [unbalanced]", "O(1)");
        } else {
            complexityPanel.setComplexities(op, "O(n)", "O(n)", "O(n)", "O(n) [recursion stack]");
        }
    }

    private void drawTree() {
        drawStep(new TreeStep(model.getRoot(), null, false, "Ready."));
    }

    private void drawStep(TreeStep step) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(Color.web("#1e1e2e"));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        TreeNode root = step.getRootSnapshot();
        if (root == null) return;

        // Pass 1: assign each node an in-order rank (0..n-1) -> becomes its x-slot.
        // This guarantees left-subtree nodes always draw left of their parent and
        // right-subtree nodes always draw right, matching the BST invariant visually.
        java.util.Map<TreeNode, Integer> rank = new java.util.IdentityHashMap<>();
        assignInorderRank(root, rank, new int[]{0});
        int totalNodes = rank.size();
        double margin = 40, usableWidth = canvas.getWidth() - 2 * margin;
        double xStep = totalNodes > 1 ? usableWidth / (totalNodes - 1) : 0;
        double levelHeight = 60, topMargin = 40;

        // Pass 2: draw edges first (so they sit behind circles), then nodes.
        drawEdges(gc, root, rank, margin, xStep, topMargin, levelHeight, 0);
        drawCircles(gc, root, rank, margin, xStep, topMargin, levelHeight, 0, step);
    }

    private void assignInorderRank(TreeNode node, java.util.Map<TreeNode, Integer> rank, int[] counter) {
        if (node == null) return;
        assignInorderRank(node.left, rank, counter);
        rank.put(node, counter[0]++);
        assignInorderRank(node.right, rank, counter);
    }

    private double xOf(TreeNode node, java.util.Map<TreeNode, Integer> rank, double margin, double xStep) {
        return margin + rank.get(node) * xStep;
    }

    private void drawEdges(GraphicsContext gc, TreeNode node, java.util.Map<TreeNode, Integer> rank,
                            double margin, double xStep, double topMargin, double levelHeight, int depth) {
        if (node == null) return;
        double x = xOf(node, rank, margin, xStep);
        double y = topMargin + depth * levelHeight;
        gc.setStroke(Color.web("#585b70"));
        gc.setLineWidth(2);
        if (node.left != null) {
            gc.strokeLine(x, y, xOf(node.left, rank, margin, xStep), topMargin + (depth + 1) * levelHeight);
        }
        if (node.right != null) {
            gc.strokeLine(x, y, xOf(node.right, rank, margin, xStep), topMargin + (depth + 1) * levelHeight);
        }
        drawEdges(gc, node.left, rank, margin, xStep, topMargin, levelHeight, depth + 1);
        drawEdges(gc, node.right, rank, margin, xStep, topMargin, levelHeight, depth + 1);
    }

    private void drawCircles(GraphicsContext gc, TreeNode node, java.util.Map<TreeNode, Integer> rank,
                              double margin, double xStep, double topMargin, double levelHeight, int depth, TreeStep step) {
        if (node == null) return;
        double x = xOf(node, rank, margin, xStep);
        double y = topMargin + depth * levelHeight;
        double r = 20;

        Color fill = Color.web("#89b4fa");
        Integer hv = step.getHighlightValue();
        if (hv != null && hv == node.value) {
            fill = step.isNewNode() ? Color.web("#a6e3a1") : Color.web("#f9e2af");
        }
        gc.setFill(fill);
        gc.fillOval(x - r, y - r, 2 * r, 2 * r);
        gc.setStroke(Color.WHITE);
        gc.strokeOval(x - r, y - r, 2 * r, 2 * r);
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font(13));
        gc.fillText(String.valueOf(node.value), x - 8, y + 5);

        drawCircles(gc, node.left, rank, margin, xStep, topMargin, levelHeight, depth + 1, step);
        drawCircles(gc, node.right, rank, margin, xStep, topMargin, levelHeight, depth + 1, step);
    }
}
