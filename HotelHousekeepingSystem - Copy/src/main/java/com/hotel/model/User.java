package com.hotel.model;

public class User {
    private int id;
    private String username;
    private String role;
    
    // Professional Employee Attributes
    private String fullName;
    private String email;
    private String phone;
    private String employeeId;
    private String shift;          // Morning, Evening, Night
    private String specialization; // Cleaning, Maintenance, Supervisor
    private double salary;
    private String joiningDate;

    public User(int id, String username, String role, String fullName, String email, String phone, 
                String employeeId, String shift, String specialization, double salary, String joiningDate) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.employeeId = employeeId;
        this.shift = shift;
        this.specialization = specialization;
        this.salary = salary;
        this.joiningDate = joiningDate;
    }

    /**
     * Compatibility Constructor
     */
    public User(int id, String username, String role) {
        this(id, username, role, username, "N/A", "N/A", "EMP-" + id, "Morning", "General", 0.0, "");
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }

    public String getJoiningDate() { return joiningDate; }
    public void setJoiningDate(String joiningDate) { this.joiningDate = joiningDate; }
}
