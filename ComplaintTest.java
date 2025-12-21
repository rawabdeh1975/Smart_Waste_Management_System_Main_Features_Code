package com.swms.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ComplaintTest {

    private Complaint createValidComplaint() {
        return new Complaint.Builder(
                "BIN-123",
                "USER-456",
                Complaint.IssueType.FULL,
                "Bin is completely full"
        ).build();
    }

    // ---------- Builder & Validation ----------

    @Test
    void shouldCreateComplaintWithValidData() {
        Complaint complaint = createValidComplaint();

        assertNotNull(complaint.getComplaintId());
        assertEquals("BIN-123", complaint.getBinId());
        assertEquals("USER-456", complaint.getReporterId());
        assertEquals(Complaint.IssueType.FULL, complaint.getIssueType());
        assertEquals("Bin is completely full", complaint.getDescription());
        assertEquals(Complaint.ComplaintStatus.PENDING, complaint.getStatus());
        assertNotNull(complaint.getCreatedAt());
    }

    @Test
    void shouldThrowExceptionWhenBinIdIsEmpty() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Complaint.Builder(
                        "",
                        "USER-1",
                        Complaint.IssueType.DIRTY,
                        "Dirty bin"
                ).build()
        );

        assertEquals("Bin ID cannot be null or empty", ex.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenDescriptionTooLong() {
        String longDescription = "a".repeat(1001);

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> new Complaint.Builder(
                        "BIN-1",
                        "USER-1",
                        Complaint.IssueType.OTHER,
                        longDescription
                ).build()
        );

        assertEquals("Description cannot exceed 1000 characters", ex.getMessage());
    }

    // ---------- Assign Technician ----------

    @Test
    void shouldAssignTechnicianWhenStatusIsPending() {
        Complaint complaint = createValidComplaint();

        complaint.assignToTechnician("TECH-1");

        assertEquals(Complaint.ComplaintStatus.ASSIGNED, complaint.getStatus());
        assertEquals("TECH-1", complaint.getAssignedTo());
    }

    @Test
    void shouldFailAssignWhenStatusIsNotPending() {
        Complaint complaint = new Complaint.Builder(
                "BIN-1",
                "USER-1",
                Complaint.IssueType.BROKEN,
                "Broken bin"
        ).status(Complaint.ComplaintStatus.RESOLVED)
         .build();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> complaint.assignToTechnician("TECH-1")
        );

        assertTrue(ex.getMessage().contains("Must be PENDING"));
    }

    // ---------- Resolve Complaint ----------

    @Test
    void shouldResolveWhenStatusIsAssigned() {
        Complaint complaint = createValidComplaint();
        complaint.assignToTechnician("TECH-1");

        complaint.resolve("Bin emptied successfully");

        assertEquals(Complaint.ComplaintStatus.RESOLVED, complaint.getStatus());
        assertEquals("Bin emptied successfully", complaint.getResolutionDetails());
        assertNotNull(complaint.getResolvedAt());
        assertTrue(complaint.getResolvedAt().isBefore(LocalDateTime.now().plusSeconds(1)));
    }

    @Test
    void shouldFailResolveWhenStatusIsPending() {
        Complaint complaint = createValidComplaint();

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> complaint.resolve("Done")
        );

        assertTrue(ex.getMessage().contains("Must be ASSIGNED or IN_PROGRESS"));
    }

    // ---------- Reject Complaint ----------

    @Test
    void shouldRejectWhenStatusIsPending() {
        Complaint complaint = createValidComplaint();

        complaint.reject("Invalid complaint");

        assertEquals(Complaint.ComplaintStatus.REJECTED, complaint.getStatus());
        assertEquals("REJECTED: Invalid complaint", complaint.getResolutionDetails());
    }

    @Test
    void shouldFailRejectWhenStatusIsNotPending() {
        Complaint complaint = createValidComplaint();
        complaint.assignToTechnician("TECH-1");

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> complaint.reject("Not acceptable")
        );

        assertTrue(ex.getMessage().contains("Must be PENDING"));
    }

    // ---------- Argument Validation ----------

    @Test
    void shouldFailAssignWhenTechnicianIdIsBlank() {
        Complaint complaint = createValidComplaint();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> complaint.assignToTechnician(" ")
        );

        assertEquals("Technician ID cannot be null or empty", ex.getMessage());
    }

    @Test
    void shouldFailResolveWhenResolutionIsEmpty() {
        Complaint complaint = createValidComplaint();
        complaint.assignToTechnician("TECH-1");

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> complaint.resolve("")
        );

        assertEquals("Resolution details cannot be null or empty", ex.getMessage());
    }
}
