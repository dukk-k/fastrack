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
import com.example.rizky.adapter.CitizenReportAdapter;
import com.example.rizky.model.Report;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 6: Daftar Laporan Saya (Warga) dengan pencarian real-time dan filter status.
 */
public class CitizenReportsActivity extends AppCompatActivity {

    public static final String EXTRA_FILTER = "extra_filter";

    private AuthService authService;
    private ReportService reportService;

    private EditText etSearch;
    private TextView chipAll;
    private TextView chipPending;
    private TextView chipInProgress;
    private TextView chipCompleted;
    private RecyclerView rvReports;
    private TextView tvEmptyState;

    private CitizenReportAdapter adapter;
    private String currentFilter = "semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_citizen_reports);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();

        etSearch = findViewById(R.id.etSearch);
        chipAll = findViewById(R.id.chipAll);
        chipPending = findViewById(R.id.chipPending);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipCompleted = findViewById(R.id.chipCompleted);
        rvReports = findViewById(R.id.rvReports);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        rvReports.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CitizenReportAdapter(report -> {
            Intent intent = new Intent(this, ReportDetailActivity.class);
            intent.putExtra(ReportDetailActivity.EXTRA_REPORT_ID, report.getId());
            startActivity(intent);
        });
        rvReports.setAdapter(adapter);

        String extraFilter = getIntent().getStringExtra(EXTRA_FILTER);
        if (extraFilter != null && !extraFilter.isEmpty()) {
            currentFilter = extraFilter;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnNewReport).setOnClickListener(v ->
                startActivity(new Intent(this, CreateReportActivity.class)));
        findViewById(R.id.cardCreateBanner).setOnClickListener(v ->
                startActivity(new Intent(this, CreateReportActivity.class)));

        findViewById(R.id.btnResetFilter).setOnClickListener(v -> {
            etSearch.setText("");
            selectFilter("semua");
        });

        chipAll.setOnClickListener(v -> selectFilter("semua"));
        chipPending.setOnClickListener(v -> selectFilter("menunggu"));
        chipInProgress.setOnClickListener(v -> selectFilter("diproses"));
        chipCompleted.setOnClickListener(v -> selectFilter("selesai"));

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadAndFilterReports();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        updateChipStyles();
        BottomNavHelper.setupCitizenNav(this, findViewById(R.id.bottomNavCitizen), BottomNavHelper.TAB_REPORTS);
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
        loadAndFilterReports();
    }

    private void selectFilter(String filterKey) {
        currentFilter = filterKey;
        updateChipStyles();
        loadAndFilterReports();
    }

    private void updateChipStyles() {
        styleChip(chipAll, "semua".equals(currentFilter));
        styleChip(chipPending, "menunggu".equals(currentFilter));
        styleChip(chipInProgress, "diproses".equals(currentFilter));
        styleChip(chipCompleted, "selesai".equals(currentFilter));
    }

    private void styleChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(this, selected ? R.color.white : R.color.text_secondary));
    }

    private void loadAndFilterReports() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        List<Report> userReports = reportService.getReportsForUser(currentUser);
        String query = etSearch.getText().toString();
        List<Report> filtered = reportService.searchAndFilter(userReports, query, currentFilter);

        adapter.submitList(filtered);
        if (filtered.isEmpty()) {
            rvReports.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvReports.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }
}
