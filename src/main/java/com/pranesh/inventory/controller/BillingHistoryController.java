package com.pranesh.inventory.controller;

import com.pranesh.inventory.model.BillSummary;
import com.pranesh.inventory.util.DBUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import java.sql.*;

public class BillingHistoryController {

    @FXML private TableView<BillSummary> billingTable;
    @FXML private TableColumn<BillSummary, String> userCol;
    @FXML private TableColumn<BillSummary, String> itemsCol;
    @FXML private TableColumn<BillSummary, Double> totalCol;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        ObservableList<BillSummary> bills = FXCollections.observableArrayList();

        String query = "SELECT b.client_username, " +
                       "GROUP_CONCAT(CONCAT(i.item_name, ' x', i.quantity) SEPARATOR ', ') AS items, " +
                       "SUM(i.total_price) AS total " +
                       "FROM bills b " +
                       "JOIN bill_items i ON b.bill_id = i.bill_id " +
                       "GROUP BY b.bill_id";

        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                bills.add(new BillSummary(
                    rs.getString("client_username"),
                    rs.getString("items"),
                    rs.getDouble("total")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        userCol.setCellValueFactory(data -> data.getValue().usernameProperty());
        itemsCol.setCellValueFactory(data -> data.getValue().itemsProperty());
        totalCol.setCellValueFactory(data -> data.getValue().totalProperty().asObject());
        billingTable.setItems(bills);
    }

    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/AdminDashboard.fxml"));
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setScene(new Scene(root));
    }
}

