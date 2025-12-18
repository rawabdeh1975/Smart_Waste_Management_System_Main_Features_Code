// Complaint.java
package com.swms.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a complaint in the system.
 * Follows Single Responsibility Principle - only manages complaint data.
 */
public class Complaint {
    private final String complaintId;
    private final String binId;
    private final String reporterId;
    private final IssueType issueType;
    private final String description;
    private ComplaintStatus status;
    private final LocalDateTime createdAt;
    private String assignedTo; // Technician ID
    private LocalDateTime resolvedAt;
    private String resolutionDetails;
    private String photoUrl; // Optional photo attachment
    
    public enum IssueType {
        FULL, BROKEN, DIRTY, MISSING, OTHER
    }
    
    public enum ComplaintStatus {
        DRAFT, PENDING, ASSIGNED, IN_PROGRESS, RESOLVED, REJECTED, CLOSED
    }
    
    // Private constructor to enforce builder pattern
    private Complaint(Builder builder) {
        this.complaintId = builder.complaintId;
        this.binId = builder.binId;
        this.reporterId = builder.reporterId;
        this.issueType = builder.issueType;
        this.description = builder.description;
        this.status = builder.status;
        this.createdAt = builder.createdAt;
        this.assignedTo = builder.assignedTo;
        this.resolvedAt = builder.resolvedAt;
        this.resolutionDetails = builder.resolutionDetails;
        this.photoUrl = builder.photoUrl;
        
        validateComplaint();
    }
    
    private void validateComplaint() {
        if (complaintId == null || complaintId.trim().isEmpty()) {
            throw new IllegalArgumentException("Complaint ID cannot be null or empty");
        }
        if (binId == null || binId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bin ID cannot be null or empty");
        }
        if (reporterId == null || reporterId.trim().isEmpty()) {
            throw new IllegalArgumentException("Reporter ID cannot be null or empty");
        }
        if (issueType == null) {
            throw new IllegalArgumentException("Issue type cannot be null");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }
        if (description.length() > 1000) {
            throw new IllegalArgumentException("Description cannot exceed 1000 characters");
        }
    }
    
    // Business methods
    public void assignToTechnician(String technicianId) {
        if (technicianId == null || technicianId.trim().isEmpty()) {
            throw new IllegalArgumentException("Technician ID cannot be null or empty");
        }
        if (this.status != ComplaintStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot assign complaint in %s status. Must be PENDING.", this.status)
            );
        }
        this.assignedTo = technicianId;
        this.status = ComplaintStatus.ASSIGNED;
    }
    
    public void resolve(String resolutionDetails) {
        if (resolutionDetails == null || resolutionDetails.trim().isEmpty()) {
            throw new IllegalArgumentException("Resolution details cannot be null or empty");
        }
        if (this.status != ComplaintStatus.ASSIGNED && this.status != ComplaintStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                String.format("Cannot resolve complaint in %s status. Must be ASSIGNED or IN_PROGRESS.", this.status)
            );
        }
        this.resolutionDetails = resolutionDetails;
        this.resolvedAt = LocalDateTime.now();
        this.status = ComplaintStatus.RESOLVED;
    }
    
    public void reject(String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Rejection reason cannot be null or empty");
        }
        if (this.status != ComplaintStatus.PENDING) {
            throw new IllegalStateException(
                String.format("Cannot reject complaint in %s status. Must be PENDING.", this.status)
            );
        }
        this.resolutionDetails = "REJECTED: " + reason;
        this.status = ComplaintStatus.REJECTED;
    }
    
    // Getters (no setters for immutability except for status changes)
    public String getComplaintId() { return complaintId; }
    public String getBinId() { return binId; }
    public String getReporterId() { return reporterId; }
    public IssueType getIssueType() { return issueType; }
    public String getDescription() { return description; }
    public ComplaintStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getAssignedTo() { return assignedTo; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getResolutionDetails() { return resolutionDetails; }
    public String getPhotoUrl() { return photoUrl; }
    
    // Builder Pattern for creating complaints
    public static class Builder {
        private String complaintId;
        private String binId;
        private String reporterId;
        private IssueType issueType;
        private String description;
        private ComplaintStatus status = ComplaintStatus.PENDING;
        private LocalDateTime createdAt = LocalDateTime.now();
        private String assignedTo;
        private LocalDateTime resolvedAt;
        private String resolutionDetails;
        private String photoUrl;
        
        public Builder(String binId, String reporterId, IssueType issueType, String description) {
            this.complaintId = "CMP-" + UUID.randomUUID().toString().substring(0, 8);
            this.binId = binId;
            this.reporterId = reporterId;
            this.issueType = issueType;
            this.description = description;
        }
        
        public Builder complaintId(String complaintId) {
            this.complaintId = complaintId;
            return this;
        }
        
        public Builder status(ComplaintStatus status) {
            this.status = status;
            return this;
        }
        
        public Builder assignedTo(String assignedTo) {
            this.assignedTo = assignedTo;
            return this;
        }
        
        public Builder photoUrl(String photoUrl) {
            this.photoUrl = photoUrl;
            return this;
        }
        
        public Complaint build() {
            return new Complaint(this);
        }
    }
    
    @Override
    public String toString() {
        return String.format(
            "Complaint[ID=%s, Bin=%s, Type=%s, Status=%s, Created=%s]",
            complaintId, binId, issueType, status, createdAt
        );
    }
}