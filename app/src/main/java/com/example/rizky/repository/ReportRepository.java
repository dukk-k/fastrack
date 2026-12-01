package com.example.rizky.repository;

import com.example.rizky.model.Report;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatus;

import java.util.List;

/**
 * Kontrak repository khusus entitas Report dan ReportHistory (ISP & DIP).
 */
public interface ReportRepository {
    long insertReport(Report report);

    Report findById(long reportId);

    List<Report> findAll();

    List<Report> findByReporterId(long reporterId);

    List<Report> findByStatus(ReportStatus status);

    void updateReportStatus(long reportId, ReportStatus status, String rejectionReason,
                            String repairNotes, long technicianId, String technicianName, long updatedAt);

    void addHistory(ReportHistory history);

    List<ReportHistory> findHistoryByReportId(long reportId);

    int countReports();
}
