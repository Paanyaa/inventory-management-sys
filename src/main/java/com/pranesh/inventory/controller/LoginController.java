package com.pranesh.inventory.controller;

import com.pranesh.inventory.util.DBUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

import java.sql.*;

public class LoginController {

    @FXML private TextField userField;
    @FXML private PasswordField passField;
    @FXML private Label statusLabel;

    @FXML
    private void handleLogin() {
        String userId = userField.getText().trim().toLowerCase();
        String password = passField.getText();

        if (userId.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Username and password \ncannot be empty.");
            return;
        }

        if (password.length() < 4) {
            statusLabel.setText("Password must be at least 4 characters.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            String query = "SELECT * FROM users WHERE LOWER(username) = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, userId);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Stage stage = (Stage) userField.getScene().getWindow();

                if (userId.equals("admin")) {
                    Parent adminRoot = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/AdminDashboard.fxml"));
                    stage.setScene(new Scene(adminRoot, 600, 400));
                } else {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/pranesh/inventory/view/ClientDashboard.fxml"));
                    Parent clientRoot = loader.load();

                    // Inject username into ClientDashboardController
                    ClientDashboardController controller = loader.getController();
                    controller.setUsername(userId);

                    stage.setScene(new Scene(clientRoot, 600, 400));
                }
            } else {
                statusLabel.setText("Invalid credentials. Please try again.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Unable to connect to database.");
        }
    }

    @FXML
    private void handleCreateUser() {
        try {
            Parent registerRoot = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/Register.fxml"));
            Stage stage = (Stage) userField.getScene().getWindow();
            stage.setScene(new Scene(registerRoot, 500, 400));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleExit() {
        System.exit(0);
    }
}

