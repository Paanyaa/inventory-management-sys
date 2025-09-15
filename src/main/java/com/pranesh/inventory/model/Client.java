package com.pranesh.inventory.model;

import javafx.beans.property.SimpleStringProperty;

public class Client {
    private final SimpleStringProperty username;
    private final SimpleStringProperty gmail;
    private final SimpleStringProperty phone_no;
    private final SimpleStringProperty address;

    public Client(String username, String gmail, String phone_no, String address) {
        this.username = new SimpleStringProperty(username);
        this.gmail = new SimpleStringProperty(gmail);
        this.phone_no = new SimpleStringProperty(phone_no);
        this.address = new SimpleStringProperty(address);
    }

    // Getters
    public String getUsername() { return username.get(); }
    public String getGmail() { return gmail.get(); }
    public String getPhone_no() { return phone_no.get(); }
    public String getAddress() { return address.get(); }

    // Property accessors for TableView binding
    public SimpleStringProperty usernameProperty() { return username; }
    public SimpleStringProperty gmailProperty() { return gmail; }
    public SimpleStringProperty phoneProperty() { return phone_no; }
    public SimpleStringProperty addressProperty() { return address; }
}

