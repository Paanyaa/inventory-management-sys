package com.pranesh.inventory.model;

import javafx.beans.property.*;

public class BillSummary {
    private final SimpleStringProperty username;
    private final SimpleStringProperty items;
    private final SimpleDoubleProperty total;

    public BillSummary(String username, String items, double total) {
        this.username = new SimpleStringProperty(username);
        this.items = new SimpleStringProperty(items);
        this.total = new SimpleDoubleProperty(total);
    }

    public SimpleStringProperty usernameProperty() { return username; }
    public SimpleStringProperty itemsProperty() { return items; }
    public SimpleDoubleProperty totalProperty() { return total; }
}

