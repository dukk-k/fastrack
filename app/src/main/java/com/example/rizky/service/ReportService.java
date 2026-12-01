package com.example.rizky.service;

import com.example.rizky.model.CategoryStat;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatistics;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.repository.ReportRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Service alur pelaporan warga, peninjauan admin, pencarian, timeline, dan statistik (SRP & DIP).
 */
public class ReportService {
    public static final List<String> CATEGORIES = Arrays.asList(
            "Jalan Rusak",
            "Lampu Jalan Mati",
            "Drainase Tersumbat",
            "Fasilitas Pendidikan",
            "Fasilitas Kesehatan",
            "Fasilitas Umum Lainnya"
    );

    private final ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    public Report submitReport(User reporter, String category, String title, String description,
                               String location, String additionalInfo, String photoPath) {
        if (reporter == null) {
            throw new IllegalStateException("Sesi pengguna tidak ditemukan.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Pilih kategori kerusakan.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Judul laporan wajib diisi.");
        }
        if (description == null || description.trim().length() < 10) {
            throw new IllegalArgumentException("Deskripsi kerusakan minimal 10 karakter.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Lokasi kejadian wajib diisi.");
        }

        long now = System.currentTimeMillis();
        int nextSeq = reportRepository.countReports() + 1;
        String reportCode = String.format(Locale.US, "FT-2026-%03d", nextSeq);

        Report report = new Report();
        report.setReportCode(reportCode);
        report.setReporterId(reporter.getId());
        report.setReporterName(reporter.getFullName());
        report.setReporterPhone(reporter.getPhone());
        report.setCategory(category.trim());
        report.setTitle(title.trim());
        report.setDescription(description.trim());
        report.setLocation(location.trim());
        report.setAdditionalInfo(additionalInfo != null ? additionalInfo.trim() : "");
        report.setPhotoPath((photoPath != null && !photoPath.trim().isEmpty())
                ? photoPath.trim()
                : defaultPhotoForCategory(category.trim()));
        report.setPriority(inferPriority(category.trim()));
        report.setStatus(ReportStatus.PENDING);
        report.setCreatedAt(now);
        report.setUpdatedAt(now);

        long id = reportRepository.insertReport(report);
        report.setId(id);

        ReportHistory history = new ReportHistory(
                0,
                id,
                ReportStatus.PENDING,
                reporter.getFullName(),
                "Laporan dikirim oleh warga dan menunggu peninjauan admin.",
                now
        );
        reportRepository.addHistory(history);
        return report;
    }

    public List<Report> getReportsForUser(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        if (user.canManageReports()) {
            return reportRepository.findAll();
        }
        return reportRepository.findByReporterId(user.getId());
    }

    public List<Report> getAcceptedReportsReadyForAssignment() {
        return reportRepository.findByStatus(ReportStatus.ACCEPTED);
    }

    public List<Report> searchAndFilter(List<Report> source, String query, String filterKey) {
        List<Report> result = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String f = filterKey == null ? "semua" : filterKey.trim().toLowerCase(Locale.ROOT);

        for (Report report : source) {
            if (!matchesFilter(report.getStatus(), f)) {
                continue;
            }
            if (!q.isEmpty() && !matchesQuery(report, q)) {
                continue;
            }
            result.add(report);
        }
        return result;
    }

    public Report getReportById(long reportId) {
        return reportRepository.findById(reportId);
    }

    public List<ReportHistory> getTimeline(long reportId) {
        return reportRepository.findHistoryByReportId(reportId);
    }

