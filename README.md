# FasTrack — Lapor Mudah, Fasilitas Terjaga

Aplikasi Android native berbasis **Java** dan **XML Layout** untuk pelaporan serta pemantauan perbaikan kerusakan fasilitas umum secara terintegrasi dan offline-first, mendukung **SDG 11: Sustainable Cities and Communities**.

Dikembangkan sebagai Final Project mata kuliah **Pemrograman Berorientasi Objek (PBO)** dengan penerapan nyata konsep OOP dan prinsip **SOLID**.

---

## Teknologi Utama

- **Bahasa**: Java (Android SDK, `JavaVersion.VERSION_11`, `minSdk 26`, `targetSdk 37`)
- **UI**: Android XML Layout + Material Components + `RecyclerView`
- **Database Lokal**: SQLite melalui `SQLiteOpenHelper` ([`DatabaseHelper`](app/src/main/java/com/example/rizky/database/DatabaseHelper.java))
- **Manajemen Sesi**: `SharedPreferences` ([`SessionManager`](app/src/main/java/com/example/rizky/database/SessionManager.java))
- **Arsitektur**: Modular 6-package (`model`, `database`, `repository`, `service`, `adapter`, `ui`) dengan manual constructor injection melalui [`ServiceLocator`](app/src/main/java/com/example/rizky/service/ServiceLocator.java)
- **Mode Operasi**: 100% Offline (data persisten lokal di perangkat)

---

## Cara Menjalankan Aplikasi

1. Buka folder project `/Users/m1/AndroidStudioProjects/rizky` di **Android Studio**.
2. Pastikan Gradle Sync selesai (konfigurasi toolchain Java 21 sudah disiapkan pada `app/build.gradle.kts` dan `gradle.properties`).
3. Jalankan konfigurasi `app` pada Emulator Android atau perangkat fisik (Android 8.0 / API 26 ke atas).
4. Untuk membangun file APK debug melalui Gradle:
   ```bash
   ./gradlew app:assembleDebug
   ```
   File APK hasil build tersedia di:
   `app/build/outputs/apk/debug/app-debug.apk`
5. Untuk menjalankan unit test domain & logika bisnis:
   ```bash
   ./gradlew app:testDebugUnitTest
   ```

---

## Akun Demo Lokal

Seluruh akun demo otomatis terisi saat database `fastrack.db` pertama kali dibuat (kata sandi semua akun: **`fastrack123`**):

| Role | Nama | Email | Keterangan |
| :--- | :--- | :--- | :--- |
| **Warga** | Budi Santoso | `budi.santoso@warga.id` | Pelapor komunitas dengan riwayat laporan awal |
| **Warga** | Ratna Sari | `ratna.sari@warga.id` | Pelapor komunitas (akun kedua) |
| **Admin** | Siti Aminah | `admin@fastrack.go.id` | Admin Dinas Pekerjaan Umum & Tata Kota |
| **Petugas** | Andi Wijaya | `andi.teknisi@fastrack.go.id` | Teknisi Jalan & Kelistrikan |
| **Petugas** | Hendra Pratama | `hendra.teknisi@fastrack.go.id` | Teknisi Drainase & Sanitasi |
| **Petugas** | Dewi Lestari | `dewi.teknisi@fastrack.go.id` | Teknisi Gedung & Fasilitas Umum |

Pada layar Login juga tersedia tombol cepat **Pemilih Akun Demo** (`Warga`, `Admin`, `Petugas`) serta fitur **Daftar Akun Warga Baru** untuk membuat akun Warga baru yang langsung tersimpan di SQLite.

---

## Alur Bisnis & Status Laporan

Alur utama lintas role menggunakan satu sumber data SQLite yang sama (`fastrack.db`):

1. **Warga** membuat laporan kerusakan -> status awal `PENDING` (*Menunggu Tinjauan*).
2. **Admin** meninjau laporan masuk -> dapat memilih **Terima** (`ACCEPTED`) atau **Tolak** dengan alasan (`REJECTED`).
3. **Admin** menugaskan laporan berstatus `ACCEPTED` ke salah satu **Petugas Lapangan** -> status menjadi `ASSIGNED` (*Ditugaskan*). Laporan yang ditolak (`REJECTED`) tidak dapat ditugaskan.
4. **Petugas** membuka detail tugas yang diberikan kepadanya -> menekan **Mulai Pengerjaan** (`IN_PROGRESS` / *Sedang Dikerjakan*).
5. **Petugas** hanya dapat menekan **Tandai Selesai** setelah pengerjaan dimulai (`IN_PROGRESS`), lalu mengisi catatan perbaikan -> status berubah menjadi `COMPLETED` (*Selesai*).
6. **Warga** dapat memantau perkembangan secara real-time beserta linimasa historis (`report_history`) pada halaman Detail Laporan.

