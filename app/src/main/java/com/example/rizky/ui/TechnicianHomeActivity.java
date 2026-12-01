package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.service.AssignmentService;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 14: Dashboard Petugas Lapangan menampilkan tugas aktif yang ditugaskan kepadanya.
 */
public class TechnicianHomeActivity extends AppCompatActivity {

    private AuthService authService;
    private AssignmentService assignmentService;

    private TextView tvTechName;
    private TextView tvTechActiveCount;
    private TextView tvTechHeroTitle;
    private TextView tvTechHeroSubtitle;
    private TextView tvTechAssignedCount;
    private TextView tvTechInProgressCount;
    private TextView tvTechCompletedCount;
    private View containerLatestTask;
    private View cardLatestTask;
    private TextView tvNoTasks;

    private Assignment heroAssignment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_home);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        assignmentService = locator.getAssignmentService();

        tvTechName = findViewById(R.id.tvTechName);
        tvTechActiveCount = findViewById(R.id.tvTechActiveCount);
        tvTechHeroTitle = findViewById(R.id.tvTechHeroTitle);
        tvTechHeroSubtitle = findViewById(R.id.tvTechHeroSubtitle);
        tvTechAssignedCount = findViewById(R.id.tvTechAssignedCount);
        tvTechInProgressCount = findViewById(R.id.tvTechInProgressCount);
        tvTechCompletedCount = findViewById(R.id.tvTechCompletedCount);
        containerLatestTask = findViewById(R.id.containerLatestTask);
        cardLatestTask = findViewById(R.id.cardLatestTask);
        tvNoTasks = findViewById(R.id.tvNoTasks);

        findViewById(R.id.cardHeroTasks).setOnClickListener(v -> {
            if (heroAssignment != null) {
                openTaskDetail(heroAssignment.getId());
            } else {
                openAllTasks();
            }
        });
        findViewById(R.id.tvSeeAllTasks).setOnClickListener(v -> openAllTasks());

        BottomNavHelper.setupTechnicianNav(this, findViewById(R.id.bottomNavTech), BottomNavHelper.TAB_HOME);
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
        if (!currentUser.canHandleAssignments()) {
            UiFormatHelper.navigateToRoleHome(this, currentUser);
            return;
        }

        tvTechName.setText(currentUser.getFullName());

        List<Assignment> myTasks = assignmentService.getAssignmentsForTechnician(currentUser.getId());
        int assignedCount = 0;
        int inProgressCount = 0;
        int completedCount = 0;
        Assignment activeCandidate = null;

        for (Assignment item : myTasks) {
            if (item.getStatus() == ReportStatus.ASSIGNED) {
                assignedCount++;
                if (activeCandidate == null) {
                    activeCandidate = item;
                }
            } else if (item.getStatus() == ReportStatus.IN_PROGRESS) {
                inProgressCount++;
                if (activeCandidate == null || activeCandidate.getStatus() != ReportStatus.IN_PROGRESS) {
                    activeCandidate = item;
                }
            } else if (item.getStatus() == ReportStatus.COMPLETED) {
                completedCount++;
            }
        }

        if (activeCandidate == null && !myTasks.isEmpty()) {
            activeCandidate = myTasks.get(0);
        }

        heroAssignment = activeCandidate;
        tvTechActiveCount.setText(String.valueOf(assignedCount + inProgressCount));
        tvTechAssignedCount.setText(String.valueOf(assignedCount));
        tvTechInProgressCount.setText(String.valueOf(inProgressCount));
        tvTechCompletedCount.setText(String.valueOf(completedCount));

        if (activeCandidate != null) {
            tvTechHeroTitle.setText(activeCandidate.getReportTitle());
            tvTechHeroSubtitle.setText(activeCandidate.getTaskCode() + " • " + activeCandidate.getStatus().getIndonesianLabel());
        } else {
            tvTechHeroTitle.setText("Belum ada tugas aktif");
            tvTechHeroSubtitle.setText("Menunggu penugasan dari admin");
        }

        if (myTasks.isEmpty()) {
            containerLatestTask.setVisibility(View.GONE);
            tvNoTasks.setVisibility(View.VISIBLE);
        } else {
            containerLatestTask.setVisibility(View.VISIBLE);
            tvNoTasks.setVisibility(View.GONE);
            bindLatestTaskCard(myTasks.get(0));
        }
    }

    private void bindLatestTaskCard(Assignment task) {
        ImageView imgPhoto = cardLatestTask.findViewById(R.id.imgReportPhoto);
        TextView tvMeta = cardLatestTask.findViewById(R.id.tvReportMeta);
        TextView tvStatus = cardLatestTask.findViewById(R.id.tvStatusBadge);
        TextView tvTitle = cardLatestTask.findViewById(R.id.tvReportTitle);
        TextView tvLocationDate = cardLatestTask.findViewById(R.id.tvReportLocationDate);

        UiFormatHelper.bindPhoto(imgPhoto, task.getReportPhotoPath(), task.getReportCategory());
        tvMeta.setText(task.getTaskCode() + " • " + task.getReportCategory());
        tvTitle.setText(task.getReportTitle());
        tvLocationDate.setText(task.getReportLocation() + " • " + UiFormatHelper.formatShortDate(task.getAssignedAt()));
        UiFormatHelper.styleStatusBadge(tvStatus, task.getStatus());

        cardLatestTask.setOnClickListener(v -> openTaskDetail(task.getId()));
    }

    private void openAllTasks() {
        Intent intent = new Intent(this, TechnicianTasksActivity.class);
        intent.putExtra(TechnicianTasksActivity.EXTRA_FILTER, "semua");
        startActivity(intent);
    }

    private void openTaskDetail(long assignmentId) {
        Intent intent = new Intent(this, TechnicianTaskDetailActivity.class);
        intent.putExtra(TechnicianTaskDetailActivity.EXTRA_ASSIGNMENT_ID, assignmentId);
        startActivity(intent);
    }
}
