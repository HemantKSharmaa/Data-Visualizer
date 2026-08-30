package com.dsaviz;

import com.dsaviz.ui.MainMenuView;
import com.dsaviz.visualizer.ArrayVisualizer;
import com.dsaviz.visualizer.GraphVisualizer;
import com.dsaviz.visualizer.LinkedListVisualizer;
import com.dsaviz.visualizer.TreeVisualizer;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

/**
 * Application entry point. Holds a single Stage and swaps its Scene's root
 * node between the main menu and one of four self-contained visualizer
 * panes. Visualizers are only constructed lazily (on first visit) and then
 * cached, so switching screens is instant and each keeps its own state.
 */
public class Main extends Application {

    private Stage stage;
    private ArrayVisualizer arrayVisualizer;
    private LinkedListVisualizer linkedListVisualizer;
    private TreeVisualizer treeVisualizer;
    private GraphVisualizer graphVisualizer;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setTitle("DSA Visualization Tool");
        stage.setScene(new Scene(new MainMenuView(this::showVisualizer), 1000, 600));
        stage.show();
    }

    private void showVisualizer(String key) {
        BorderPane wrapper = new BorderPane();
        Button backBtn = new Button("<- Back to Menu");
        backBtn.setOnAction(e -> {
            MainMenuView menu = new MainMenuView(this::showVisualizer);
            stage.getScene().setRoot(menu);
        });
        HBox topBar = new HBox(backBtn);
        topBar.setPadding(new Insets(8));
        wrapper.setTop(topBar);

        switch (key) {
            case "array" -> {
                if (arrayVisualizer == null) arrayVisualizer = new ArrayVisualizer();
                wrapper.setCenter(arrayVisualizer);
            }
            case "linkedlist" -> {
                if (linkedListVisualizer == null) linkedListVisualizer = new LinkedListVisualizer();
                wrapper.setCenter(linkedListVisualizer);
            }
            case "tree" -> {
                if (treeVisualizer == null) treeVisualizer = new TreeVisualizer();
                wrapper.setCenter(treeVisualizer);
            }
            case "graph" -> {
                if (graphVisualizer == null) graphVisualizer = new GraphVisualizer();
                wrapper.setCenter(graphVisualizer);
            }
        }
        stage.getScene().setRoot(wrapper);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
