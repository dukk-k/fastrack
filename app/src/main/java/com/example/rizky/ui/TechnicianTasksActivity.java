package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.adapter.TechnicianTaskAdapter;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.User;
import com.example.rizky.service.AssignmentService;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 15: Daftar Tugas & Riwayat Tugas Petugas Lapangan.
 */
public class TechnicianTasksActivity extends AppCompatActivity {

    public static final String EXTRA_FILTER = "extra_filter";

    private AuthService authService;
    private AssignmentService assignmentService;

    private TextView tvTechBadge;
    private TextView tvTasksHeading;
    private TextView chipAll;
    private TextView chipAssigned;
    private TextView chipInProgress;
    private TextView chipCompleted;
    private RecyclerView rvTechTasks;
    private TextView tvEmptyState;

    private TechnicianTaskAdapter adapter;
    private String currentFilter = "semua";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_tasks);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        assignmentService = locator.getAssignmentService();

        tvTechBadge = findViewById(R.id.tvTechBadge);
        tvTasksHeading = findViewById(R.id.tvTasksHeading);
        chipAll = findViewById(R.id.chipAll);
        chipAssigned = findViewById(R.id.chipAssigned);
        chipInProgress = findViewById(R.id.chipInProgress);
        chipCompleted = findViewById(R.id.chipCompleted);
        rvTechTasks = findViewById(R.id.rvTechTasks);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        rvTechTasks.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TechnicianTaskAdapter(assignment -> {
            Intent intent = new Intent(this, TechnicianTaskDetailActivity.class);
            intent.putExtra(TechnicianTaskDetailActivity.EXTRA_ASSIGNMENT_ID, assignment.getId());
            startActivity(intent);
        });
        rvTechTasks.setAdapter(adapter);

        String extraFilter = getIntent().getStringExtra(EXTRA_FILTER);
        if (extraFilter != null && !extraFilter.isEmpty()) {
            currentFilter = extraFilter;
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        chipAll.setOnClickListener(v -> selectFilter("semua"));
        chipAssigned.setOnClickListener(v -> selectFilter("menunggu"));
        chipInProgress.setOnClickListener(v -> selectFilter("dikerjakan"));
        chipCompleted.setOnClickListener(v -> selectFilter("selesai"));

        syncNavAndChips();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        String extraFilter = intent.getStringExtra(EXTRA_FILTER);
        if (extraFilter != null && !extraFilter.isEmpty()) {
            currentFilter = extraFilter;
            syncNavAndChips();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTasks();
    }

    private void selectFilter(String filterKey) {
        currentFilter = filterKey;
        syncNavAndChips();
        loadTasks();
    }

    private void syncNavAndChips() {
        boolean isHistoryTab = "selesai".equals(currentFilter);
        tvTasksHeading.setText(isHistoryTab ? "Riwayat Tugas" : "Tugas Saya");
        BottomNavHelper.setupTechnicianNav(
                this,
                findViewById(R.id.bottomNavTech),
                isHistoryTab ? BottomNavHelper.TAB_STATS_OR_HISTORY : BottomNavHelper.TAB_REPORTS
        );

        styleChip(chipAll, "semua".equals(currentFilter));
        styleChip(chipAssigned, "menunggu".equals(currentFilter));
        styleChip(chipInProgress, "dikerjakan".equals(currentFilter));
        styleChip(chipCompleted, "selesai".equals(currentFilter));
    }

    private void styleChip(TextView chip, boolean selected) {
        chip.setBackgroundResource(selected ? R.drawable.bg_chip_selected : R.drawable.bg_chip_unselected);
        chip.setTextColor(ContextCompat.getColor(this, selected ? R.color.white : R.color.text_secondary));
    }

    private void loadTasks() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.canHandleAssignments()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        tvTechBadge.setText(currentUser.getFullName());

        List<Assignment> myTasks = assignmentService.getAssignmentsForTechnician(currentUser.getId());
        List<Assignment> filtered = assignmentService.filterAssignments(myTasks, currentFilter);

        adapter.submitList(filtered);
        if (filtered.isEmpty()) {
            rvTechTasks.setVisibility(View.GONE);
            tvEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvTechTasks.setVisibility(View.VISIBLE);
            tvEmptyState.setVisibility(View.GONE);
        }
    }
}
