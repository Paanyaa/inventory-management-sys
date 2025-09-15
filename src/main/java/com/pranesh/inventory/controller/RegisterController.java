package com.pranesh.inventory.controller;

import com.pranesh.inventory.util.DBUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.sql.*;

public class RegisterController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField retypePasswordField;
    @FXML private DatePicker datePicker;
    @FXML private TextField addressField;
    @FXML private TextField phoneField;

    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim().toLowerCase();
        String password = passwordField.getText();
        String confirm = retypePasswordField.getText();
        String address = addressField.getText();
        String phone = phoneField.getText();
        Date date = (datePicker.getValue() != null) ? Date.valueOf(datePicker.getValue()) : null;

        if (!password.equals(confirm)) {
            showAlert("Passwords do not match.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String query = "INSERT INTO users (username, password, date_created, address, phone_no) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setDate(3, date);
            stmt.setString(4, address);
            stmt.setString(5, phone);

            stmt.executeUpdate();
            showAlert("User registered successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackToLogin() {
        try {
            Parent loginRoot = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/Login.fxml"));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(loginRoot, 400, 250));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

