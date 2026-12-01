package com.example.rizky.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.rizky.database.DatabaseHelper;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi ReportRepository berbasis SQLite.
 */
public class SqliteReportRepository implements ReportRepository {
    private final DatabaseHelper dbHelper;

    public SqliteReportRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    @Override
    public long insertReport(Report report) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("report_code", report.getReportCode());
        cv.put("reporter_id", report.getReporterId());
        cv.put("reporter_name", report.getReporterName());
        cv.put("reporter_phone", report.getReporterPhone());
        cv.put("category", report.getCategory());
        cv.put("title", report.getTitle());
        cv.put("description", report.getDescription());
        cv.put("location", report.getLocation());
        cv.put("additional_info", report.getAdditionalInfo());
        cv.put("photo_path", report.getPhotoPath());
        cv.put("priority", report.getPriority());
        cv.put("status", report.getStatus().name());
        cv.put("rejection_reason", report.getRejectionReason());
        cv.put("repair_notes", report.getRepairNotes());
        cv.put("assigned_technician_id", report.getAssignedTechnicianId());
        cv.put("assigned_technician_name", report.getAssignedTechnicianName());
        cv.put("created_at", report.getCreatedAt());
        cv.put("updated_at", report.getUpdatedAt());
        return db.insert(DatabaseHelper.TABLE_REPORTS, null, cv);
    }

    @Override
    public Report findById(long reportId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REPORTS,
                null,
                "id = ?",
                new String[]{String.valueOf(reportId)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return mapCursorToReport(cursor);
            }
        }
        return null;
    }

    @Override
    public List<Report> findAll() {
        List<Report> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REPORTS,
                null, null, null, null, null,
                "updated_at DESC, id DESC")) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToReport(cursor));
            }
        }
        return list;
    }

    @Override
    public List<Report> findByReporterId(long reporterId) {
        List<Report> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REPORTS,
                null,
                "reporter_id = ?",
                new String[]{String.valueOf(reporterId)},
                null, null,
                "updated_at DESC, id DESC")) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToReport(cursor));
            }
        }
        return list;
    }

    @Override
    public List<Report> findByStatus(ReportStatus status) {
        List<Report> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REPORTS,
                null,
                "status = ?",
                new String[]{status.name()},
                null, null,
                "updated_at DESC, id DESC")) {
            while (cursor.moveToNext()) {
                list.add(mapCursorToReport(cursor));
            }
        }
        return list;
    }

    @Override
    public void updateReportStatus(long reportId, ReportStatus status, String rejectionReason,
                                   String repairNotes, long technicianId, String technicianName, long updatedAt) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status.name());
        cv.put("updated_at", updatedAt);
        if (rejectionReason != null) {
            cv.put("rejection_reason", rejectionReason);
        }
        if (repairNotes != null) {
            cv.put("repair_notes", repairNotes);
        }
        if (technicianId > 0) {
            cv.put("assigned_technician_id", technicianId);
            cv.put("assigned_technician_name", technicianName);
        }
        db.update(DatabaseHelper.TABLE_REPORTS, cv, "id = ?",
                new String[]{String.valueOf(reportId)});
    }

    @Override
    public void addHistory(ReportHistory history) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("report_id", history.getReportId());
        cv.put("status", history.getStatus().name());
        cv.put("actor_name", history.getActorName());
        cv.put("note", history.getNote());
        cv.put("timestamp", history.getTimestamp());
        db.insert(DatabaseHelper.TABLE_REPORT_HISTORY, null, cv);
    }

    @Override
    public List<ReportHistory> findHistoryByReportId(long reportId) {
        List<ReportHistory> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_REPORT_HISTORY,
                null,
                "report_id = ?",
                new String[]{String.valueOf(reportId)},
                null, null,
                "timestamp DESC, id DESC")) {
            while (cursor.moveToNext()) {
                ReportHistory item = new ReportHistory();
                item.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
                item.setReportId(cursor.getLong(cursor.getColumnIndexOrThrow("report_id")));
                item.setStatus(ReportStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow("status"))));
                item.setActorName(cursor.getString(cursor.getColumnIndexOrThrow("actor_name")));
                item.setNote(cursor.getString(cursor.getColumnIndexOrThrow("note")));
                item.setTimestamp(cursor.getLong(cursor.getColumnIndexOrThrow("timestamp")));
                list.add(item);
            }
        }
        return list;
    }

    @Override
    public int countReports() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_REPORTS, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    private Report mapCursorToReport(Cursor cursor) {
        Report r = new Report();
        r.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        r.setReportCode(cursor.getString(cursor.getColumnIndexOrThrow("report_code")));
        r.setReporterId(cursor.getLong(cursor.getColumnIndexOrThrow("reporter_id")));
        r.setReporterName(cursor.getString(cursor.getColumnIndexOrThrow("reporter_name")));
        r.setReporterPhone(cursor.getString(cursor.getColumnIndexOrThrow("reporter_phone")));
        r.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
        r.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
        r.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
        r.setLocation(cursor.getString(cursor.getColumnIndexOrThrow("location")));
        r.setAdditionalInfo(cursor.getString(cursor.getColumnIndexOrThrow("additional_info")));
        r.setPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow("photo_path")));
        r.setPriority(cursor.getString(cursor.getColumnIndexOrThrow("priority")));
        r.setStatus(ReportStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow("status"))));
        r.setRejectionReason(cursor.getString(cursor.getColumnIndexOrThrow("rejection_reason")));
        r.setRepairNotes(cursor.getString(cursor.getColumnIndexOrThrow("repair_notes")));
        r.setAssignedTechnicianId(cursor.getLong(cursor.getColumnIndexOrThrow("assigned_technician_id")));
        r.setAssignedTechnicianName(cursor.getString(cursor.getColumnIndexOrThrow("assigned_technician_name")));
        r.setCreatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("created_at")));
        r.setUpdatedAt(cursor.getLong(cursor.getColumnIndexOrThrow("updated_at")));
        return r;
    }
}
