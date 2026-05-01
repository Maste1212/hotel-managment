package com.hotel.model;

import javafx.beans.property.*;

public class InventoryLog {
    private final IntegerProperty id;
    private final StringProperty itemName;
    private final IntegerProperty quantityChange;
    private final StringProperty action;
    private final StringProperty timestamp;

    public InventoryLog(int id, String itemName, int quantityChange, String action, String timestamp) {
        this.id = new SimpleIntegerProperty(id);
        this.itemName = new SimpleStringProperty(itemName);
        this.quantityChange = new SimpleIntegerProperty(quantityChange);
        this.action = new SimpleStringProperty(action);
        this.timestamp = new SimpleStringProperty(timestamp);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getItemName() { return itemName.get(); }
    public StringProperty itemNameProperty() { return itemName; }

    public int getQuantityChange() { return quantityChange.get(); }
    public IntegerProperty quantityChangeProperty() { return quantityChange; }

    public String getAction() { return action.get(); }
    public StringProperty actionProperty() { return action; }

    public String getTimestamp() { return timestamp.get(); }
    public StringProperty timestampProperty() { return timestamp; }
}
