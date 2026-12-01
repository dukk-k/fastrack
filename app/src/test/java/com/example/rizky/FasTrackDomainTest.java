package com.example.rizky;

import com.example.rizky.model.Admin;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.Citizen;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatistics;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.Technician;
import com.example.rizky.model.User;
import com.example.rizky.repository.AssignmentRepository;
import com.example.rizky.repository.ReportRepository;
import com.example.rizky.repository.UserRepository;
import com.example.rizky.service.AssignmentService;
import com.example.rizky.service.ReportService;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Pengujian unit alur bisnis OOP & SOLID (DIP memungkinkan testing service tanpa SQLite Android).
 */
public class FasTrackDomainTest {

    private Citizen citizen1;
    private Citizen citizen2;
    private Admin admin;
    private Technician technician;
    private ReportService reportService;
    private AssignmentService assignmentService;

    @Before
    public void setUp() {
        citizen1 = new Citizen(1L, "Budi Santoso", "budi@warga.id", "081234567890", "fastrack123", "citizen");
        citizen2 = new Citizen(2L, "Ratna Sari", "ratna@warga.id", "081377889900", "fastrack123", "citizen");
        admin = new Admin(3L, "Siti Aminah", "admin@fastrack.go.id", "081122334455", "fastrack123", "admin", "Dinas PU");
        technician = new Technician(4L, "Andi Wijaya", "andi@fastrack.go.id", "081566778899", "fastrack123", "tech", "Jalan & Listrik");

        InMemoryUserRepository userRepo = new InMemoryUserRepository(citizen1, citizen2, admin, technician);
        InMemoryReportRepository reportRepo = new InMemoryReportRepository();
        InMemoryAssignmentRepository assignmentRepo = new InMemoryAssignmentRepository(reportRepo, userRepo);

        reportService = new ReportService(reportRepo);
        assignmentService = new AssignmentService(assignmentRepo, reportRepo, userRepo);
    }

    @Test
    public void testLspAndPolymorphism() {
        User u1 = citizen1;
        User u2 = admin;
        User u3 = technician;

        assertEquals(User.ROLE_CITIZEN, u1.getRoleCode());
        assertFalse(u1.canManageReports());
        assertFalse(u1.canHandleAssignments());

        assertEquals(User.ROLE_ADMIN, u2.getRoleCode());
        assertTrue(u2.canManageReports());
        assertFalse(u2.canHandleAssignments());

        assertEquals(User.ROLE_TECHNICIAN, u3.getRoleCode());
        assertFalse(u3.canManageReports());
        assertTrue(u3.canHandleAssignments());
    }

    @Test
    public void testFullCitizenToAdminToTechnicianFlow() {
        Report created = reportService.submitReport(
                citizen1,
                "Jalan Rusak",
                "Jalan Berlubang Depan Sekolah",
                "Lubang cukup dalam membahayakan siswa saat hujan turun.",
                "Jl. Pendidikan No. 10",
                "Dekat zebra cross",
                "sample_road"
        );
        assertEquals(ReportStatus.PENDING, created.getStatus());

        // Warga lain hanya melihat laporan miliknya sendiri
        assertEquals(1, reportService.getReportsForUser(citizen1).size());
        assertEquals(0, reportService.getReportsForUser(citizen2).size());
        assertEquals(1, reportService.getReportsForUser(admin).size());

        // Admin menerima & menugaskan petugas
        reportService.acceptReport(created.getId(), admin);
        assertEquals(ReportStatus.ACCEPTED, reportService.getReportById(created.getId()).getStatus());

        Assignment assignment = assignmentService.assignTechnician(
                created.getId(),
                technician.getId(),
                admin,
                "Bawa aspal dingin."
        );
        assertEquals(ReportStatus.ASSIGNED, assignment.getStatus());

        // Tidak boleh selesai sebelum dimulai
        try {
            assignmentService.completeWork(assignment.getId(), technician, "Sudah selesai");
            fail("Seharusnya gagal karena pekerjaan belum dimulai");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("sebelum pengerjaan dimulai"));
        }

        // Petugas memulai dan menyelesaikan pekerjaan
        Assignment inProgress = assignmentService.startWork(assignment.getId(), technician);
        assertEquals(ReportStatus.IN_PROGRESS, inProgress.getStatus());

        Assignment completed = assignmentService.completeWork(
                assignment.getId(),
                technician,
                "Aspal ditambal permanen."
        );
        assertEquals(ReportStatus.COMPLETED, completed.getStatus());

