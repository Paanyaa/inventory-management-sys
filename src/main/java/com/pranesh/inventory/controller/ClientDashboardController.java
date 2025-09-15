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
import java.util.*;
import java.io.IOException;

public class ClientDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private ComboBox<String> itemDropdown;
    @FXML private TextField quantityField;
    @FXML private Label totalLabel;

    @FXML private TableView<Item> inventoryTable;
    @FXML private TableColumn<Item, String> itemNameCol;
    @FXML private TableColumn<Item, Integer> quantityCol;
    @FXML private TableColumn<Item, Double> priceCol;

    @FXML private TableView<Item> cartTable;
    @FXML private TableColumn<Item, String> cartItemCol;
    @FXML private TableColumn<Item, Integer> cartQtyCol;
    @FXML private TableColumn<Item, Double> cartTotalCol;

    @FXML private Button backButton;

    private String username;
    private final ObservableList<Item> inventory = FXCollections.observableArrayList();
    private final ObservableList<Item> cart = FXCollections.observableArrayList();
    private double totalAmount = 0;

    public void setUsername(String user) {
        this.username = user;
        welcomeLabel.setText("Welcome, " + user);
        loadInventory();
    }

    private void loadInventory() {
        inventory.clear();
        itemDropdown.getItems().clear();
        itemDropdown.setVisibleRowCount(10); // Ensure scrollable dropdown

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT item_name, quantity, price FROM inventory")) {

            while (rs.next()) {
                Item item = new Item(
                    rs.getString("item_name"),
                    rs.getInt("quantity"),
                    rs.getDouble("price")
                );
                inventory.add(item);
                itemDropdown.getItems().add(item.getItemName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        itemNameCol.setCellValueFactory(data -> data.getValue().itemNameProperty());
        quantityCol.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        priceCol.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        inventoryTable.setItems(inventory);

        cartItemCol.setCellValueFactory(data -> data.getValue().itemNameProperty());
        cartQtyCol.setCellValueFactory(data -> data.getValue().quantityProperty().asObject());
        cartTotalCol.setCellValueFactory(data -> data.getValue().priceProperty().asObject());
        cartTable.setItems(cart);
    }

    @FXML
    private void handleAddToCart() {
        String selectedItem = itemDropdown.getValue();
        String qtyText = quantityField.getText().trim();

        if (selectedItem == null || qtyText.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Select item and enter quantity.").show();
            return;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "Invalid quantity.").show();
            return;
        }

        for (Item item : inventory) {
            if (item.getItemName().equals(selectedItem) && item.getQuantity() >= qty) {
                double total = item.getPrice() * qty;
                cart.add(new Item(selectedItem, qty, total));
                totalAmount += total;
                totalLabel.setText(String.format("Total: ₹%.2f", totalAmount));
                quantityField.clear();
                return;
            }
        }

        new Alert(Alert.AlertType.ERROR, "Item not found or insufficient stock.").show();
    }

    @FXML
    private void handleConfirmPurchase() {
        if (cart.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Cart is empty.").show();
            return;
        }

        try (Connection conn = DBUtil.getConnection()) {
            conn.setAutoCommit(false);

            PreparedStatement billStmt = conn.prepareStatement(
                "INSERT INTO bills (client_username) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            billStmt.setString(1, username);
            billStmt.executeUpdate();

            ResultSet keys = billStmt.getGeneratedKeys();
            keys.next();
            int billId = keys.getInt(1);

            for (Item item : cart) {
                PreparedStatement itemStmt = conn.prepareStatement(
                    "INSERT INTO bill_items (bill_id, item_name, quantity, total_price) VALUES (?, ?, ?, ?)");
                itemStmt.setInt(1, billId);
                itemStmt.setString(2, item.getItemName());
                itemStmt.setInt(3, item.getQuantity());
                itemStmt.setDouble(4, item.getPrice());
                itemStmt.executeUpdate();

                PreparedStatement updateStmt = conn.prepareStatement(
                    "UPDATE inventory SET quantity = quantity - ? WHERE item_name = ?");
                updateStmt.setInt(1, item.getQuantity());
                updateStmt.setString(2, item.getItemName());
                updateStmt.executeUpdate();
            }

            conn.commit();
            new Alert(Alert.AlertType.INFORMATION, "Purchase successful!").show();
            cart.clear();
            totalAmount = 0;
            totalLabel.setText("Total: ₹0.00");
            loadInventory();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Transaction failed.").show();
        }
    }

    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/Login.fxml"));
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setScene(new Scene(root));
    }
}

