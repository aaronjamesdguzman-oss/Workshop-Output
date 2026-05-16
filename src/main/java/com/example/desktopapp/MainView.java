package com.example.desktopapp;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainView {
    public static Scene createScene(Stage stage) {
        Label label = new Label("Welcome to the Desktop App!");
        label.setStyle("-font-size: 20px; -fx-font-weight: bold;");

        Button nextViewButton = new Button("Go to Database View");

        // Action to switch to the second view
        nextViewButton.setOnAction(e -> stage.setScene(DatabaseView.createScene(stage)));

        VBox layout = new VBox(20, label, nextViewButton);
        layout.setAlignment(Pos.CENTER);

        return new Scene(layout, 400, 300);
    }
}