        Report finalReport = reportService.getReportById(created.getId());
        assertEquals(ReportStatus.COMPLETED, finalReport.getStatus());
        assertEquals("Aspal ditambal permanen.", finalReport.getRepairNotes());
        assertEquals(5, reportService.getTimeline(created.getId()).size());
    }

    @Test
    public void testRejectedReportCannotBeAssignedAndStatsAreDynamic() {
        Report report = reportService.submitReport(
                citizen2,
                "Lampu Jalan Mati",
                "Lampu Taman Pribadi Mati",
                "Lampu di halaman rumah pribadi warga padam.",
                "Kompleks Melati Blok B",
                "",
                "sample_lamp"
        );
        reportService.rejectReport(report.getId(), admin, "Bukan fasilitas umum pemerintah.");
        assertEquals(ReportStatus.REJECTED, reportService.getReportById(report.getId()).getStatus());

        try {
            assignmentService.assignTechnician(report.getId(), technician.getId(), admin, "Coba tugaskan");
            fail("Laporan yang ditolak tidak boleh ditugaskan");
        } catch (IllegalStateException expected) {
            assertTrue(expected.getMessage().contains("ditolak"));
        }

        ReportStatistics stats = reportService.computeStatistics();
        assertEquals(1, stats.getTotalCount());
        assertEquals(1, stats.getRejectedCount());
        assertNotNull(stats.getCategoryStats());
    }

    private static class InMemoryUserRepository implements UserRepository {
        private final Map<Long, User> users = new HashMap<>();
        private long seq = 10L;

        InMemoryUserRepository(User... seed) {
            for (User u : seed) {
                users.put(u.getId(), u);
            }
        }

        @Override
        public User findByEmail(String email) {
            for (User u : users.values()) {
                if (u.getEmail().equalsIgnoreCase(email)) {
                    return u;
                }
            }
            return null;
        }

        @Override
        public User findById(long userId) {
            return users.get(userId);
        }

        @Override
        public List<Technician> findAllTechnicians() {
            List<Technician> list = new ArrayList<>();
            for (User u : users.values()) {
                if (u instanceof Technician) {
                    list.add((Technician) u);
                }
            }
            return list;
        }

        @Override
        public long insertCitizen(String fullName, String email, String phone, String password) {
            long id = ++seq;
            users.put(id, new Citizen(id, fullName, email, phone, password, "citizen"));
            return id;
        }

        @Override
        public boolean updateProfile(long userId, String fullName, String phone) {
            User u = users.get(userId);
            if (u == null) {
                return false;
            }
            u.setFullName(fullName);
            u.setPhone(phone);
            return true;
        }
    }

    private static class InMemoryReportRepository implements ReportRepository {
        private final Map<Long, Report> reports = new HashMap<>();
        private final List<ReportHistory> histories = new ArrayList<>();
        private long seq = 0L;

        @Override
        public long insertReport(Report report) {
            long id = ++seq;
            report.setId(id);
            reports.put(id, report);
            return id;
        }

        @Override
        public Report findById(long reportId) {
            return reports.get(reportId);
        }

        @Override
        public List<Report> findAll() {
            return new ArrayList<>(reports.values());
        }

        @Override
        public List<Report> findByReporterId(long reporterId) {
            List<Report> list = new ArrayList<>();
            for (Report r : reports.values()) {
                if (r.getReporterId() == reporterId) {
                    list.add(r);
                }
            }
            return list;
        }

        @Override
        public List<Report> findByStatus(ReportStatus status) {
            List<Report> list = new ArrayList<>();
            for (Report r : reports.values()) {
                if (r.getStatus() == status) {
                    list.add(r);
                }
            }
            return list;
        }

        @Override
        public void updateReportStatus(long reportId, ReportStatus status, String rejectionReason,
                                       String repairNotes, long technicianId, String technicianName, long updatedAt) {
            Report r = reports.get(reportId);
            if (r == null) {
                return;
            }
            r.setStatus(status);
            r.setUpdatedAt(updatedAt);
            if (rejectionReason != null) {
                r.setRejectionReason(rejectionReason);
            }
            if (repairNotes != null) {
                r.setRepairNotes(repairNotes);
            }
            if (technicianId > 0) {
                r.setAssignedTechnicianId(technicianId);
                r.setAssignedTechnicianName(technicianName);
            }
        }

        @Override
        public void addHistory(ReportHistory history) {
            histories.add(history);
        }

        @Override
        public List<ReportHistory> findHistoryByReportId(long reportId) {
            List<ReportHistory> list = new ArrayList<>();
            for (ReportHistory h : histories) {
                if (h.getReportId() == reportId) {
                    list.add(h);
                }
            }
            return list;
        }

        @Override
        public int countReports() {
            return reports.size();
        }
    }

    private static class InMemoryAssignmentRepository implements AssignmentRepository {
        private final Map<Long, Assignment> assignments = new HashMap<>();
        private long seq = 0L;

        InMemoryAssignmentRepository(ReportRepository reportRepo, UserRepository userRepo) {
            // Kept for constructor parity if enrichment needed
        }

        @Override
        public long insertAssignment(Assignment assignment) {
            long id = ++seq;
            assignment.setId(id);
            assignments.put(id, assignment);
            return id;
        }

        @Override
        public Assignment findById(long assignmentId) {
            return assignments.get(assignmentId);
        }

        @Override
        public Assignment findByReportId(long reportId) {
            for (Assignment a : assignments.values()) {
                if (a.getReportId() == reportId) {
                    return a;
                }
            }
            return null;
        }

        @Override
        public List<Assignment> findAll() {
            return new ArrayList<>(assignments.values());
        }

        @Override
        public List<Assignment> findByTechnicianId(long technicianId) {
            List<Assignment> list = new ArrayList<>();
            for (Assignment a : assignments.values()) {
                if (a.getTechnicianId() == technicianId) {
                    list.add(a);
                }
            }
            return list;
        }

        @Override
        public int countActiveTasksByTechnician(long technicianId) {
            int count = 0;
            for (Assignment a : assignments.values()) {
                if (a.getTechnicianId() == technicianId
                        && (a.getStatus() == ReportStatus.ASSIGNED || a.getStatus() == ReportStatus.IN_PROGRESS)) {
                    count++;
                }
            }
            return count;
        }

        @Override
        public void updateAssignmentStatus(long assignmentId, ReportStatus status, String repairNotes,
                                           long startedAt, long completedAt) {
            Assignment a = assignments.get(assignmentId);
            if (a == null) {
                return;
            }
            a.setStatus(status);
            if (repairNotes != null) {
                a.setRepairNotes(repairNotes);
            }
            if (startedAt > 0) {
                a.setStartedAt(startedAt);
            }
            if (completedAt > 0) {
                a.setCompletedAt(completedAt);
            }
        }

        @Override
        public int countAssignments() {
            return assignments.size();
        }
    }
}
