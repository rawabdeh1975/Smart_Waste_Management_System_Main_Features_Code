
package com.swms.service;

import com.swms.model.Complaint;
import com.swms.repository.ComplaintRepository;
import com.swms.exception.ComplaintException;
import com.swms.notification.NotificationService;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for managing complaints.
 * Follows Single Responsibility Principle - only handles complaint business logic.
 * Follows Dependency Inversion Principle - depends on abstractions (interfaces).
 */
public class ComplaintService {
    
    // Dependencies (injected via constructor)
    private final ComplaintRepository complaintRepository;
    private final NotificationService notificationService;
    private final PenaltyService penaltyService;
    
    // Constructor injection for Dependency Inversion
    public ComplaintService(
            ComplaintRepository complaintRepository,
            NotificationService notificationService,
            PenaltyService penaltyService) {
        if (complaintRepository == null || notificationService == null || penaltyService == null) {
            throw new IllegalArgumentException("Dependencies cannot be null");
        }
        this.complaintRepository = complaintRepository;
        this.notificationService = notificationService;
        this.penaltyService = penaltyService;
    }
    
    /**
     * Create a new citizen complaint
     */
    public Complaint createCitizenComplaint(String binId, String citizenId, 
                                           Complaint.IssueType issueType, 
                                           String description, 
                                           String photoUrl) throws ComplaintException {
        try {
            // Validate inputs
            validateInput(binId, citizenId, description);
            
            // Create complaint using builder pattern
            Complaint complaint = new Complaint.Builder(binId, citizenId, issueType, description)
                    .photoUrl(photoUrl)
                    .build();
            
            // Save to repository
            Complaint savedComplaint = complaintRepository.save(complaint);
            
            // Notify supervisor (async)
            notificationService.notifySupervisor(
                "New citizen complaint submitted",
                String.format("Complaint %s submitted for bin %s", 
                    savedComplaint.getComplaintId(), binId)
            );
            
            return savedComplaint;
            
        } catch (IllegalArgumentException e) {
            throw new ComplaintException("Invalid complaint data: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new ComplaintException("Failed to create complaint: " + e.getMessage(), e);
        }
    }
    
    /**
     * Create automatic complaint when driver confirmation fails
     */
    public Complaint createAutomaticComplaint(String binId, String driverId, String reason) {
        try {
            Complaint complaint = new Complaint.Builder(binId, "SYSTEM", 
                    Complaint.IssueType.FULL, 
                    String.format("Automatic complaint: Driver %s failed to empty bin. Reason: %s", 
                        driverId, reason))
                    .build();
            
            Complaint savedComplaint = complaintRepository.save(complaint);
            
            // Auto-assign to available technician
            assignToAvailableTechnician(savedComplaint.getComplaintId());
            
            // Notify supervisor about automatic complaint
            notificationService.notifySupervisor(
                "Automatic complaint generated",
                String.format("Automatic complaint %s generated for bin %s. Driver: %s", 
                    savedComplaint.getComplaintId(), binId, driverId)
            );
            
            return savedComplaint;
            
        } catch (Exception e) {
            // Log error but don't throw - automatic processes should be resilient
            System.err.println("Failed to create automatic complaint: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Assign complaint to technician
     */
    public void assignComplaint(String complaintId, String technicianId) throws ComplaintException {
        try {
            Complaint complaint = findComplaintById(complaintId);
            
            // Business rule: Only pending complaints can be assigned
            if (complaint.getStatus() != Complaint.ComplaintStatus.PENDING) {
                throw new ComplaintException(
                    String.format("Cannot assign complaint in %s status", complaint.getStatus())
                );
            }
            
            complaint.assignToTechnician(technicianId);
            complaintRepository.update(complaint);
            
            // Notify technician
            notificationService.notifyTechnician(
                technicianId,
                "New complaint assigned",
                String.format("Complaint %s has been assigned to you", complaintId)
            );
            
        } catch (ComplaintException e) {
            throw e;
        } catch (Exception e) {
            throw new ComplaintException("Failed to assign complaint: " + e.getMessage(), e);
        }
    }
    
    /**
     * Resolve a complaint
     */
    public void resolveComplaint(String complaintId, String resolutionDetails, 
                                boolean binWasFunctional) throws ComplaintException {
        try {
            Complaint complaint = findComplaintById(complaintId);
            
            complaint.resolve(resolutionDetails);
            complaintRepository.update(complaint);
            
            // If this was an automatic complaint and bin was functional, apply penalty
            if (complaint.getReporterId().equals("SYSTEM") && binWasFunctional) {
                // Extract driver ID from description (in real system, this would be stored separately)
                String driverId = extractDriverIdFromDescription(complaint.getDescription());
                if (driverId != null) {
                    penaltyService.applyPenalty(driverId, complaintId, 
                        "Failed to empty functional bin");
                }
            }
            
            // Notify supervisor and reporter
            notificationService.notifySupervisor(
                "Complaint resolved",
                String.format("Complaint %s has been resolved", complaintId)
            );
            
            if (!complaint.getReporterId().equals("SYSTEM")) {
                notificationService.notifyCitizen(
                    complaint.getReporterId(),
                    "Your complaint has been resolved",
                    String.format("Complaint %s for bin %s has been resolved", 
                        complaintId, complaint.getBinId())
                );
            }
            
        } catch (Exception e) {
            throw new ComplaintException("Failed to resolve complaint: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get all pending complaints (for supervisor dashboard)
     */
    public List<Complaint> getPendingComplaints() throws ComplaintException {
        try {
            return complaintRepository.findAll().stream()
                    .filter(c -> c.getStatus() == Complaint.ComplaintStatus.PENDING)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ComplaintException("Failed to retrieve pending complaints: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get complaints assigned to a specific technician
     */
    public List<Complaint> getComplaintsByTechnician(String technicianId) throws ComplaintException {
        try {
            if (technicianId == null || technicianId.trim().isEmpty()) {
                throw new IllegalArgumentException("Technician ID cannot be null or empty");
            }
            
            return complaintRepository.findAll().stream()
                    .filter(c -> technicianId.equals(c.getAssignedTo()))
                    .filter(c -> c.getStatus() == Complaint.ComplaintStatus.ASSIGNED || 
                                c.getStatus() == Complaint.ComplaintStatus.IN_PROGRESS)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ComplaintException(
                String.format("Failed to retrieve complaints for technician %s: %s", 
                    technicianId, e.getMessage()), e);
        }
    }
    
    /**
     * Get complaint statistics for reporting
     */
    public ComplaintStatistics getComplaintStatistics() throws ComplaintException {
        try {
            List<Complaint> allComplaints = complaintRepository.findAll();
            
            long total = allComplaints.size();
            long pending = allComplaints.stream()
                    .filter(c -> c.getStatus() == Complaint.ComplaintStatus.PENDING)
                    .count();
            long resolved = allComplaints.stream()
                    .filter(c -> c.getStatus() == Complaint.ComplaintStatus.RESOLVED)
                    .count();
            long automatic = allComplaints.stream()
                    .filter(c -> c.getReporterId().equals("SYSTEM"))
                    .count();
            
            return new ComplaintStatistics(total, pending, resolved, automatic);
        } catch (Exception e) {
            throw new ComplaintException("Failed to generate complaint statistics: " + e.getMessage(), e);
        }
    }
    
    // Private helper methods
    private Complaint findComplaintById(String complaintId) throws ComplaintException {
        Optional<Complaint> complaint = complaintRepository.findById(complaintId);
        if (!complaint.isPresent()) {
            throw new ComplaintException("Complaint not found with ID: " + complaintId);
        }
        return complaint.get();
    }
    
    private void validateInput(String binId, String userId, String description) {
        if (binId == null || binId.trim().isEmpty()) {
            throw new IllegalArgumentException("Bin ID cannot be null or empty");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be null or empty");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Description cannot be null or empty");
        }
        if (description.length() > 1000) {
            throw new IllegalArgumentException("Description cannot exceed 1000 characters");
        }
    }
    
    private String extractDriverIdFromDescription(String description) {
        // Simple extraction - in real system, this would be more robust
        if (description.contains("Driver")) {
            String[] parts = description.split(" ");
            for (int i = 0; i < parts.length; i++) {
                if (parts[i].equals("Driver") && i + 1 < parts.length) {
                    return parts[i + 1];
                }
            }
        }
        return null;
    }
    
    private void assignToAvailableTechnician(String complaintId) {
        // Simplified - would integrate with TechnicianService in real implementation
        try {
            // Get first available technician (mock implementation)
            String availableTechnician = "TECH-001";
            assignComplaint(complaintId, availableTechnician);
        } catch (Exception e) {
            System.err.println("Failed to auto-assign complaint: " + e.getMessage());
        }
    }
    
    // Inner class for statistics
    public static class ComplaintStatistics {
        private final long totalComplaints;
        private final long pendingComplaints;
        private final long resolvedComplaints;
        private final long automaticComplaints;
        
        public ComplaintStatistics(long total, long pending, long resolved, long automatic) {
            this.totalComplaints = total;
            this.pendingComplaints = pending;
            this.resolvedComplaints = resolved;
            this.automaticComplaints = automatic;
        }
        
        // Getters
        public long getTotalComplaints() { return totalComplaints; }
        public long getPendingComplaints() { return pendingComplaints; }
        public long getResolvedComplaints() { return resolvedComplaints; }
        public long getAutomaticComplaints() { return automaticComplaints; }
        
        public double getResolutionRate() {
            return totalComplaints > 0 ? (double) resolvedComplaints / totalComplaints * 100 : 0;
        }
        
        @Override
        public String toString() {
            return String.format(
                "Complaint Statistics: Total=%d, Pending=%d, Resolved=%d (%.1f%%), Auto=%d",
                totalComplaints, pendingComplaints, resolvedComplaints, 
                getResolutionRate(), automaticComplaints
            );
        }
    }
}