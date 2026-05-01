package com.hotel.model;

import javafx.beans.property.*;

public class StaffRequest {
    private final IntegerProperty id;
    private final StringProperty staffName;
    private final StringProperty category;
    private final StringProperty message;
    private final StringProperty adminResponse;
    private final StringProperty status;
    private final StringProperty senderRole;
    private final StringProperty recipientRole;
    private final StringProperty createdAt;
    private final StringProperty handledBy;
    private final StringProperty feedback;
    private final IntegerProperty rating;

    public StaffRequest(int id, String staffName, String category, String message, String adminResponse, String status, String createdAt, String senderRole, String recipientRole, String handledBy, String feedback, int rating) {
        this.id = new SimpleIntegerProperty(id);
        this.staffName = new SimpleStringProperty(staffName);
        this.category = new SimpleStringProperty(category);
        this.message = new SimpleStringProperty(message);
        this.adminResponse = new SimpleStringProperty(adminResponse);
        this.status = new SimpleStringProperty(status);
        this.createdAt = new SimpleStringProperty(createdAt);
        this.senderRole = new SimpleStringProperty(senderRole);
        this.recipientRole = new SimpleStringProperty(recipientRole);
        this.handledBy = new SimpleStringProperty(handledBy);
        this.feedback = new SimpleStringProperty(feedback);
        this.rating = new SimpleIntegerProperty(rating);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getStaffName() { return staffName.get(); }
    public StringProperty staffNameProperty() { return staffName; }

    public String getCategory() { return category.get(); }
    public StringProperty categoryProperty() { return category; }

    public String getMessage() { return message.get(); }
    public StringProperty messageProperty() { return message; }

    public String getAdminResponse() { return adminResponse.get(); }
    public StringProperty adminResponseProperty() { return adminResponse; }
    public void setAdminResponse(String response) { this.adminResponse.set(response); }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
    public void setStatus(String status) { this.status.set(status); }

    public String getCreatedAt() { return createdAt.get(); }
    public StringProperty createdAtProperty() { return createdAt; }

    public String getSenderRole() { return senderRole.get(); }
    public StringProperty senderRoleProperty() { return senderRole; }

    public String getRecipientRole() { return recipientRole.get(); }
    public StringProperty recipientRoleProperty() { return recipientRole; }

    public String getHandledBy() { return handledBy.get(); }
    public StringProperty handledByProperty() { return handledBy; }

    public String getFeedback() { return feedback.get(); }
    public StringProperty feedbackProperty() { return feedback; }

    public int getRating() { return rating.get(); }
    public IntegerProperty ratingProperty() { return rating; }
}
