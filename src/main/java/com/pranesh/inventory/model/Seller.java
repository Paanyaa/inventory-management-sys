package com.pranesh.inventory.model;

import javafx.beans.property.SimpleStringProperty;

public class Seller {
    private final SimpleStringProperty name;
    private final SimpleStringProperty contact;
    private final SimpleStringProperty email;

    public Seller(String name, String contact, String email) {
        this.name = new SimpleStringProperty(name);
        this.contact = new SimpleStringProperty(contact);
        this.email = new SimpleStringProperty(email);
    }

    public SimpleStringProperty nameProperty() { return name; }
    public SimpleStringProperty contactProperty() { return contact; }
    public SimpleStringProperty emailProperty() { return email; }
}

