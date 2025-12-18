package com.swms.repository;

import com.swms.model.Complaint;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Complaint persistence.
 * Follows Interface Segregation Principle.
 */
public interface ComplaintRepository {
    Complaint save(Complaint complaint);
    Optional<Complaint> findById(String complaintId);
    List<Complaint> findAll();
    Complaint update(Complaint complaint);
    boolean delete(String complaintId);
    List<Complaint> findByBinId(String binId);
    List<Complaint> findByStatus(Complaint.ComplaintStatus status);
}