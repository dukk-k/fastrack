package com.example.rizky.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.rizky.database.DatabaseHelper;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.ReportStatus;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi AssignmentRepository berbasis SQLite dengan JOIN ke tabel reports & users.
 */
public class SqliteAssignmentRepository implements AssignmentRepository {
    private final DatabaseHelper dbHelper;

    public SqliteAssignmentRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    private static final String BASE_QUERY =
            "SELECT a.id, a.task_code, a.report_id, a.technician_id, a.admin_id, "
                    + "a.admin_notes, a.repair_notes, a.status, a.assigned_at, a.started_at, a.completed_at, "
                    + "r.report_code, r.title AS report_title, r.category AS report_category, "
                    + "r.location AS report_location, r.description AS report_description, "
                    + "r.photo_path AS report_photo_path, r.priority AS report_priority, "
                    + "tech.full_name AS technician_name, adm.full_name AS admin_name "
                    + "FROM " + DatabaseHelper.TABLE_ASSIGNMENTS + " a "
                    + "INNER JOIN " + DatabaseHelper.TABLE_REPORTS + " r ON a.report_id = r.id "
                    + "LEFT JOIN " + DatabaseHelper.TABLE_USERS + " tech ON a.technician_id = tech.id "
                    + "LEFT JOIN " + DatabaseHelper.TABLE_USERS + " adm ON a.admin_id = adm.id ";

    @Override
    public long insertAssignment(Assignment assignment) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("task_code", assignment.getTaskCode());
        cv.put("report_id", assignment.getReportId());
        cv.put("technician_id", assignment.getTechnicianId());
        cv.put("admin_id", assignment.getAdminId());
        cv.put("admin_notes", assignment.getAdminNotes());
        cv.put("repair_notes", assignment.getRepairNotes());
        cv.put("status", assignment.getStatus().name());
        cv.put("assigned_at", assignment.getAssignedAt());
        cv.put("started_at", assignment.getStartedAt());
        cv.put("completed_at", assignment.getCompletedAt());
        return db.insert(DatabaseHelper.TABLE_ASSIGNMENTS, null, cv);
    }

    @Override
    public Assignment findById(long assignmentId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                BASE_QUERY + "WHERE a.id = ?",
                new String[]{String.valueOf(assignmentId)})) {
            if (cursor.moveToFirst()) {
                return mapCursor(cursor);
            }
        }
        return null;
    }

    @Override
    public Assignment findByReportId(long reportId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                BASE_QUERY + "WHERE a.report_id = ? ORDER BY a.id DESC LIMIT 1",
                new String[]{String.valueOf(reportId)})) {
            if (cursor.moveToFirst()) {
                return mapCursor(cursor);
            }
        }
        return null;
    }

    @Override
    public List<Assignment> findAll() {
        List<Assignment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                BASE_QUERY + "ORDER BY a.assigned_at DESC, a.id DESC", null)) {
            while (cursor.moveToNext()) {
                list.add(mapCursor(cursor));
            }
        }
        return list;
    }

    @Override
    public List<Assignment> findByTechnicianId(long technicianId) {
        List<Assignment> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                BASE_QUERY + "WHERE a.technician_id = ? ORDER BY a.assigned_at DESC, a.id DESC",
                new String[]{String.valueOf(technicianId)})) {
            while (cursor.moveToNext()) {
                list.add(mapCursor(cursor));
            }
        }
        return list;
    }

    @Override
    public int countActiveTasksByTechnician(long technicianId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_ASSIGNMENTS
                        + " WHERE technician_id = ? AND status IN (?, ?)",
                new String[]{
                        String.valueOf(technicianId),
                        ReportStatus.ASSIGNED.name(),
                        ReportStatus.IN_PROGRESS.name()
                })) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    @Override
    public void updateAssignmentStatus(long assignmentId, ReportStatus status, String repairNotes,
                                       long startedAt, long completedAt) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("status", status.name());
        if (repairNotes != null) {
            cv.put("repair_notes", repairNotes);
        }
        if (startedAt > 0) {
            cv.put("started_at", startedAt);
        }
        if (completedAt > 0) {
            cv.put("completed_at", completedAt);
        }
        db.update(DatabaseHelper.TABLE_ASSIGNMENTS, cv, "id = ?",
                new String[]{String.valueOf(assignmentId)});
    }

    @Override
    public int countAssignments() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_ASSIGNMENTS, null)) {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
        }
        return 0;
    }

    private Assignment mapCursor(Cursor cursor) {
        Assignment a = new Assignment();
        a.setId(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
        a.setTaskCode(cursor.getString(cursor.getColumnIndexOrThrow("task_code")));
        a.setReportId(cursor.getLong(cursor.getColumnIndexOrThrow("report_id")));
        a.setTechnicianId(cursor.getLong(cursor.getColumnIndexOrThrow("technician_id")));
        a.setAdminId(cursor.getLong(cursor.getColumnIndexOrThrow("admin_id")));
        a.setAdminNotes(cursor.getString(cursor.getColumnIndexOrThrow("admin_notes")));
        a.setRepairNotes(cursor.getString(cursor.getColumnIndexOrThrow("repair_notes")));
        a.setStatus(ReportStatus.fromString(cursor.getString(cursor.getColumnIndexOrThrow("status"))));
        a.setAssignedAt(cursor.getLong(cursor.getColumnIndexOrThrow("assigned_at")));
        a.setStartedAt(cursor.getLong(cursor.getColumnIndexOrThrow("started_at")));
        a.setCompletedAt(cursor.getLong(cursor.getColumnIndexOrThrow("completed_at")));
        a.setReportCode(cursor.getString(cursor.getColumnIndexOrThrow("report_code")));
        a.setReportTitle(cursor.getString(cursor.getColumnIndexOrThrow("report_title")));
        a.setReportCategory(cursor.getString(cursor.getColumnIndexOrThrow("report_category")));
        a.setReportLocation(cursor.getString(cursor.getColumnIndexOrThrow("report_location")));
        a.setReportDescription(cursor.getString(cursor.getColumnIndexOrThrow("report_description")));
        a.setReportPhotoPath(cursor.getString(cursor.getColumnIndexOrThrow("report_photo_path")));
        a.setReportPriority(cursor.getString(cursor.getColumnIndexOrThrow("report_priority")));
        a.setTechnicianName(cursor.getString(cursor.getColumnIndexOrThrow("technician_name")));
        a.setAdminName(cursor.getString(cursor.getColumnIndexOrThrow("admin_name")));
        return a;
    }
}