    public void acceptReport(long reportId, User admin) {
        if (admin == null || !admin.canManageReports()) {
            throw new SecurityException("Hanya admin yang dapat menerima laporan.");
        }
        Report report = reportRepository.findById(reportId);
        if (report == null) {
            throw new IllegalArgumentException("Laporan tidak ditemukan.");
        }
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new IllegalStateException("Hanya laporan berstatus Menunggu Tinjauan yang dapat diterima.");
        }
        long now = System.currentTimeMillis();
        reportRepository.updateReportStatus(
                reportId,
                ReportStatus.ACCEPTED,
                null,
                null,
                0,
                null,
                now
        );
        reportRepository.addHistory(new ReportHistory(
                0,
                reportId,
                ReportStatus.ACCEPTED,
                admin.getFullName(),
                "Laporan terverifikasi dan diterima oleh admin.",
                now
        ));
    }

    public void rejectReport(long reportId, User admin, String reason) {
        if (admin == null || !admin.canManageReports()) {
            throw new SecurityException("Hanya admin yang dapat menolak laporan.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Alasan penolakan wajib diisi.");
        }
        Report report = reportRepository.findById(reportId);
        if (report == null) {
            throw new IllegalArgumentException("Laporan tidak ditemukan.");
        }
        if (report.getStatus() != ReportStatus.PENDING) {
            throw new IllegalStateException("Hanya laporan berstatus Menunggu Tinjauan yang dapat ditolak.");
        }
        long now = System.currentTimeMillis();
        reportRepository.updateReportStatus(
                reportId,
                ReportStatus.REJECTED,
                reason.trim(),
                null,
                0,
                null,
                now
        );
        reportRepository.addHistory(new ReportHistory(
                0,
                reportId,
                ReportStatus.REJECTED,
                admin.getFullName(),
                "Laporan ditolak: " + reason.trim(),
                now
        ));
    }

    public ReportStatistics computeStatistics() {
        List<Report> all = reportRepository.findAll();
        int total = all.size();
        int pending = 0;
        int inProcess = 0;
        int completed = 0;
        int rejected = 0;

        long totalCompletedDurationMs = 0L;
        int durationSampleCount = 0;

        Map<String, Integer> categoryCounts = new LinkedHashMap<>();
        for (String category : CATEGORIES) {
            categoryCounts.put(category, 0);
        }

        for (Report report : all) {
            ReportStatus status = report.getStatus();
            if (status == ReportStatus.PENDING) {
                pending++;
            } else if (status.isInProcess()) {
                inProcess++;
            } else if (status == ReportStatus.COMPLETED) {
                completed++;
                long delta = Math.max(0L, report.getUpdatedAt() - report.getCreatedAt());
                totalCompletedDurationMs += delta;
                durationSampleCount++;
            } else if (status == ReportStatus.REJECTED) {
                rejected++;
            }

            String cat = report.getCategory();
            if (categoryCounts.containsKey(cat)) {
                Integer current = categoryCounts.get(cat);
                categoryCounts.put(cat, (current != null ? current : 0) + 1);
            } else {
                Integer other = categoryCounts.get("Fasilitas Umum Lainnya");
                categoryCounts.put("Fasilitas Umum Lainnya", (other != null ? other : 0) + 1);
            }
        }

        double avgDays = 0.0;
        if (durationSampleCount > 0) {
            double avgMs = (double) totalCompletedDurationMs / durationSampleCount;
            avgDays = avgMs / (24.0 * 60.0 * 60.0 * 1000.0);
        }

        List<CategoryStat> stats = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : categoryCounts.entrySet()) {
            int count = entry.getValue();
            int pct = total > 0 ? Math.round((count * 100f) / total) : 0;
            stats.add(new CategoryStat(entry.getKey(), count, pct));
        }

        return new ReportStatistics(total, pending, inProcess, completed, rejected, avgDays, stats);
    }

    private boolean matchesFilter(ReportStatus status, String filterKey) {
        switch (filterKey) {
            case "menunggu":
                return status == ReportStatus.PENDING;
            case "diproses":
                return status.isInProcess();
            case "selesai":
                return status == ReportStatus.COMPLETED;
            case "ditolak":
                return status == ReportStatus.REJECTED;
            default:
                return true;
        }
    }

    private boolean matchesQuery(Report report, String query) {
        return containsIgnoreCase(report.getReportCode(), query)
                || containsIgnoreCase(report.getTitle(), query)
                || containsIgnoreCase(report.getLocation(), query)
                || containsIgnoreCase(report.getCategory(), query)
                || containsIgnoreCase(report.getReporterName(), query);
    }

    private boolean containsIgnoreCase(String value, String lowerQuery) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }

    private String inferPriority(String category) {
        if ("Jalan Rusak".equals(category) || "Lampu Jalan Mati".equals(category)) {
            return "Tinggi";
        }
        if ("Drainase Tersumbat".equals(category) || "Fasilitas Kesehatan".equals(category)) {
            return "Sedang";
        }
        return "Sedang";
    }

    public static String defaultPhotoForCategory(String category) {
        if ("Jalan Rusak".equals(category)) {
            return "sample_road";
        }
        if ("Lampu Jalan Mati".equals(category)) {
            return "sample_lamp";
        }
        if ("Drainase Tersumbat".equals(category)) {
            return "sample_drain";
        }
        return "sample_facility";
    }
}