---

## Daftar 16 Screen yang Diimplementasikan

| No | Role | Screen | Activity |
| :-: | :--- | :--- | :--- |
| 1 | Umum | Splash & Onboarding | `SplashActivity` |
| 2 | Umum | Login & Pemilih Demo | `LoginActivity` |
| 3 | Warga | Registrasi Akun Warga | `RegisterActivity` |
| 4 | Warga | Dashboard Warga | `CitizenHomeActivity` |
| 5 | Warga | Buat Laporan Kerusakan | `CreateReportActivity` |
| 6 | Warga | Daftar & Filter Laporan Saya | `CitizenReportsActivity` |
| 7 | Warga / Admin | Detail & Linimasa Laporan | `ReportDetailActivity` |
| 8 | Semua Role | Profil, Ubah Profil & Logout | `ProfileActivity` |
| 9 | Admin | Dashboard Operasional Admin | `AdminHomeActivity` |
| 10 | Admin | Kelola Seluruh Laporan Warga | `AdminReportsActivity` |
| 11 | Admin | Tinjau Laporan (Terima / Tolak) | `AdminReviewReportActivity` |
| 12 | Admin | Tugaskan Teknisi & Riwayat | `AdminAssignTechnicianActivity` |
| 13 | Admin | Statistik Laporan Aktual SQLite | `AdminStatisticsActivity` |
| 14 | Petugas | Dashboard Penugasan Petugas | `TechnicianHomeActivity` |
| 15 | Petugas | Daftar & Riwayat Tugas Saya | `TechnicianTasksActivity` |
| 16 | Petugas | Detail Tugas & Update Pengerjaan | `TechnicianTaskDetailActivity` |

---

## Struktur Package & Class

- **`com.example.rizky.model`**: `User` (abstract), `Citizen`, `Admin`, `Technician`, `Report`, `Assignment`, `ReportHistory`, `ReportStatus` (enum), `CategoryStat`, `ReportStatistics`.
- **`com.example.rizky.database`**: `DatabaseHelper`, `SessionManager`.
- **`com.example.rizky.repository`**: `UserRepository`, `ReportRepository`, `AssignmentRepository` (interface) beserta implementasi SQLite `SqliteUserRepository`, `SqliteReportRepository`, `SqliteAssignmentRepository`.
- **`com.example.rizky.service`**: `AuthService`, `ReportService`, `AssignmentService`, `ServiceLocator`.
- **`com.example.rizky.adapter`**: `CitizenReportAdapter`, `AdminReportAdapter`, `AssignmentHistoryAdapter`, `TechnicianTaskAdapter`, `ReportTimelineAdapter`, `CategoryStatAdapter`.
- **`com.example.rizky.ui`**: 16 Activity + `BottomNavHelper` + `UiFormatHelper`.

---

## Penerapan OOP & Prinsip SOLID

### Konsep OOP
1. **Encapsulation**: Seluruh field entitas (`User`, `Report`, `Assignment`, `ReportHistory`, `ReportStatistics`, `CategoryStat`) bersifat `private`/`protected` dengan akses terkontrol melalui getter/setter serta method domain seperti `matchesPassword()` dan validasi di layer `service`.
2. **Abstraction**: `User` adalah `abstract class` dengan abstract method (`getRoleCode()`, `getRoleDisplayName()`, `getDashboardSummaryTitle()`, `getExtraLabel()`, `getExtraValue()`); akses data diabstraksikan melalui interface `UserRepository`, `ReportRepository`, dan `AssignmentRepository`.
3. **Inheritance**: `Citizen`, `Admin`, dan `Technician` mewarisi atribut serta perilaku dasar dari `User`.
4. **Polymorphism**: Subclass `User` meng-override hak akses dan metadata profil secara spesifik (`Admin.canManageReports()` mengembalikan `true`, `Technician.canHandleAssignments()` mengembalikan `true`), sehingga `ProfileActivity`, `ReportService`, dan `UiFormatHelper` cukup bekerja dengan tipe parent `User`.

