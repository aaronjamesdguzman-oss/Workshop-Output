package com.example.desktopapp;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.json.JSONObject;
import org.json.JSONArray;

public class DatabaseView {
    public static Scene createScene(Stage stage) {
        // UI Components for displaying data neatly
        TextArea dataDisplay = new TextArea("Click 'Refresh List' to load your friends...");
        dataDisplay.setEditable(false);
        dataDisplay.setWrapText(true);
        dataDisplay.setPrefHeight(200); // Expanded slightly to show multiple styled cards
        dataDisplay.setStyle(
                "-fx-font-family: 'Consolas', 'Courier New', monospace;" + // Monospace font helps align text lines
                        "-fx-font-size: 13px;" +
                        "-fx-control-inner-background: #fdfdfd;" +
                        "-fx-text-fill: #2c3e50;" +
                        "-fx-background-color: transparent;" +
                        "-fx-border-color: #dcdde1;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;"
        );

        // Styling for input text fields
        String textFieldStyle =
                "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 8 12 8 12;" +
                        "-fx-background-color: #ffffff;" +
                        "-fx-border-color: #dcdde1;" +
                        "-fx-border-radius: 4;" +
                        "-fx-background-radius: 4;" +
                        "-fx-text-fill: #2f3640;";

        TextField nameField = new TextField();
        nameField.setPromptText("Friend's Name");
        nameField.setStyle(textFieldStyle);
        nameField.setPrefWidth(150);

        TextField addressField = new TextField();
        addressField.setPromptText("Address");
        addressField.setStyle(textFieldStyle);
        addressField.setPrefWidth(150);

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone Number");
        phoneField.setStyle(textFieldStyle);
        phoneField.setPrefWidth(150);

        // Styling for Action Buttons
        String primaryButtonStyle =
                "-fx-background-color: #2f3640;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 8 16 8 16;" +
                        "-fx-background-radius: 4;" +
                        "-fx-cursor: hand;";

        String secondaryButtonStyle =
                "-fx-background-color: #718093;" +
                        "-fx-text-fill: #ffffff;" +
                        "-fx-font-family: 'Segoe UI', sans-serif;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 8 16 8 16;" +
                        "-fx-background-radius: 4;" +
                        "-fx-cursor: hand;";

        Button saveButton = new Button("Save Contact");
        saveButton.setStyle(primaryButtonStyle);

        Button refreshButton = new Button("Refresh List");
        refreshButton.setStyle(primaryButtonStyle);

        Button backButton = new Button("Back to Main Menu");
        backButton.setStyle(secondaryButtonStyle);

        // Save Button Action Logic
        saveButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String address = addressField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
                dataDisplay.setText("⚠️ Please fill out all fields before saving!");
                return;
            }

            JSONObject json = new JSONObject();
            json.put("name", name);
            json.put("address", address);
            json.put("phone", phone);

            String jsonPayload = json.toString();
            int statusCode = SupabaseManager.insertData("friends", jsonPayload);

            if (statusCode == 201 || statusCode == 200) {
                dataDisplay.setText("✨ Successfully saved " + name + " to the phone book!");
                nameField.clear();
                addressField.clear();
                phoneField.clear();
            } else {
                dataDisplay.setText("❌ Failed to save contact. Status Code: " + statusCode);
            }
        });

        // Refresh Button Action Logic with Directory Formatting
        refreshButton.setOnAction(e -> {
            String jsonResponse = SupabaseManager.fetchData("friends");

            try {
                if (jsonResponse == null || jsonResponse.trim().isEmpty() || jsonResponse.startsWith("Error")) {
                    dataDisplay.setText("❌ Could not retrieve data from the database.");
                    return;
                }

                JSONArray jsonArray = new JSONArray(jsonResponse);

                if (jsonArray.length() == 0) {
                    dataDisplay.setText("📂 Your phone book is currently empty! Add some friends above.");
                    return;
                }

                // Parse the array entries into clean directory card listings
                StringBuilder beautifulList = new StringBuilder();
                beautifulList.append("=================== MY CONTACTS ===================\n\n");

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject contact = jsonArray.getJSONObject(i);

                    String name = contact.optString("name", "Unknown");
                    String address = contact.optString("address", "No Address Provided");
                    String phone = contact.optString("phone", "No Phone Provided");

                    beautifulList.append("👤 Name:    ").append(name).append("\n");
                    beautifulList.append("📞 Phone:   ").append(phone).append("\n");
                    beautifulList.append("📍 Address: ").append(address).append("\n");
                    beautifulList.append("---------------------------------------------------\n");
                }

                dataDisplay.setText(beautifulList.toString());

            } catch (Exception ex) {
                // If anything goes wrong during parsing, fall back to showing the raw response text
                dataDisplay.setText("⚠️ Showing Raw Data (Parsing failed):\n\n" + jsonResponse);
                ex.printStackTrace();
            }
        });

        backButton.setOnAction(e -> stage.setScene(MainView.createScene(stage)));

        // Layout Containers and Structural Paddings
        HBox inputRow = new HBox(12, nameField, addressField, phoneField);
        inputRow.setAlignment(Pos.CENTER);

        HBox actionRow = new HBox(12, saveButton, refreshButton, backButton);
        actionRow.setAlignment(Pos.CENTER);

        VBox layout = new VBox(20, dataDisplay, inputRow, actionRow);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #f5f6fa; -fx-padding: 25;");

        return new Scene(layout, 600, 480);
    }
}