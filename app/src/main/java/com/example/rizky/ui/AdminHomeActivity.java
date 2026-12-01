package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportStatistics;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 9: Dashboard Admin menampilkan metrik operasional dari SQLite dan laporan masuk terbaru.
 */
public class AdminHomeActivity extends AppCompatActivity {

    private AuthService authService;
    private ReportService reportService;

    private TextView tvAdminName;
    private TextView tvPendingCount;
    private TextView tvHeroActionHint;
    private TextView tvTotalCount;
    private TextView tvProcessCount;
    private TextView tvDoneCount;
    private View containerLatestAdminReport;
    private View cardLatestAdminReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();

        tvAdminName = findViewById(R.id.tvAdminName);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvHeroActionHint = findViewById(R.id.tvHeroActionHint);
        tvTotalCount = findViewById(R.id.tvTotalCount);
        tvProcessCount = findViewById(R.id.tvProcessCount);
        tvDoneCount = findViewById(R.id.tvDoneCount);
        containerLatestAdminReport = findViewById(R.id.containerLatestAdminReport);
        cardLatestAdminReport = findViewById(R.id.cardLatestAdminReport);

        findViewById(R.id.btnAdminBell).setOnClickListener(v -> openAdminReports("menunggu"));
        findViewById(R.id.cardHeroPending).setOnClickListener(v -> openAdminReports("menunggu"));
        findViewById(R.id.btnQuickReview).setOnClickListener(v -> openAdminReports("menunggu"));
        findViewById(R.id.btnQuickAssign).setOnClickListener(v ->
                startActivity(new Intent(this, AdminAssignTechnicianActivity.class)));
        findViewById(R.id.btnQuickStats).setOnClickListener(v ->
                startActivity(new Intent(this, AdminStatisticsActivity.class)));
        findViewById(R.id.btnQuickProfile).setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
        findViewById(R.id.tvSeeAllAdminReports).setOnClickListener(v -> openAdminReports("semua"));

        BottomNavHelper.setupAdminNav(this, findViewById(R.id.bottomNavAdmin), BottomNavHelper.TAB_HOME);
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
        if (!currentUser.canManageReports()) {
            UiFormatHelper.navigateToRoleHome(this, currentUser);
            return;
        }

        tvAdminName.setText(currentUser.getFullName());

        ReportStatistics stats = reportService.computeStatistics();
        tvPendingCount.setText(String.valueOf(stats.getPendingCount()));
        tvTotalCount.setText(String.valueOf(stats.getTotalCount()));
        tvProcessCount.setText(String.valueOf(stats.getInProgressCount()));
        tvDoneCount.setText(String.valueOf(stats.getCompletedCount()));

        if (stats.getPendingCount() > 0) {
            tvHeroActionHint.setText("Ketuk untuk meninjau laporan warga masuk");
        } else {
            tvHeroActionHint.setText("Semua laporan baru telah ditinjau");
        }

        List<Report> allReports = reportService.getReportsForUser(currentUser);
        Report featured = null;
        for (Report item : allReports) {
            if (item.getStatus() == ReportStatus.PENDING) {
                featured = item;
                break;
            }
        }
        if (featured == null && !allReports.isEmpty()) {
            featured = allReports.get(0);
        }

        if (featured == null) {
            containerLatestAdminReport.setVisibility(View.GONE);
        } else {
            containerLatestAdminReport.setVisibility(View.VISIBLE);
            bindFeaturedReport(featured);
        }
    }

    private void bindFeaturedReport(Report report) {
        ImageView imgPhoto = cardLatestAdminReport.findViewById(R.id.imgReportPhoto);
        TextView tvMeta = cardLatestAdminReport.findViewById(R.id.tvReportMeta);
        TextView tvStatus = cardLatestAdminReport.findViewById(R.id.tvStatusBadge);
        TextView tvTitle = cardLatestAdminReport.findViewById(R.id.tvReportTitle);
        TextView tvLocationDate = cardLatestAdminReport.findViewById(R.id.tvReportLocationDate);

        UiFormatHelper.bindPhoto(imgPhoto, report.getPhotoPath(), report.getCategory());
        tvMeta.setText(report.getReportCode() + " • " + report.getReporterName());
        tvTitle.setText(report.getTitle());
        tvLocationDate.setText(report.getLocation() + " • " + UiFormatHelper.formatShortDate(report.getCreatedAt()));
        UiFormatHelper.styleStatusBadge(tvStatus, report.getStatus());

        cardLatestAdminReport.setOnClickListener(v -> {
            if (report.getStatus() == ReportStatus.PENDING) {
                Intent intent = new Intent(this, AdminReviewReportActivity.class);
                intent.putExtra(AdminReviewReportActivity.EXTRA_REPORT_ID, report.getId());
                startActivity(intent);
            } else if (report.getStatus() == ReportStatus.ACCEPTED) {
                Intent intent = new Intent(this, AdminAssignTechnicianActivity.class);
                intent.putExtra(AdminAssignTechnicianActivity.EXTRA_REPORT_ID, report.getId());
                startActivity(intent);
            } else {
                Intent intent = new Intent(this, ReportDetailActivity.class);
                intent.putExtra(ReportDetailActivity.EXTRA_REPORT_ID, report.getId());
                startActivity(intent);
            }
        });
    }

    private void openAdminReports(String filter) {
        Intent intent = new Intent(this, AdminReportsActivity.class);
        intent.putExtra(AdminReportsActivity.EXTRA_FILTER, filter);
        startActivity(intent);
    }
}
