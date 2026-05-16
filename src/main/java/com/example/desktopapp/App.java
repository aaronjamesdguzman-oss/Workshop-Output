package com.example.desktopapp;

import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        // Updated title bar text
        primaryStage.setTitle("My Phone Book");

        // Start with the first view
        primaryStage.setScene(MainView.createScene(primaryStage));
        primaryStage.show();
    }

    public static void main(String[] args) { launch(args); }
}