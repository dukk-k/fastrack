package com.example.rizky.repository;

import com.example.rizky.model.Assignment;
import com.example.rizky.model.ReportStatus;

import java.util.List;

/**
 * Kontrak repository khusus entitas Assignment petugas lapangan (ISP & DIP).
 */
public interface AssignmentRepository {
    long insertAssignment(Assignment assignment);

    Assignment findById(long assignmentId);

    Assignment findByReportId(long reportId);

    List<Assignment> findAll();

    List<Assignment> findByTechnicianId(long technicianId);

    int countActiveTasksByTechnician(long technicianId);

    void updateAssignmentStatus(long assignmentId, ReportStatus status, String repairNotes,
                                long startedAt, long completedAt);

    int countAssignments();
}
