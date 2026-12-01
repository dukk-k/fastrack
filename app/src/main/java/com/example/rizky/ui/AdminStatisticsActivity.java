package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.adapter.CategoryStatAdapter;
import com.example.rizky.model.ReportStatistics;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.Locale;

/**
 * Screen 13: Statistik & Ringkasan Laporan yang dihitung langsung dari data SQLite.
 */
public class AdminStatisticsActivity extends AppCompatActivity {

    private AuthService authService;
    private ReportService reportService;

    private TextView tvStatTotal;
    private TextView tvStatCompleted;
    private TextView tvStatActive;
    private TextView tvStatRejected;
    private TextView tvAvgResolution;
    private CategoryStatAdapter categoryAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_statistics);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();

        tvStatTotal = findViewById(R.id.tvStatTotal);
        tvStatCompleted = findViewById(R.id.tvStatCompleted);
        tvStatActive = findViewById(R.id.tvStatActive);
        tvStatRejected = findViewById(R.id.tvStatRejected);
        tvAvgResolution = findViewById(R.id.tvAvgResolution);

        RecyclerView rvCategory = findViewById(R.id.rvCategoryStats);
        rvCategory.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryStatAdapter();
        rvCategory.setAdapter(categoryAdapter);

        BottomNavHelper.setupAdminNav(this, findViewById(R.id.bottomNavAdmin), BottomNavHelper.TAB_STATS_OR_HISTORY);
    }

    @Override
    protected void onResume() {
        super.onResume();
        User currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.canManageReports()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        loadStatistics();
    }

    private void loadStatistics() {
        ReportStatistics stats = reportService.computeStatistics();
        tvStatTotal.setText(String.valueOf(stats.getTotalCount()));
        tvStatCompleted.setText(String.valueOf(stats.getCompletedCount()));
        tvStatActive.setText(String.valueOf(stats.getPendingCount() + stats.getInProgressCount()));
        tvStatRejected.setText(String.valueOf(stats.getRejectedCount()));

        if (stats.getCompletedCount() > 0) {
            tvAvgResolution.setText(String.format(new Locale("id", "ID"), "%.1f Hari", stats.getAvgResolutionDays()));
        } else {
            tvAvgResolution.setText("Belum Ada");
        }

        categoryAdapter.submitList(stats.getCategoryStats());
    }
}
