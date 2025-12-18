package com.swms.service;

/**
 * Penalty service interface.
 */
public interface PenaltyService {
    void applyPenalty(String driverId, String complaintId, String reason);
    double getTotalPenalties(String driverId);
    void waivePenalty(String penaltyId, String reason);
}