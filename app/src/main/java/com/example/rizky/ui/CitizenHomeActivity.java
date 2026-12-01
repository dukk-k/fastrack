package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 4: Dashboard Warga menampilkan ringkasan laporan aktif dari SQLite dan akses cepat.
 */
public class CitizenHomeActivity extends AppCompatActivity {

    private AuthService authService;
    private ReportService reportService;

    private ImageView imgCitizenAvatar;
    private TextView tvCitizenName;
    private TextView tvActiveCount;
    private TextView tvActiveReportTitle;
    private TextView tvActiveTechInfo;
    private TextView tvCountPending;
    private TextView tvCountInProgress;
    private TextView tvCountCompleted;
    private View cardHeroActive;
    private View containerLatestReport;
    private View cardLatestReport;
    private TextView tvNoLatestReport;

    private Report heroTargetReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_home);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();

        imgCitizenAvatar = findViewById(R.id.imgCitizenAvatar);
        tvCitizenName = findViewById(R.id.tvCitizenName);
        tvActiveCount = findViewById(R.id.tvActiveCount);
        tvActiveReportTitle = findViewById(R.id.tvActiveReportTitle);
        tvActiveTechInfo = findViewById(R.id.tvActiveTechInfo);
        tvCountPending = findViewById(R.id.tvCountPending);
        tvCountInProgress = findViewById(R.id.tvCountInProgress);
        tvCountCompleted = findViewById(R.id.tvCountCompleted);
        cardHeroActive = findViewById(R.id.cardHeroActive);
        containerLatestReport = findViewById(R.id.containerLatestReport);
        cardLatestReport = findViewById(R.id.cardLatestReport);
        tvNoLatestReport = findViewById(R.id.tvNoLatestReport);

        findViewById(R.id.btnNotifications).setOnClickListener(v -> openReportsWithFilter("diproses"));
        findViewById(R.id.btnQuickCreate).setOnClickListener(v ->
                startActivity(new Intent(this, CreateReportActivity.class)));
        findViewById(R.id.btnQuickReports).setOnClickListener(v -> openReportsWithFilter("semua"));
        findViewById(R.id.btnQuickTrack).setOnClickListener(v -> openReportsWithFilter("diproses"));
        findViewById(R.id.btnQuickHistory).setOnClickListener(v -> openReportsWithFilter("selesai"));
        findViewById(R.id.tvSeeAllReports).setOnClickListener(v -> openReportsWithFilter("semua"));

        cardHeroActive.setOnClickListener(v -> {
            if (heroTargetReport != null) {
                openReportDetail(heroTargetReport.getId());
            } else {
                openReportsWithFilter("semua");
            }
        });

        BottomNavHelper.setupCitizenNav(this, findViewById(R.id.bottomNavCitizen), BottomNavHelper.TAB_HOME);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboard();
    }

    private void refreshDashboard() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        if (currentUser.canManageReports() || currentUser.canHandleAssignments()) {
            UiFormatHelper.navigateToRoleHome(this, currentUser);
            return;
        }

        tvCitizenName.setText(currentUser.getFullName());
        UiFormatHelper.bindAvatar(imgCitizenAvatar, currentUser.getAvatarKey());

        List<Report> myReports = reportService.getReportsForUser(currentUser);
        int pendingCount = 0;
        int inProgressCount = 0;
        int completedCount = 0;
        Report activeCandidate = null;

        for (Report report : myReports) {
            ReportStatus status = report.getStatus();
            if (status == ReportStatus.PENDING) {
                pendingCount++;
                if (activeCandidate == null) {
                    activeCandidate = report;
                }
            } else if (status.isInProcess()) {
                inProgressCount++;
                if (activeCandidate == null || activeCandidate.getStatus() == ReportStatus.PENDING) {
                    activeCandidate = report;
                }
            } else if (status == ReportStatus.COMPLETED) {
                completedCount++;
            }
        }

        int totalActive = pendingCount + inProgressCount;
        heroTargetReport = activeCandidate;

        tvActiveCount.setText(String.valueOf(totalActive));
        if (activeCandidate != null) {
            tvActiveReportTitle.setText(activeCandidate.getTitle());
            String techInfo = activeCandidate.getAssignedTechnicianName() != null
                    && !activeCandidate.getAssignedTechnicianName().isEmpty()
                    ? "Petugas: " + activeCandidate.getAssignedTechnicianName()
                    : "Status: " + activeCandidate.getStatus().getIndonesianLabel();
            tvActiveTechInfo.setText(techInfo);
        } else {
            tvActiveReportTitle.setText("Belum ada laporan aktif");
            tvActiveTechInfo.setText("Ketuk Buat Laporan untuk melapor");
        }

        tvCountPending.setText(String.valueOf(pendingCount));
        tvCountInProgress.setText(String.valueOf(inProgressCount));
        tvCountCompleted.setText(String.valueOf(completedCount));

        if (myReports.isEmpty()) {
            containerLatestReport.setVisibility(View.GONE);
            tvNoLatestReport.setVisibility(View.VISIBLE);
        } else {
            containerLatestReport.setVisibility(View.VISIBLE);
            tvNoLatestReport.setVisibility(View.GONE);
            bindLatestReportCard(myReports.get(0));
        }
    }

    private void bindLatestReportCard(Report report) {
        ImageView imgPhoto = cardLatestReport.findViewById(R.id.imgReportPhoto);
        TextView tvMeta = cardLatestReport.findViewById(R.id.tvReportMeta);
        TextView tvStatus = cardLatestReport.findViewById(R.id.tvStatusBadge);
        TextView tvTitle = cardLatestReport.findViewById(R.id.tvReportTitle);
        TextView tvLocationDate = cardLatestReport.findViewById(R.id.tvReportLocationDate);

        UiFormatHelper.bindPhoto(imgPhoto, report.getPhotoPath(), report.getCategory());
        tvMeta.setText(report.getReportCode() + " • " + report.getCategory());
        tvTitle.setText(report.getTitle());
        tvLocationDate.setText(report.getLocation() + " • " + UiFormatHelper.formatShortDate(report.getCreatedAt()));
        UiFormatHelper.styleStatusBadge(tvStatus, report.getStatus());

        cardLatestReport.setOnClickListener(v -> openReportDetail(report.getId()));
    }

    private void openReportsWithFilter(String filter) {
        Intent intent = new Intent(this, CitizenReportsActivity.class);
        intent.putExtra(CitizenReportsActivity.EXTRA_FILTER, filter);
        startActivity(intent);
    }

    private void openReportDetail(long reportId) {
        Intent intent = new Intent(this, ReportDetailActivity.class);
        intent.putExtra(ReportDetailActivity.EXTRA_REPORT_ID, reportId);
        startActivity(intent);
    }
}