### Lima Prinsip SOLID
1. **Single Responsibility Principle (SRP)**:
   - Activity hanya mengatur tampilan dan interaksi UI.
   - `DatabaseHelper` khusus mengelola skema & koneksi SQLite, `SessionManager` khusus mengelola `SharedPreferences`.
   - `AuthService`, `ReportService`, dan `AssignmentService` masing-masing menangani aturan bisnis autentikasi, pelaporan, dan penugasan.
2. **Open/Closed Principle (OCP)**:
   - Hirarki `User` memungkinkan penambahan role baru tanpa mengubah alur login atau tampilan profil generik (`ProfileActivity`).
   - `ReportStatus` memetakan label dan pengelompokan status (`isWaitingReview()`, `isInProcess()`, `isFinalized()`) secara terpusat.
3. **Liskov Substitution Principle (LSP)**:
   - Objek `Citizen`, `Admin`, maupun `Technician` dapat disubstitusikan di mana pun tipe `User` digunakan (misalnya di `AuthService.login()`, `ProfileActivity`, `UiFormatHelper.navigateToRoleHome()`) tanpa melanggar kontrak parent class.
4. **Interface Segregation Principle (ISP)**:
   - Kontrak repository dipisah menjadi tiga interface kecil dan spesifik: `UserRepository`, `ReportRepository`, dan `AssignmentRepository`. `AuthService` hanya bergantung pada `UserRepository`, sedangkan `ReportService` hanya bergantung pada `ReportRepository`.
5. **Dependency Inversion Principle (DIP)**:
   - `AuthService`, `ReportService`, dan `AssignmentService` bergantung pada abstraksi interface repository (`UserRepository`, `ReportRepository`, `AssignmentRepository`), bukan langsung pada implementasi `Sqlite*Repository` atau `DatabaseHelper`. Dependensi disuntikkan via constructor injection oleh `ServiceLocator`.

---

