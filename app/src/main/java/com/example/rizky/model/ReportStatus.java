package com.example.rizky.model;

/**
 * Enum status laporan kerusakan fasilitas umum.
 * Memenuhi ketentuan domain status dan memetakan label Bahasa Indonesia secara terpusat (SRP/OCP).
 */
public enum ReportStatus {
    PENDING("Menunggu Tinjauan"),
    ACCEPTED("Diterima"),
    REJECTED("Ditolak"),
    ASSIGNED("Ditugaskan"),
    IN_PROGRESS("Sedang Dikerjakan"),
    COMPLETED("Selesai");

    private final String indonesianLabel;

    ReportStatus(String indonesianLabel) {
        this.indonesianLabel = indonesianLabel;
    }

    public String getIndonesianLabel() {
        return indonesianLabel;
    }

    public boolean isWaitingReview() {
        return this == PENDING;
    }

    public boolean isInProcess() {
        return this == ACCEPTED || this == ASSIGNED || this == IN_PROGRESS;
    }

    public boolean isFinalized() {
        return this == COMPLETED || this == REJECTED;
    }

    public static ReportStatus fromString(String value) {
        if (value == null) {
            return PENDING;
        }
        try {
            return ReportStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return PENDING;
        }
    }
}
