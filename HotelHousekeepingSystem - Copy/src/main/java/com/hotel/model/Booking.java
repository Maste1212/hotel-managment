package com.hotel.model;

import java.time.LocalDate;

public class Booking {
    private int id;
    private String roomNumber;
    private String guestName;
    private String guestAddress;
    private String guestPhone;
    private String assignedStaff;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private String status;
    
    // International Standard Attributes
    private String guestEmail;
    private String nationality;
    private String idNumber;     // Passport or National ID
    private int adults;
    private int children;
    private double totalAmount;
    private String specialRequests;
    private boolean vipStatus;

    public Booking(int id, String roomNumber, String guestName, String guestAddress, String guestPhone, 
                   String assignedStaff, LocalDate checkIn, LocalDate checkOut, String status,
                   String guestEmail, String nationality, String idNumber, int adults, int children,
                   double totalAmount, String specialRequests, boolean vipStatus) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.guestName = guestName;
        this.guestAddress = guestAddress;
        this.guestPhone = guestPhone;
        this.assignedStaff = assignedStaff;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.status = status;
        this.guestEmail = guestEmail;
        this.nationality = nationality;
        this.idNumber = idNumber;
        this.adults = adults;
        this.children = children;
        this.totalAmount = totalAmount;
        this.specialRequests = specialRequests;
        this.vipStatus = vipStatus;
    }

    /**
     * Compatibility Constructor
     */
    public Booking(int id, String roomNumber, String guestName, String guestAddress, String guestPhone, 
                   String assignedStaff, LocalDate checkIn, LocalDate checkOut, String status) {
        this(id, roomNumber, guestName, guestAddress, guestPhone, assignedStaff, checkIn, checkOut, status,
             "N/A", "Unknown", "N/A", 1, 0, 0.0, "", false);
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public String getGuestAddress() { return guestAddress; }
    public void setGuestAddress(String guestAddress) { this.guestAddress = guestAddress; }

    public String getGuestPhone() { return guestPhone; }
    public void setGuestPhone(String guestPhone) { this.guestPhone = guestPhone; }

    public String getAssignedStaff() { return assignedStaff; }
    public void setAssignedStaff(String assignedStaff) { this.assignedStaff = assignedStaff; }

    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }

    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // International Standard Getters/Setters
    public String getGuestEmail() { return guestEmail; }
    public void setGuestEmail(String guestEmail) { this.guestEmail = guestEmail; }

    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }

    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }

    public int getAdults() { return adults; }
    public void setAdults(int adults) { this.adults = adults; }

    public int getChildren() { return children; }
    public void setChildren(int children) { this.children = children; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public String getSpecialRequests() { return specialRequests; }
    public void setSpecialRequests(String specialRequests) { this.specialRequests = specialRequests; }

    public boolean isVipStatus() { return vipStatus; }
    public void setVipStatus(boolean vipStatus) { this.vipStatus = vipStatus; }
}
