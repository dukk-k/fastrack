package com.example.rizky.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;

/**
 * Pengelola SQLite lokal tunggal yang digunakan bersama oleh role Warga, Admin, dan Petugas (SRP).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "fastrack.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_USERS = "users";
    public static final String TABLE_REPORTS = "reports";
    public static final String TABLE_ASSIGNMENTS = "assignments";
    public static final String TABLE_REPORT_HISTORY = "report_history";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "full_name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "phone TEXT NOT NULL, "
                + "password TEXT NOT NULL, "
                + "role_code TEXT NOT NULL, "
                + "avatar_key TEXT, "
                + "extra_info TEXT)");

        db.execSQL("CREATE TABLE " + TABLE_REPORTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "report_code TEXT NOT NULL UNIQUE, "
                + "reporter_id INTEGER NOT NULL, "
                + "reporter_name TEXT NOT NULL, "
                + "reporter_phone TEXT, "
                + "category TEXT NOT NULL, "
                + "title TEXT NOT NULL, "
                + "description TEXT NOT NULL, "
                + "location TEXT NOT NULL, "
                + "additional_info TEXT, "
                + "photo_path TEXT, "
                + "priority TEXT NOT NULL, "
                + "status TEXT NOT NULL, "
                + "rejection_reason TEXT, "
                + "repair_notes TEXT, "
                + "assigned_technician_id INTEGER DEFAULT 0, "
                + "assigned_technician_name TEXT, "
                + "created_at INTEGER NOT NULL, "
                + "updated_at INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_ASSIGNMENTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "task_code TEXT NOT NULL UNIQUE, "
                + "report_id INTEGER NOT NULL, "
                + "technician_id INTEGER NOT NULL, "
                + "admin_id INTEGER NOT NULL, "
                + "admin_notes TEXT, "
                + "repair_notes TEXT, "
                + "status TEXT NOT NULL, "
                + "assigned_at INTEGER NOT NULL, "
                + "started_at INTEGER DEFAULT 0, "
                + "completed_at INTEGER DEFAULT 0)");

        db.execSQL("CREATE TABLE " + TABLE_REPORT_HISTORY + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "report_id INTEGER NOT NULL, "
                + "status TEXT NOT NULL, "
                + "actor_name TEXT NOT NULL, "
                + "note TEXT, "
                + "timestamp INTEGER NOT NULL)");

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORT_HISTORY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ASSIGNMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REPORTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void seedInitialData(SQLiteDatabase db) {
        long now = System.currentTimeMillis();
        long day = 24L * 60L * 60L * 1000L;
        long hour = 60L * 60L * 1000L;

        // Akun Demo (password: fastrack123)
        long budiId = insertUser(db, "Budi Santoso", "budi.santoso@warga.id", "0812-3456-7890",
                "fastrack123", User.ROLE_CITIZEN, "citizen", "");
        long ratnaId = insertUser(db, "Ratna Sari", "ratna.sari@warga.id", "0813-7788-9900",
                "fastrack123", User.ROLE_CITIZEN, "citizen", "");
        long adminId = insertUser(db, "Siti Aminah", "admin@fastrack.go.id", "0811-2233-4455",
                "fastrack123", User.ROLE_ADMIN, "admin", "Dinas Pekerjaan Umum & Tata Kota");
        long andiId = insertUser(db, "Andi Wijaya", "andi.teknisi@fastrack.go.id", "0815-6677-8899",
                "fastrack123", User.ROLE_TECHNICIAN, "tech", "Teknisi Jalan & Kelistrikan");
        long hendraId = insertUser(db, "Hendra Pratama", "hendra.teknisi@fastrack.go.id", "0816-4455-6677",
                "fastrack123", User.ROLE_TECHNICIAN, "tech", "Teknisi Sipil & Drainase");
        insertUser(db, "Dewi Lestari", "dewi.teknisi@fastrack.go.id", "0817-1122-3344",
                "fastrack123", User.ROLE_TECHNICIAN, "tech", "Teknisi Fasilitas Publik");

        // 1. IN_PROGRESS (Budi -> Andi)
        long r1 = insertReport(db, "FT-2026-001", budiId, "Budi Santoso", "0812-3456-7890",
                "Jalan Rusak", "Jalan Berlubang di Jl. Merdeka",
                "Aspal jalan berlubang sedalam 20 cm di jalur kanan dekat perempatan lampu merah, sangat membahayakan pengendara motor saat hujan.",
                "Jl. Merdeka No. 45, Kec. Tengah", "Tepat di depan halte bus utama.",
                "sample_road", "Tinggi", ReportStatus.IN_PROGRESS, null, null,
                andiId, "Andi Wijaya", now - (3 * day), now - (4 * hour));
        insertAssignment(db, "TGS-001", r1, andiId, adminId,
                "Prioritaskan penambalan aspal sementara dan pasang rambu pengaman.", null,
                ReportStatus.IN_PROGRESS, now - (2 * day), now - (4 * hour), 0);
        insertHistory(db, r1, ReportStatus.PENDING, "Budi Santoso", "Laporan dikirim oleh warga.", now - (3 * day));
        insertHistory(db, r1, ReportStatus.ACCEPTED, "Siti Aminah", "Laporan terverifikasi dan diterima untuk penanganan.", now - (2 * day) - (2 * hour));
        insertHistory(db, r1, ReportStatus.ASSIGNED, "Siti Aminah", "Ditugaskan kepada petugas Andi Wijaya.", now - (2 * day));
        insertHistory(db, r1, ReportStatus.IN_PROGRESS, "Andi Wijaya", "Tim lapangan sedang melakukan perbaikan di lokasi.", now - (4 * hour));

        // 2. PENDING (Budi)
        long r2 = insertReport(db, "FT-2026-002", budiId, "Budi Santoso", "0812-3456-7890",
                "Lampu Jalan Mati", "Lampu Jalan Mati Total di Jl. Sudirman",
                "Tiga titik tiang PJU padam sejak dua malam terakhir sehingga kondisi jalan sangat gelap saat malam hari.",
                "Jl. Jend. Sudirman KM 4, Kec. Timur", "Dekat gerbang kompleks perumahan.",
                "sample_lamp", "Tinggi", ReportStatus.PENDING, null, null,
                0, null, now - (6 * hour), now - (6 * hour));
        insertHistory(db, r2, ReportStatus.PENDING, "Budi Santoso", "Laporan baru menunggu verifikasi admin.", now - (6 * hour));

        // 3. ASSIGNED (Ratna -> Andi)
        long r3 = insertReport(db, "FT-2026-003", ratnaId, "Ratna Sari", "0813-7788-9900",
                "Lampu Jalan Mati", "Panel Lampu Taman Kota Konslet",
                "Panel lampu taman mengeluarkan percikan kecil saat gerimis dan lampu taman padam total.",
                "Taman Alun-Alun Kota, Kec. Pusat", "Sisi barat dekat area jogging.",
                "sample_lamp", "Tinggi", ReportStatus.ASSIGNED, null, null,
                andiId, "Andi Wijaya", now - (1 * day) - (5 * hour), now - (8 * hour));
        insertAssignment(db, "TGS-002", r3, andiId, adminId,
                "Harap periksa MCB panel dan ganti sekring yang terbakar.", null,
                ReportStatus.ASSIGNED, now - (8 * hour), 0, 0);
        insertHistory(db, r3, ReportStatus.PENDING, "Ratna Sari", "Laporan dikirim oleh warga.", now - (1 * day) - (5 * hour));
        insertHistory(db, r3, ReportStatus.ACCEPTED, "Siti Aminah", "Laporan diterima untuk pemeriksaan teknis.", now - (10 * hour));
        insertHistory(db, r3, ReportStatus.ASSIGNED, "Siti Aminah", "Ditugaskan kepada petugas Andi Wijaya.", now - (8 * hour));

        // 4. ACCEPTED (Budi - siap ditugaskan admin)
        long r4 = insertReport(db, "FT-2026-004", budiId, "Budi Santoso", "0812-3456-7890",
                "Drainase Tersumbat", "Saluran Air Tersumbat di Depan Pasar",
                "Penutup besi drainase tersumbat sampah dan endapan lumpur sehingga air meluap ke badan jalan saat hujan.",
                "Jl. Diponegoro No. 18, Kec. Barat", "Dekat pintu masuk Pasar Baru.",
                "sample_drain", "Sedang", ReportStatus.ACCEPTED, null, null,
                0, null, now - (1 * day), now - (3 * hour));
        insertHistory(db, r4, ReportStatus.PENDING, "Budi Santoso", "Laporan dikirim oleh warga.", now - (1 * day));
        insertHistory(db, r4, ReportStatus.ACCEPTED, "Siti Aminah", "Laporan disetujui, menunggu penugasan teknisi drainase.", now - (3 * hour));

        // 5. COMPLETED (Budi -> Andi)
        long r5 = insertReport(db, "FT-2026-005", budiId, "Budi Santoso", "0812-3456-7890",
                "Fasilitas Umum Lainnya", "Kanopi Halte Bus Rusak & Miring",
                "Rangka baja ringan kanopi halte miring akibat angin kencang dan membahayakan penumpang.",
                "Halte Balai Kota, Jl. Ahmad Yani", "Sisi utara arah stasiun.",
                "sample_facility", "Sedang", ReportStatus.COMPLETED, null,
                "Rangka penyangga telah dilas ulang dan baut angkur diganti baru. Halte aman digunakan kembali.",
                andiId, "Andi Wijaya", now - (6 * day), now - (4 * day));
        insertAssignment(db, "TGS-003", r5, andiId, adminId,
                "Perkuat rangka kanopi dan pastikan aman untuk pengguna halte.",
                "Rangka penyangga telah dilas ulang dan baut angkur diganti baru. Halte aman digunakan kembali.",
                ReportStatus.COMPLETED, now - (5 * day) - (12 * hour), now - (5 * day), now - (4 * day));
        insertHistory(db, r5, ReportStatus.PENDING, "Budi Santoso", "Laporan dikirim oleh warga.", now - (6 * day));
        insertHistory(db, r5, ReportStatus.ACCEPTED, "Siti Aminah", "Laporan diterima untuk tindak lanjut.", now - (5 * day) - (18 * hour));
        insertHistory(db, r5, ReportStatus.ASSIGNED, "Siti Aminah", "Ditugaskan kepada Andi Wijaya.", now - (5 * day) - (12 * hour));
        insertHistory(db, r5, ReportStatus.IN_PROGRESS, "Andi Wijaya", "Petugas mulai melakukan perbaikan rangka halte.", now - (5 * day));
        insertHistory(db, r5, ReportStatus.COMPLETED, "Andi Wijaya", "Rangka penyangga telah dilas ulang dan baut angkur diganti baru.", now - (4 * day));

        // 6. COMPLETED (Ratna -> Hendra)
        long r6 = insertReport(db, "FT-2026-006", ratnaId, "Ratna Sari", "0813-7788-9900",
                "Fasilitas Pendidikan", "Pagar SDN 02 Harapan Roboh Sebagian",
                "Bagian pagar besi sepanjang 4 meter roboh ke trotoar dan perlu pengelasan ulang.",
                "Jl. Pendidikan No. 7, Kec. Selatan", "Area depan gerbang sekolah.",
                "sample_facility", "Tinggi", ReportStatus.COMPLETED, null,
                "Pagar besi telah ditegakkan, dicor ulang pondasinya, dan dicat pelindung karat.",
                hendraId, "Hendra Pratama", now - (8 * day), now - (5 * day));
        insertAssignment(db, "TGS-004", r6, hendraId, adminId,
                "Segera perbaiki sebelum jam masuk sekolah.",
                "Pagar besi telah ditegakkan, dicor ulang pondasinya, dan dicat pelindung karat.",
                ReportStatus.COMPLETED, now - (7 * day), now - (6 * day), now - (5 * day));
        insertHistory(db, r6, ReportStatus.PENDING, "Ratna Sari", "Laporan dikirim oleh warga.", now - (8 * day));
        insertHistory(db, r6, ReportStatus.ACCEPTED, "Siti Aminah", "Laporan diterima oleh admin.", now - (7 * day) - (6 * hour));
        insertHistory(db, r6, ReportStatus.ASSIGNED, "Siti Aminah", "Ditugaskan kepada Hendra Pratama.", now - (7 * day));
        insertHistory(db, r6, ReportStatus.IN_PROGRESS, "Hendra Pratama", "Perbaikan pondasi dan pengelasan dimulai.", now - (6 * day));
        insertHistory(db, r6, ReportStatus.COMPLETED, "Hendra Pratama", "Perbaikan pagar selesai 100%.", now - (5 * day));

        // 7. REJECTED (Budi)
        long r7 = insertReport(db, "FT-2026-007", budiId, "Budi Santoso", "0812-3456-7890",
                "Fasilitas Kesehatan", "Lampu Halaman Klinik Swasta Mati",
                "Lampu teras klinik swasta padam pada malam hari.",
                "Jl. Melati No. 12, Kec. Barat", "Klinik milik pribadi.",
                "sample_lamp", "Rendah", ReportStatus.REJECTED,
                "Lokasi yang dilaporkan merupakan properti swasta/pribadi, bukan fasilitas umum pemerintah daerah.",
                null, 0, null, now - (4 * day), now - (3 * day) - (12 * hour));
        insertHistory(db, r7, ReportStatus.PENDING, "Budi Santoso", "Laporan dikirim oleh warga.", now - (4 * day));
        insertHistory(db, r7, ReportStatus.REJECTED, "Siti Aminah",
                "Ditolak: Lokasi yang dilaporkan merupakan properti swasta/pribadi, bukan fasilitas umum pemerintah daerah.",
                now - (3 * day) - (12 * hour));
    }

    private long insertUser(SQLiteDatabase db, String fullName, String email, String phone,
                            String password, String roleCode, String avatarKey, String extraInfo) {
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName);
        cv.put("email", email);
        cv.put("phone", phone);
        cv.put("password", password);
        cv.put("role_code", roleCode);
        cv.put("avatar_key", avatarKey);
        cv.put("extra_info", extraInfo);
        return db.insert(TABLE_USERS, null, cv);
    }

    private long insertReport(SQLiteDatabase db, String code, long reporterId, String reporterName,
                              String reporterPhone, String category, String title, String description,
                              String location, String additionalInfo, String photoPath, String priority,
                              ReportStatus status, String rejectionReason, String repairNotes,
                              long techId, String techName, long createdAt, long updatedAt) {
        ContentValues cv = new ContentValues();
        cv.put("report_code", code);
        cv.put("reporter_id", reporterId);
        cv.put("reporter_name", reporterName);
        cv.put("reporter_phone", reporterPhone);
        cv.put("category", category);
        cv.put("title", title);
        cv.put("description", description);
        cv.put("location", location);
        cv.put("additional_info", additionalInfo);
        cv.put("photo_path", photoPath);
        cv.put("priority", priority);
        cv.put("status", status.name());
        cv.put("rejection_reason", rejectionReason);
        cv.put("repair_notes", repairNotes);
        cv.put("assigned_technician_id", techId);
        cv.put("assigned_technician_name", techName);
        cv.put("created_at", createdAt);
        cv.put("updated_at", updatedAt);
        return db.insert(TABLE_REPORTS, null, cv);
    }

    private void insertAssignment(SQLiteDatabase db, String taskCode, long reportId, long techId,
                                  long adminId, String adminNotes, String repairNotes,
                                  ReportStatus status, long assignedAt, long startedAt, long completedAt) {
        ContentValues cv = new ContentValues();
        cv.put("task_code", taskCode);
        cv.put("report_id", reportId);
        cv.put("technician_id", techId);
        cv.put("admin_id", adminId);
        cv.put("admin_notes", adminNotes);
        cv.put("repair_notes", repairNotes);
        cv.put("status", status.name());
        cv.put("assigned_at", assignedAt);
        cv.put("started_at", startedAt);
        cv.put("completed_at", completedAt);
        db.insert(TABLE_ASSIGNMENTS, null, cv);
    }

    private void insertHistory(SQLiteDatabase db, long reportId, ReportStatus status,
                               String actorName, String note, long timestamp) {
        ContentValues cv = new ContentValues();
        cv.put("report_id", reportId);
        cv.put("status", status.name());
        cv.put("actor_name", actorName);
        cv.put("note", note);
        cv.put("timestamp", timestamp);
        db.insert(TABLE_REPORT_HISTORY, null, cv);
    }
}
