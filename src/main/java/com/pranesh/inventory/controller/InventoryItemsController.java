package com.pranesh.inventory.controller;

import com.pranesh.inventory.model.Item;
import com.pranesh.inventory.util.DBUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class InventoryItemsController {

    @FXML private TableView<Item> inventoryTable;
    @FXML private TableColumn<Item, String> itemNameCol;
    @FXML private TableColumn<Item, Integer> quantityCol;
    @FXML private TableColumn<Item, Double> priceCol;

    @FXML private TextField itemNameField, quantityField, priceField;
    @FXML private Button backButton;

    private final ObservableList<Item> inventory = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        itemNameCol.setCellValueFactory(data -> data.getValue().itemNameProperty());
        quantityCol.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        priceCol.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        inventoryTable.setItems(inventory);
        loadInventory();
    }

    private void loadInventory() {
        inventory.clear();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT item_name, quantity, price FROM inventory")) {

            while (rs.next()) {
                inventory.add(new Item(
                    rs.getString("item_name"),
                    rs.getInt("quantity"),
                    rs.getDouble("price")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAddItem() {
        String name = itemNameField.getText().trim();
        String qtyText = quantityField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || qtyText.isEmpty() || priceText.isEmpty()) {
            showAlert("All fields are required.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "INSERT INTO inventory (item_name, quantity, price) VALUES (?, ?, ?)");
            stmt.setString(1, name);
            stmt.setInt(2, Integer.parseInt(qtyText));
            stmt.setDouble(3, Double.parseDouble(priceText));
            stmt.executeUpdate();
            showAlert("Item added successfully.");
            clearFields();
            loadInventory();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to add item.");
        }
    }

    @FXML
    private void handleUpdateItem() {
        String name = itemNameField.getText().trim();
        String qtyText = quantityField.getText().trim();
        String priceText = priceField.getText().trim();

        if (name.isEmpty() || qtyText.isEmpty() || priceText.isEmpty()) {
            showAlert("All fields are required.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "UPDATE inventory SET quantity = ?, price = ? WHERE item_name = ?");
            stmt.setInt(1, Integer.parseInt(qtyText));
            stmt.setDouble(2, Double.parseDouble(priceText));
            stmt.setString(3, name);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert("Item updated successfully.");
            } else {
                showAlert("Item not found.");
            }
            clearFields();
            loadInventory();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to update item.");
        }
    }

    @FXML
    private void handleDeleteItem() {
        String name = itemNameField.getText().trim();

        if (name.isEmpty()) {
            showAlert("Enter item name to delete.");
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM inventory WHERE item_name = ?");
            stmt.setString(1, name);
            int rows = stmt.executeUpdate();
            if (rows > 0) {
                showAlert("Item deleted successfully.");
            } else {
                showAlert("Item not found.");
            }
            clearFields();
            loadInventory();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to delete item.");
        }
    }

    @FXML
    private void handleBack() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/AdminDashboard.fxml"));
            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to return to dashboard.");
        }
    }

    private void clearFields() {
        itemNameField.clear();
        quantityField.clear();
        priceField.clear();
    }

    private void showAlert(String message) {
        new Alert(Alert.AlertType.INFORMATION, message).show();
    }
}

