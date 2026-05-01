package com.hotel.model;

import javafx.beans.property.*;

public class GuestRequest {
    private final IntegerProperty id;
    private final StringProperty roomNumber;
    private final StringProperty request;
    private final StringProperty status;

    public GuestRequest(int id, String roomNumber, String request, String status) {
        this.id = new SimpleIntegerProperty(id);
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.request = new SimpleStringProperty(request);
        this.status = new SimpleStringProperty(status);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getRoomNumber() { return roomNumber.get(); }
    public StringProperty roomNumberProperty() { return roomNumber; }

    public String getRequest() { return request.get(); }
    public StringProperty requestProperty() { return request; }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
}
