package com.swms.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintTest {

    @Test
    void shouldCreateComplaint() {
        Complaint complaint = new Complaint.Builder(
                "BIN-1",
                "USER-1",
                Complaint.IssueType.FULL,
                "Bin is full"
        ).build();

        assertNotNull(complaint.getComplaintId());
        assertEquals(Complaint.ComplaintStatus.PENDING, complaint.getStatus());
    }

    @Test
    void shouldAssignTechnician() {
        Complaint complaint = new Complaint.Builder(
                "BIN-1",
                "USER-1",
                Complaint.IssueType.DIRTY,
                "Dirty bin"
        ).build();

        complaint.assignToTechnician("TECH-1");

        assertEquals(Complaint.ComplaintStatus.ASSIGNED, complaint.getStatus());
        assertEquals("TECH-1", complaint.getAssignedTo());
    }

    @Test
    void shouldResolveComplaint() {
        Complaint complaint = new Complaint.Builder(
                "BIN-1",
                "USER-1",
                Complaint.IssueType.BROKEN,
                "Broken bin"
        ).build();

        complaint.assignToTechnician("TECH-1");
        complaint.resolve("Fixed");

        assertEquals(Complaint.ComplaintStatus.RESOLVED, complaint.getStatus());
        assertNotNull(complaint.getResolvedAt());
    }

    @Test
    void shouldRejectComplaint() {
        Complaint complaint = new Complaint.Builder(
                "BIN-1",
                "USER-1",
                Complaint.IssueType.OTHER,
                "Invalid issue"
        ).build();

        complaint.reject("Not valid");

        assertEquals(Complaint.ComplaintStatus.REJECTED, complaint.getStatus());
    }
}
