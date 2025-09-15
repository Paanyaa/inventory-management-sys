package com.pranesh.inventory.controller;

import com.pranesh.inventory.model.Seller;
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

public class SellerListController {

    @FXML private TableView<Seller> sellerTable;
    @FXML private TableColumn<Seller, String> nameCol, contactCol, emailCol;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        ObservableList<Seller> sellers = FXCollections.observableArrayList();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT name, contact, email FROM sellers")) {

            while (rs.next()) {
                sellers.add(new Seller(
                    rs.getString("name"),
                    rs.getString("contact"),
                    rs.getString("email")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        nameCol.setCellValueFactory(data -> data.getValue().nameProperty());
        contactCol.setCellValueFactory(data -> data.getValue().contactProperty());
        emailCol.setCellValueFactory(data -> data.getValue().emailProperty());
        sellerTable.setItems(sellers);
    }

    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/AdminDashboard.fxml"));
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setScene(new Scene(root));
    }
}

