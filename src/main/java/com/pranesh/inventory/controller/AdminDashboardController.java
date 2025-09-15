package com.pranesh.inventory.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import java.io.IOException;

public class AdminDashboardController {

    @FXML private Button backButton;
    @FXML private Region spacer;

    @FXML
    private void openClientDetails() throws IOException {
        loadPage("/com/pranesh/inventory/view/ClientDetails.fxml");
    }

    @FXML
    private void openInventoryItems() throws IOException {
        loadPage("/com/pranesh/inventory/view/InventoryItems.fxml");
    }

    @FXML
    private void openSellerList() throws IOException {
        loadPage("/com/pranesh/inventory/view/SellerList.fxml");
    }

    @FXML
    private void openBillingHistory() throws IOException {
        loadPage("/com/pranesh/inventory/view/BillingHistory.fxml");
    }

    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/Login.fxml"));
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setScene(new Scene(root));
    }

    private void loadPage(String fxmlPath) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setScene(new Scene(root));
    }
}

