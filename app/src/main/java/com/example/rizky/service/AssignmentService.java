package com.example.rizky.service;

import com.example.rizky.model.Assignment;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.Technician;
import com.example.rizky.model.User;
import com.example.rizky.repository.AssignmentRepository;
import com.example.rizky.repository.ReportRepository;
import com.example.rizky.repository.UserRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Service penugasan petugas lapangan dan pembaruan progres perbaikan (SRP & DIP).
 */
public class AssignmentService {
    private final AssignmentRepository assignmentRepository;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             ReportRepository reportRepository,
                             UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;
    }

    public List<Technician> getTechnicians() {
        return userRepository.findAllTechnicians();
    }

    public int getActiveTaskCount(long technicianId) {
        return assignmentRepository.countActiveTasksByTechnician(technicianId);
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public List<Assignment> getAssignmentsForTechnician(long technicianId) {
        if (technicianId <= 0) {
            return Collections.emptyList();
        }
        return assignmentRepository.findByTechnicianId(technicianId);
    }

    public Assignment getAssignmentById(long assignmentId) {
        return assignmentRepository.findById(assignmentId);
    }

    public Assignment getAssignmentByReportId(long reportId) {
        return assignmentRepository.findByReportId(reportId);
    }

    public List<Assignment> filterAssignments(List<Assignment> source, String filterKey) {
        String key = filterKey == null ? "semua" : filterKey.trim().toLowerCase(Locale.ROOT);
        if ("semua".equals(key)) {
            return new ArrayList<>(source);
        }
        List<Assignment> result = new ArrayList<>();
        for (Assignment item : source) {
            ReportStatus status = item.getStatus();
            if ("menunggu".equals(key) && status == ReportStatus.ASSIGNED) {
                result.add(item);
            } else if ("dikerjakan".equals(key) && status == ReportStatus.IN_PROGRESS) {
                result.add(item);
            } else if ("selesai".equals(key) && status == ReportStatus.COMPLETED) {
                result.add(item);
            }
        }
        return result;
    }

    public Assignment assignTechnician(long reportId, long technicianId, User admin, String adminNotes) {
        if (admin == null || !admin.canManageReports()) {
            throw new SecurityException("Hanya admin yang dapat menugaskan petugas.");
        }
        Report report = reportRepository.findById(reportId);
        if (report == null) {
            throw new IllegalArgumentException("Laporan tidak ditemukan.");
        }
        if (report.getStatus() == ReportStatus.REJECTED) {
            throw new IllegalStateException("Laporan yang ditolak tidak dapat ditugaskan.");
        }
        if (report.getStatus() != ReportStatus.ACCEPTED) {
            throw new IllegalStateException("Laporan harus berstatus Diterima sebelum ditugaskan ke petugas.");
        }
        User target = userRepository.findById(technicianId);
        if (!(target instanceof Technician)) {
            throw new IllegalArgumentException("Petugas yang dipilih tidak valid.");
        }

        long now = System.currentTimeMillis();
        int nextSeq = assignmentRepository.countAssignments() + 1;
        String taskCode = String.format(Locale.US, "TGS-%03d", nextSeq);

        String notes = (adminNotes != null && !adminNotes.trim().isEmpty())
                ? adminNotes.trim()
                : "Mohon lakukan pemeriksaan dan perbaikan sesuai SOP lapangan.";

        Assignment assignment = new Assignment();
        assignment.setTaskCode(taskCode);
        assignment.setReportId(reportId);
        assignment.setReportCode(report.getReportCode());
        assignment.setReportTitle(report.getTitle());
        assignment.setReportCategory(report.getCategory());
        assignment.setReportLocation(report.getLocation());
        assignment.setReportDescription(report.getDescription());
        assignment.setReportPhotoPath(report.getPhotoPath());
        assignment.setReportPriority(report.getPriority());
        assignment.setTechnicianId(target.getId());
        assignment.setTechnicianName(target.getFullName());
        assignment.setAdminId(admin.getId());
        assignment.setAdminName(admin.getFullName());
        assignment.setAdminNotes(notes);
        assignment.setStatus(ReportStatus.ASSIGNED);
        assignment.setAssignedAt(now);

        long assignmentId = assignmentRepository.insertAssignment(assignment);
        assignment.setId(assignmentId);

        reportRepository.updateReportStatus(
                reportId,
                ReportStatus.ASSIGNED,
                null,
                null,
                target.getId(),
                target.getFullName(),
                now
        );
        reportRepository.addHistory(new ReportHistory(
                0,
                reportId,
                ReportStatus.ASSIGNED,
                admin.getFullName(),
                "Ditugaskan kepada petugas " + target.getFullName() + ". Catatan: " + notes,
                now
        ));
        return assignment;
    }

    public Assignment startWork(long assignmentId, User technician) {
        if (technician == null || !technician.canHandleAssignments()) {
            throw new SecurityException("Hanya petugas lapangan yang dapat memulai pengerjaan.");
        }
        Assignment assignment = assignmentRepository.findById(assignmentId);
        if (assignment == null) {
            throw new IllegalArgumentException("Tugas tidak ditemukan.");
        }
        if (assignment.getTechnicianId() != technician.getId()) {
            throw new SecurityException("Anda tidak berhak mengakses tugas petugas lain.");
        }
        if (assignment.getStatus() != ReportStatus.ASSIGNED) {
            throw new IllegalStateException("Pengerjaan hanya dapat dimulai dari status Ditugaskan.");
        }

        long now = System.currentTimeMillis();
        assignmentRepository.updateAssignmentStatus(
                assignmentId,
                ReportStatus.IN_PROGRESS,
                null,
                now,
                0
        );
        reportRepository.updateReportStatus(
                assignment.getReportId(),
                ReportStatus.IN_PROGRESS,
                null,
                null,
                technician.getId(),
                technician.getFullName(),
                now
        );
        reportRepository.addHistory(new ReportHistory(
                0,
                assignment.getReportId(),
                ReportStatus.IN_PROGRESS,
                technician.getFullName(),
                "Petugas memulai pengerjaan perbaikan di lokasi.",
                now
        ));
        return assignmentRepository.findById(assignmentId);
    }

    public Assignment completeWork(long assignmentId, User technician, String repairNotes) {
        if (technician == null || !technician.canHandleAssignments()) {
            throw new SecurityException("Hanya petugas lapangan yang dapat menyelesaikan tugas.");
        }
        Assignment assignment = assignmentRepository.findById(assignmentId);
        if (assignment == null) {
            throw new IllegalArgumentException("Tugas tidak ditemukan.");
        }
        if (assignment.getTechnicianId() != technician.getId()) {
            throw new SecurityException("Anda tidak berhak menyelesaikan tugas petugas lain.");
        }
        if (assignment.getStatus() != ReportStatus.IN_PROGRESS) {
            throw new IllegalStateException("Tugas tidak dapat diselesaikan sebelum pengerjaan dimulai.");
        }
        if (repairNotes == null || repairNotes.trim().isEmpty()) {
            throw new IllegalArgumentException("Catatan perbaikan wajib diisi.");
        }

        long now = System.currentTimeMillis();
        String trimmedNotes = repairNotes.trim();
        assignmentRepository.updateAssignmentStatus(
                assignmentId,
                ReportStatus.COMPLETED,
                trimmedNotes,
                0,
                now
        );
        reportRepository.updateReportStatus(
                assignment.getReportId(),
                ReportStatus.COMPLETED,
                null,
                trimmedNotes,
                technician.getId(),
                technician.getFullName(),
                now
        );
        reportRepository.addHistory(new ReportHistory(
                0,
                assignment.getReportId(),
                ReportStatus.COMPLETED,
                technician.getFullName(),
                trimmedNotes,
                now
        ));
        return assignmentRepository.findById(assignmentId);
    }
}
