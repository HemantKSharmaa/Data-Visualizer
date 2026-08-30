package com.dsaviz.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Static complexity table (best/average/worst/space) plus a live
 * "current step description" and step counter, updated every frame by
 * the visualizer that owns this panel.
 */
public class ComplexityPanel extends VBox {

    private final Label titleLabel = new Label();
    private final Label bestVal = new Label();
    private final Label avgVal = new Label();
    private final Label worstVal = new Label();
    private final Label spaceVal = new Label();
    private final Label stepCounter = new Label("Step 0 / 0");
    private final Label descriptionLabel = new Label("Press Play to begin.");

    public ComplexityPanel() {
        setSpacing(6);
        setPadding(new Insets(10));
        setPrefWidth(260);
        setStyle("-fx-background-color: #f4f4f8; -fx-background-radius: 8;");

        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 16));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(4);
        grid.add(new Label("Best:"), 0, 0);   grid.add(bestVal, 1, 0);
        grid.add(new Label("Average:"), 0, 1); grid.add(avgVal, 1, 1);
        grid.add(new Label("Worst:"), 0, 2);  grid.add(worstVal, 1, 2);
        grid.add(new Label("Space:"), 0, 3);  grid.add(spaceVal, 1, 3);

        descriptionLabel.setWrapText(true);
        descriptionLabel.setPrefHeight(60);
        stepCounter.setFont(Font.font("System", FontWeight.BOLD, 12));

        getChildren().addAll(titleLabel, grid, stepCounter, descriptionLabel);
    }

    public void setComplexities(String name, String best, String avg, String worst, String space) {
        titleLabel.setText(name);
        bestVal.setText(best);
        avgVal.setText(avg);
        worstVal.setText(worst);
        spaceVal.setText(space);
    }

    public void updateStep(int current, int total, String description) {
        stepCounter.setText("Step " + current + " / " + total);
        descriptionLabel.setText(description);
    }
}