## Class Diagram (Mermaid)

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -long id
        -String fullName
        -String email
        -String phone
        -String password
        -String avatarKey
        +getRoleCode()* String
        +getRoleDisplayName()* String
        +getDashboardSummaryTitle()* String
        +getExtraLabel()* String
        +getExtraValue()* String
        +canManageReports() boolean
        +canHandleAssignments() boolean
        +matchesPassword(String rawPassword) boolean
    }

    class Citizen {
        +getRoleCode() String
        +getRoleDisplayName() String
        +getDashboardSummaryTitle() String
        +getExtraLabel() String
        +getExtraValue() String
    }

    class Admin {
        -String department
        +getDepartment() String
        +canManageReports() boolean
        +getRoleCode() String
        +getRoleDisplayName() String
    }

    class Technician {
        -String specialty
        +getSpecialty() String
        +canHandleAssignments() boolean
        +getRoleCode() String
        +getRoleDisplayName() String
    }

    class ReportStatus {
        <<enumeration>>
        PENDING
        ACCEPTED
        REJECTED
        ASSIGNED
        IN_PROGRESS
        COMPLETED
        -String indonesianLabel
        +getIndonesianLabel() String
        +isWaitingReview() boolean
        +isInProcess() boolean
        +isFinalized() boolean
        +fromString(String value) ReportStatus
    }

    class Report {
        -long id
        -String reportCode
        -long reporterId
        -String category
        -String title
        -String description
        -String location
        -String photoPath
        -String priority
        -ReportStatus status
        -String rejectionReason
        -String repairNotes
        -long assignedTechnicianId
        -long createdAt
        -long updatedAt
    }

    class Assignment {
        -long id
        -String taskCode
        -long reportId
        -long technicianId
        -long adminId
        -String adminNotes
        -String repairNotes
        -ReportStatus status
        -long assignedAt
        -long startedAt
        -long completedAt
    }

    class ReportHistory {
        -long id
        -long reportId
        -ReportStatus status
        -String actorName
        -String note
        -long timestamp
    }

    class ReportStatistics {
        -int totalCount
        -int pendingCount
        -int inProgressCount
        -int completedCount
        -int rejectedCount
        -double avgResolutionDays
        -List~CategoryStat~ categoryStats
    }

    class CategoryStat {
        -String categoryName
        -int count
        -int percentage
    }

    class UserRepository {
        <<interface>>
        +findByEmail(String email) User
        +findById(long userId) User
        +findAllTechnicians() List~Technician~
        +insertCitizen(String fullName, String email, String phone, String password) long
        +updateProfile(long userId, String fullName, String phone) boolean
    }

    class ReportRepository {
        <<interface>>
        +insertReport(Report report) long
        +findById(long reportId) Report
        +findAll() List~Report~
        +findByReporterId(long reporterId) List~Report~
        +findByStatus(ReportStatus status) List~Report~
        +updateReportStatus(...) void
        +addHistory(ReportHistory history) void
        +findHistoryByReportId(long reportId) List~ReportHistory~
        +countReports() int
    }

    class AssignmentRepository {
        <<interface>>
        +insertAssignment(Assignment assignment) long
        +findById(long assignmentId) Assignment
        +findByReportId(long reportId) Assignment
        +findAll() List~Assignment~
        +findByTechnicianId(long technicianId) List~Assignment~
        +countActiveTasksByTechnician(long technicianId) int
        +updateAssignmentStatus(...) void
        +countAssignments() int
    }

    class DatabaseHelper {
        +onCreate(SQLiteDatabase db) void
        +onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) void
    }

    class SessionManager {
        +saveSession(long userId, String roleCode, boolean rememberEmail, String email) void
        +isLoggedIn() boolean
        +getLoggedInUserId() long
        +getLoggedInRoleCode() String
        +clearSession() void
    }

    class SqliteUserRepository {
        -DatabaseHelper dbHelper
    }

    class SqliteReportRepository {
        -DatabaseHelper dbHelper
    }

    class SqliteAssignmentRepository {
        -DatabaseHelper dbHelper
    }

    class AuthService {
        -UserRepository userRepository
        -SessionManager sessionManager
        +login(String email, String password, boolean rememberEmail) User
        +registerCitizen(...) User
        +getCurrentUser() User
        +updateProfile(long userId, String fullName, String phone) User
        +logout() void
    }

    class ReportService {
        -ReportRepository reportRepository
        +submitReport(...) Report
        +getReportsForUser(User user) List~Report~
        +searchAndFilter(List~Report~ source, String query, String filterKey) List~Report~
        +acceptReport(long reportId, User admin) void
        +rejectReport(long reportId, User admin, String reason) void
        +computeStatistics() ReportStatistics
    }

    class AssignmentService {
        -AssignmentRepository assignmentRepository
        -ReportRepository reportRepository
        -UserRepository userRepository
        +assignTechnician(long reportId, long technicianId, User admin, String adminNotes) Assignment
        +startWork(long assignmentId, User technician) Assignment
        +completeWork(long assignmentId, User technician, String repairNotes) Assignment
    }

    class ServiceLocator {
        -ServiceLocator instance
        +getInstance(Context context) ServiceLocator
        +getAuthService() AuthService
        +getReportService() ReportService
        +getAssignmentService() AssignmentService
    }

    User <|-- Citizen
    User <|-- Admin
    User <|-- Technician

    Report --> ReportStatus
    Assignment --> ReportStatus
    ReportHistory --> ReportStatus
    Report "1" *-- "0..*" ReportHistory : timeline
    Report "1" o-- "0..1" Assignment : handled by
    ReportStatistics "1" *-- "0..*" CategoryStat : breakdown

    UserRepository <|.. SqliteUserRepository
    ReportRepository <|.. SqliteReportRepository
    AssignmentRepository <|.. SqliteAssignmentRepository

    SqliteUserRepository --> DatabaseHelper
    SqliteReportRepository --> DatabaseHelper
    SqliteAssignmentRepository --> DatabaseHelper

    AuthService --> UserRepository
    AuthService --> SessionManager
    ReportService --> ReportRepository
    ReportService ..> ReportStatistics : computes
    AssignmentService --> AssignmentRepository
    AssignmentService --> ReportRepository
    AssignmentService --> UserRepository

    ServiceLocator o-- AuthService
    ServiceLocator o-- ReportService
    ServiceLocator o-- AssignmentService
    ServiceLocator o-- SessionManager
```
