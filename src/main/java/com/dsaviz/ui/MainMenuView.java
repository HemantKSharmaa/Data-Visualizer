package com.dsaviz.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.function.Consumer;

/**
 * Landing screen: four big buttons, one per data structure. Clicking one
 * calls back into Main with the chosen key so Main can swap the Scene root.
 */
public class MainMenuView extends VBox {

    public MainMenuView(Consumer<String> onSelect) {
        setSpacing(24);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(40));
        setStyle("-fx-background-color: #1e1e2e;");

        Label title = new Label("DSA Visualization Tool");
        title.setFont(Font.font("System", FontWeight.BOLD, 32));
        title.setStyle("-fx-text-fill: white;");

        Label subtitle = new Label("Pick a data structure to explore step-by-step");
        subtitle.setStyle("-fx-text-fill: #a6adc8;");

        HBox buttonRow = new HBox(20);
        buttonRow.setAlignment(Pos.CENTER);
        String[][] items = {
                {"array", "Array\n(Sorting & Searching)"},
                {"linkedlist", "Linked List\n(Insert/Delete/Search)"},
                {"tree", "Binary Search Tree\n(Insert/Delete/Traverse)"},
                {"graph", "Graph\n(BFS / DFS)"}
        };
        for (String[] item : items) {
            Button b = new Button(item[1]);
            b.setPrefSize(170, 100);
            b.setWrapText(true);
            b.setStyle("-fx-font-size: 14; -fx-background-radius: 10;");
            b.setOnAction(e -> onSelect.accept(item[0]));
            buttonRow.getChildren().add(b);
        }

        getChildren().addAll(title, subtitle, buttonRow);
    }
}
