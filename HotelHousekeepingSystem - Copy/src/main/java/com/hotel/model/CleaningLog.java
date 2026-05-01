package com.hotel.model;

import javafx.beans.property.*;

public class CleaningLog {
    private final IntegerProperty id;
    private final StringProperty roomNumber;
    private final StringProperty staffName;
    private final StringProperty action;
    private final IntegerProperty durationMinutes;
    private final StringProperty timestamp;

    public CleaningLog(int id, String roomNumber, String staffName, String action, int durationMinutes, String timestamp) {
        this.id = new SimpleIntegerProperty(id);
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.staffName = new SimpleStringProperty(staffName);
        this.action = new SimpleStringProperty(action);
        this.durationMinutes = new SimpleIntegerProperty(durationMinutes);
        this.timestamp = new SimpleStringProperty(timestamp);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getRoomNumber() { return roomNumber.get(); }
    public StringProperty roomNumberProperty() { return roomNumber; }

    public String getStaffName() { return staffName.get(); }
    public StringProperty staffNameProperty() { return staffName; }

    public String getAction() { return action.get(); }
    public StringProperty actionProperty() { return action; }

    public int getDurationMinutes() { return durationMinutes.get(); }
    public IntegerProperty durationMinutesProperty() { return durationMinutes; }

    public String getTimestamp() { return timestamp.get(); }
    public StringProperty timestampProperty() { return timestamp; }
}
