package com.example.rizky.service;

import android.content.Context;

import com.example.rizky.database.DatabaseHelper;
import com.example.rizky.database.SessionManager;
import com.example.rizky.repository.AssignmentRepository;
import com.example.rizky.repository.ReportRepository;
import com.example.rizky.repository.SqliteAssignmentRepository;
import com.example.rizky.repository.SqliteReportRepository;
import com.example.rizky.repository.SqliteUserRepository;
import com.example.rizky.repository.UserRepository;

/**
 * Penyedia dependensi tunggal dengan manual constructor injection (tanpa Hilt/Dagger).
 */
public class ServiceLocator {
    private static volatile ServiceLocator instance;

    private final SessionManager sessionManager;
    private final AuthService authService;
    private final ReportService reportService;
    private final AssignmentService assignmentService;

    private ServiceLocator(Context context) {
        Context appContext = context.getApplicationContext();
        DatabaseHelper dbHelper = new DatabaseHelper(appContext);
        this.sessionManager = new SessionManager(appContext);

        UserRepository userRepository = new SqliteUserRepository(dbHelper);
        ReportRepository reportRepository = new SqliteReportRepository(dbHelper);
        AssignmentRepository assignmentRepository = new SqliteAssignmentRepository(dbHelper);

        this.authService = new AuthService(userRepository, sessionManager);
        this.reportService = new ReportService(reportRepository);
        this.assignmentService = new AssignmentService(assignmentRepository, reportRepository, userRepository);
    }

    public static ServiceLocator getInstance(Context context) {
        if (instance == null) {
            synchronized (ServiceLocator.class) {
                if (instance == null) {
                    instance = new ServiceLocator(context);
                }
            }
        }
        return instance;
    }

    public SessionManager getSessionManager() {
        return sessionManager;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public ReportService getReportService() {
        return reportService;
    }

    public AssignmentService getAssignmentService() {
        return assignmentService;
    }
}
