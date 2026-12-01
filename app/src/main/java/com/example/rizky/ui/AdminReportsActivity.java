package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.adapter.AdminReportAdapter;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 10: Daftar Seluruh Laporan Warga untuk Admin dengan pencarian dan filter status.
 */
public class AdminReportsActivity extends AppCompatActivity {

    public static final String EXTRA_FILTER = "extra_filter";

    private AuthService authService;
    private ReportService reportService;

    private EditText etSearch;
    private TextView chipAll;
    private TextView chipPending;
    private TextView chipInProgress;
    private TextView chipCompleted;
    private TextView chipRejected;
    private RecyclerView rvAdminReports;
    private TextView tvEmptyState;

    private AdminReportAdapter adapter;
    private String currentFilter = "semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();

        etSearch = findViewById(R.id.etSearch);
        chipAll = findViewById(R.id.chipAll);
        chipPending = findViewById(R.id.chipPending);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipCompleted = findViewById(R.id.chipCompleted);
        chipRejected = findViewById(R.id.chipRejected);
        rvAdminReports = findViewById(R.id.rvAdminReports);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        rvAdminReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminReportAdapter(this::handleReportClick);
        rvAdminReports.setAdapter(adapter);

        String extraFilter = getIntent().getStringExtra(EXTRA_FILTER);
        if (extraFilter != null && !extraFilter.isEmpty()) {
            currentFilter = extraFilter;
        }

        findViewById(R.id.btnResetFilter).setOnClickListener(v -> {
            etSearch.setText("");
            selectFilter("semua");
        });

        chipAll.setOnClickListener(v -> selectFilter("semua"));
        chipPending.setOnClickListener(v -> selectFilter("menunggu"));
        chipInProgress.setOnClickListener(v -> selectFilter("diproses"));
        chipCompleted.setOnClickListener(v -> selectFilter("selesai"));
        chipRejected.setOnClickListener(v -> selectFilter("ditolak"));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadReports();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateChipStyles();
        BottomNavHelper.setupAdminNav(this, findViewById(R.id.bottomNavAdmin), BottomNavHelper.TAB_REPORTS);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String extraFilter = intent.getStringExtra(EXTRA_FILTER);
        if (extraFilter != null && !extraFilter.isEmpty()) {
            currentFilter = extraFilter;
            updateChipStyles();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReports();
    }

    private void handleReportClick(Report report) {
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
    }

    private void selectFilter(String filterKey) {
        currentFilter = filterKey;
        updateChipStyles();
        loadReports();
    }

    private void updateChipStyles() {
        styleChip(chipAll, "semua".equals(currentFilter));
        styleChip(chipPending, "menunggu".equals(currentFilter));
        styleChip(chipInProgress, "diproses".equals(currentFilter));
        styleChip(chipCompleted, "selesai".equals(currentFilter));
        styleChip(chipRejected, "ditolak".equals(currentFilter));
    }

    private void styleChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(this, selected ? R.color.white : R.color.text_secondary));
    }

    private void loadReports() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.canManageReports()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        List<Report> allReports = reportService.getReportsForUser(currentUser);
        String query = etSearch.getText().toString();
        List<Report> filtered = reportService.searchAndFilter(allReports, query, currentFilter);

        adapter.submitList(filtered);
        if (filtered.isEmpty()) {
            rvAdminReports.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvAdminReports.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }
}
