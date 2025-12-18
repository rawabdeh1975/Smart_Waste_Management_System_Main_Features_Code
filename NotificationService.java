package com.swms.notification;

/**
 * Notification service interface.
 * Follows Dependency Inversion Principle.
 */
public interface NotificationService {
    void notifySupervisor(String title, String message);
    void notifyTechnician(String technicianId, String title, String message);
    void notifyCitizen(String citizenId, String title, String message);
    void notifyDriver(String driverId, String title, String message);
}