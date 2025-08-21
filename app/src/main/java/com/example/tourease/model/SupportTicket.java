package com.example.tourease.model;

import java.util.Date;

public class SupportTicket {
    private String category;
    private String priority;
    private String subject;
    private String description;
    private Date createdAt;
    private String status;

    public SupportTicket(String category, String priority, String subject, String description) {
        this.category = category;
        this.priority = priority;
        this.subject = subject;
        this.description = description;
        this.createdAt = new Date();
        this.status = "Open";
    }

    // Getters and setters
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}