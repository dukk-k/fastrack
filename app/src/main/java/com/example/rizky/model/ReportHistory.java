package com.example.rizky.model;

/**
 * Catatan kronologis perubahan status laporan untuk menampilkan timeline progres secara dinamis.
 */
public class ReportHistory {
    private long id;
    private long reportId;
    private ReportStatus status;
    private String actorName;
    private String note;
    private long timestamp;

    public ReportHistory() {
    }

    public ReportHistory(long id, long reportId, ReportStatus status, String actorName, String note, long timestamp) {
        this.id = id;
        this.reportId = reportId;
        this.status = status;
        this.actorName = actorName;
        this.note = note;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getReportId() {
        return reportId;
    }

    public void setReportId(long reportId) {
        this.reportId = reportId;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public void setStatus(ReportStatus status) {
        this.status = status;
    }

    public String getActorName() {
        return actorName;
    }

    public void setActorName(String actorName) {
        this.actorName = actorName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
