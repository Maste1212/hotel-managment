package com.hotel.model;

import javafx.beans.property.*;

public class Room {
    private final IntegerProperty id;
    private final StringProperty roomNumber;
    private final StringProperty status;
    private final StringProperty occupancy;
    private final StringProperty assignedStaff;
    
    // Existing Extended Attributes
    private final StringProperty roomType;
    private final IntegerProperty floor;
    private final StringProperty bedType;
    private final StringProperty view;
    private final BooleanProperty smoking;
    private final DoubleProperty price;
    private final StringProperty lastCleaned;

    // International Standard Attributes
    private final StringProperty amenities;       // e.g. "WiFi, AC, TV, Mini-bar"
    private final IntegerProperty maxOccupancy;    // Max people
    private final StringProperty roomSize;        // e.g. "35 sqm"
    private final BooleanProperty accessible;     // Wheelchair access
    private final StringProperty condition;       // Excellent, Good, Fair

    public Room(int id, String roomNumber, String status, String occupancy, String assignedStaff,
                String roomType, int floor, String bedType, String view, boolean smoking, 
                double price, String lastCleaned, String amenities, int maxOccupancy, 
                String roomSize, boolean accessible, String condition) {
        this.id = new SimpleIntegerProperty(id);
        this.roomNumber = new SimpleStringProperty(roomNumber);
        this.status = new SimpleStringProperty(status);
        this.occupancy = new SimpleStringProperty(occupancy);
        this.assignedStaff = new SimpleStringProperty(assignedStaff);
        
        this.roomType = new SimpleStringProperty(roomType);
        this.floor = new SimpleIntegerProperty(floor);
        this.bedType = new SimpleStringProperty(bedType);
        this.view = new SimpleStringProperty(view);
        this.smoking = new SimpleBooleanProperty(smoking);
        this.price = new SimpleDoubleProperty(price);
        this.lastCleaned = new SimpleStringProperty(lastCleaned);

        this.amenities = new SimpleStringProperty(amenities);
        this.maxOccupancy = new SimpleIntegerProperty(maxOccupancy);
        this.roomSize = new SimpleStringProperty(roomSize);
        this.accessible = new SimpleBooleanProperty(accessible);
        this.condition = new SimpleStringProperty(condition);
    }

    /**
     * Legacy constructor for backward compatibility.
     */
    public Room(int id, String roomNumber, String status, String occupancy, String assignedStaff) {
        this(id, roomNumber, status, occupancy, assignedStaff, "Standard", 1, "Queen", "None", false, 0.0, "", "", 2, "", false, "Excellent");
    }

    // Existing Getters/Setters ...
    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public String getRoomNumber() { return roomNumber.get(); }
    public StringProperty roomNumberProperty() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber.set(roomNumber); }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
    public void setStatus(String status) { this.status.set(status); }

    public String getOccupancy() { return occupancy.get(); }
    public StringProperty occupancyProperty() { return occupancy; }
    public void setOccupancy(String occupancy) { this.occupancy.set(occupancy); }

    public String getAssignedStaff() { return assignedStaff.get(); }
    public StringProperty assignedStaffProperty() { return assignedStaff; }
    public void setAssignedStaff(String assignedStaff) { this.assignedStaff.set(assignedStaff); }

    public String getRoomType() { return roomType.get(); }
    public StringProperty roomTypeProperty() { return roomType; }
    public void setRoomType(String roomType) { this.roomType.set(roomType); }

    public int getFloor() { return floor.get(); }
    public IntegerProperty floorProperty() { return floor; }
    public void setFloor(int floor) { this.floor.set(floor); }

    public String getBedType() { return bedType.get(); }
    public StringProperty bedTypeProperty() { return bedType; }
    public void setBedType(String bedType) { this.bedType.set(bedType); }

    public String getView() { return view.get(); }
    public StringProperty viewProperty() { return view; }
    public void setView(String view) { this.view.set(view); }

    public boolean isSmoking() { return smoking.get(); }
    public BooleanProperty smokingProperty() { return smoking; }
    public void setSmoking(boolean smoking) { this.smoking.set(smoking); }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }
    public void setPrice(double price) { this.price.set(price); }

    public String getLastCleaned() { return lastCleaned.get(); }
    public StringProperty lastCleanedProperty() { return lastCleaned; }
    public void setLastCleaned(String lastCleaned) { this.lastCleaned.set(lastCleaned); }

    // New International Standard Getters/Setters
    public String getAmenities() { return amenities.get(); }
    public StringProperty amenitiesProperty() { return amenities; }
    public void setAmenities(String amenities) { this.amenities.set(amenities); }

    public int getMaxOccupancy() { return maxOccupancy.get(); }
    public IntegerProperty maxOccupancyProperty() { return maxOccupancy; }
    public void setMaxOccupancy(int maxOccupancy) { this.maxOccupancy.set(maxOccupancy); }

    public String getRoomSize() { return roomSize.get(); }
    public StringProperty roomSizeProperty() { return roomSize; }
    public void setRoomSize(String roomSize) { this.roomSize.set(roomSize); }

    public boolean isAccessible() { return accessible.get(); }
    public BooleanProperty accessibleProperty() { return accessible; }
    public void setAccessible(boolean accessible) { this.accessible.set(accessible); }

    public String getCondition() { return condition.get(); }
    public StringProperty conditionProperty() { return condition; }
    public void setCondition(String condition) { this.condition.set(condition); }
}
