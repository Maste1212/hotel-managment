package com.hotel.model;

import javafx.beans.property.*;

public class MaintenanceLog {
    private final IntegerProperty id;
    private final StringProperty roomNumber;
    private final StringProperty issue;
    private final StringProperty status;

    public MaintenanceLog(int id, String roomNumber, String issue, String status) {
        this.id = new SimpleIntegerProperty(id);
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.issue = new SimpleStringProperty(issue);
        this.status = new SimpleStringProperty(status);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getRoomNumber() { return roomNumber.get(); }
    public StringProperty roomNumberProperty() { return roomNumber; }
    public void setRoomNumber(String rn) { this.roomNumber.set(rn); }

    public String getIssue() { return issue.get(); }
    public StringProperty issueProperty() { return issue; }
    public void setIssue(String is) { this.issue.set(is); }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
    public void setStatus(String st) { this.status.set(st); }
}
