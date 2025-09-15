package com.pranesh.inventory.controller;

import com.pranesh.inventory.model.Client;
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

public class ClientDetailsController {

    @FXML private TableView<Client> clientTable;
    @FXML private TableColumn<Client, String> usernameCol, gmailCol, phone_noCol, addressCol;
    @FXML private Button backButton;

    @FXML
    public void initialize() {
        ObservableList<Client> clients = FXCollections.observableArrayList();
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT username, gmail, phone_no, address FROM users")) {

            while (rs.next()) {
                clients.add(new Client(
                    rs.getString("username"),
                    rs.getString("gmail"),
                    rs.getString("phone_no"),
                    rs.getString("address")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        usernameCol.setCellValueFactory(data -> data.getValue().usernameProperty());
        gmailCol.setCellValueFactory(data -> data.getValue().gmailProperty());
        phone_noCol.setCellValueFactory(data -> data.getValue().phoneProperty());
        addressCol.setCellValueFactory(data -> data.getValue().addressProperty());
        clientTable.setItems(clients);
    }

    @FXML
    private void handleBack() throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("/com/pranesh/inventory/view/AdminDashboard.fxml"));
        Stage stage = (Stage) backButton.getScene().getWindow();
        stage.setScene(new Scene(root));
    }
}

