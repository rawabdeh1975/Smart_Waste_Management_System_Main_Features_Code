
package com.swms.demo;

import com.swms.model.Complaint;
import com.swms.service.ComplaintService;
import com.swms.exception.ComplaintException;
import com.swms.repository.InMemoryComplaintRepository;
import com.swms.notification.ConsoleNotificationService;
import com.swms.service.MockPenaltyService;

/**
 * Demonstration of the Complaint system in action.
 */
public class SWMSDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Smart Waste Management System - Complaint Demo ===\n");
        
        try {
            // Initialize dependencies
            InMemoryComplaintRepository repository = new InMemoryComplaintRepository();
            ConsoleNotificationService notificationService = new ConsoleNotificationService();
            MockPenaltyService penaltyService = new MockPenaltyService();
            
            // Create service with dependencies
            ComplaintService complaintService = new ComplaintService(
                repository, notificationService, penaltyService
            );
            
            // Demo 1: Citizen submits complaint
            System.out.println("1. Citizen submitting complaint...");
            Complaint citizenComplaint = complaintService.createCitizenComplaint(
                "BIN-123", 
                "CIT-001", 
                Complaint.IssueType.FULL, 
                "Bin has been overflowing for 2 days, creating hygiene issues.",
                null
            );
            System.out.println("Created: " + citizenComplaint);
            
            // Demo 2: System generates automatic complaint
            System.out.println("\n2. System generating automatic complaint...");
            Complaint autoComplaint = complaintService.createAutomaticComplaint(
                "BIN-456",
                "DRV-001",
                "Driver confirmed empty but sensor shows 95% full"
            );
            System.out.println("Auto-created: " + autoComplaint);
            
            // Demo 3: Assign complaint to technician
            System.out.println("\n3. Supervisor assigning complaint...");
            complaintService.assignComplaint(citizenComplaint.getComplaintId(), "TECH-001");
            System.out.println("Assigned complaint to TECH-001");
            
            // Demo 4: Resolve complaint (no penalty)
            System.out.println("\n4. Technician resolving complaint...");
            complaintService.resolveComplaint(
                citizenComplaint.getComplaintId(),
                "Bin was actually empty, sensor malfunction. Replaced sensor.",
                false // binWasFunctional = false (sensor faulty)
            );
            System.out.println("Complaint resolved - no penalty applied");
            
            // Demo 5: Resolve automatic complaint (with penalty)
            System.out.println("\n5. Resolving automatic complaint...");
            complaintService.assignComplaint(autoComplaint.getComplaintId(), "TECH-002");
            complaintService.resolveComplaint(
                autoComplaint.getComplaintId(),
                "Bin was functional and full. Driver did not empty properly.",
                true // binWasFunctional = true
            );
            System.out.println("Automatic complaint resolved - penalty applied to driver");
            
            // Demo 6: Show statistics
            System.out.println("\n6. Complaint Statistics:");
            ComplaintService.ComplaintStatistics stats = complaintService.getComplaintStatistics();
            System.out.println(stats);
            
            // Demo 7: Error handling demonstration
            System.out.println("\n7. Error handling demonstration:");
            try {
                complaintService.createCitizenComplaint("", "CIT-002", 
                    Complaint.IssueType.BROKEN, "Test", null);
            } catch (ComplaintException e) {
                System.out.println("Error caught: " + e.getMessage());
                System.out.println("User-friendly message: " + e.getUserFriendlyMessage());
            }
            
        } catch (Exception e) {
            System.err.println("Demo failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\n=== Demo Complete ===");
    }
}

// Supporting mock implementations
class InMemoryComplaintRepository implements com.swms.repository.ComplaintRepository {
    // Implementation would store complaints in memory
    // (Omitted for brevity but would implement all interface methods)
}

class ConsoleNotificationService implements com.swms.notification.NotificationService {
    @Override
    public void notifySupervisor(String title, String message) {
        System.out.println("[NOTIFY SUPERVISOR] " + title + ": " + message);
    }
    
    @Override
    public void notifyTechnician(String technicianId, String title, String message) {
        System.out.println("[NOTIFY TECH " + technicianId + "] " + title + ": " + message);
    }
    
    @Override
    public void notifyCitizen(String citizenId, String title, String message) {
        System.out.println("[NOTIFY CITIZEN " + citizenId + "] " + title + ": " + message);
    }
    
    @Override
    public void notifyDriver(String driverId, String title, String message) {
        System.out.println("[NOTIFY DRIVER " + driverId + "] " + title + ": " + message);
    }
}

class MockPenaltyService implements com.swms.service.PenaltyService {
    @Override
    public void applyPenalty(String driverId, String complaintId, String reason) {
        System.out.println("[PENALTY APPLIED] Driver: " + driverId + 
            ", Complaint: " + complaintId + ", Reason: " + reason);
    }
    
    @Override
    public double getTotalPenalties(String driverId) {
        return 0.0;
    }
    
    @Override
    public void waivePenalty(String penaltyId, String reason) {
        System.out.println("[PENALTY WAIVED] ID: " + penaltyId + ", Reason: " + reason);
    }
}