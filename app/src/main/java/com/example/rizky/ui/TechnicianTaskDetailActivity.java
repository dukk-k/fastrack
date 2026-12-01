package com.example.rizky.ui;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.service.AssignmentService;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ServiceLocator;

/**
 * Screen 16: Detail Tugas & Pembaruan Status oleh Petugas Lapangan.
 * Menjamin tugas tidak dapat diselesaikan sebelum pengerjaan dimulai.
 */
public class TechnicianTaskDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ASSIGNMENT_ID = "extra_assignment_id";

    private AuthService authService;
    private AssignmentService assignmentService;
    private long assignmentId;
    private User currentUser;

    private ImageView imgHeroPhoto;
    private TextView tvStatusBadge;
    private TextView tvTaskCodes;
    private TextView tvAssignedDate;
    private TextView tvTaskTitle;
    private TextView tvTaskLocation;
    private TextView tvAttrCategory;
    private TextView tvAttrPriority;
    private TextView tvAttrAdmin;
    private TextView tvTaskDescription;
    private TextView tvAdminNotesHeader;
    private TextView tvAdminNotes;
    private View cardRepairOutcome;
    private TextView tvRepairOutcomeNotes;
    private View layoutBottomActions;
    private Button btnStartWork;
    private Button btnCompleteWork;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_technician_task_detail);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        assignmentService = locator.getAssignmentService();
        assignmentId = getIntent().getLongExtra(EXTRA_ASSIGNMENT_ID, -1L);

        imgHeroPhoto = findViewById(R.id.imgHeroPhoto);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvTaskCodes = findViewById(R.id.tvTaskCodes);
        tvAssignedDate = findViewById(R.id.tvAssignedDate);
        tvTaskTitle = findViewById(R.id.tvTaskTitle);
        tvTaskLocation = findViewById(R.id.tvTaskLocation);
        tvAttrCategory = findViewById(R.id.tvAttrCategory);
        tvAttrPriority = findViewById(R.id.tvAttrPriority);
        tvAttrAdmin = findViewById(R.id.tvAttrAdmin);
        tvTaskDescription = findViewById(R.id.tvTaskDescription);
        tvAdminNotesHeader = findViewById(R.id.tvAdminNotesHeader);
        tvAdminNotes = findViewById(R.id.tvAdminNotes);
        cardRepairOutcome = findViewById(R.id.cardRepairOutcome);
        tvRepairOutcomeNotes = findViewById(R.id.tvRepairOutcomeNotes);
        layoutBottomActions = findViewById(R.id.layoutBottomActions);
        btnStartWork = findViewById(R.id.btnStartWork);
        btnCompleteWork = findViewById(R.id.btnCompleteWork);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnStartWork.setOnClickListener(v -> startWork());
        btnCompleteWork.setOnClickListener(v -> showCompleteDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.canHandleAssignments()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        bindTaskDetail();
    }

    private void bindTaskDetail() {
        Assignment assignment = assignmentService.getAssignmentById(assignmentId);
        if (assignment == null) {
            Toast.makeText(this, "Data tugas tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        UiFormatHelper.bindPhoto(imgHeroPhoto, assignment.getReportPhotoPath(), assignment.getReportCategory());
        UiFormatHelper.styleStatusBadge(tvStatusBadge, assignment.getStatus());
        tvTaskCodes.setText(assignment.getTaskCode() + " • " + assignment.getReportCode());
        tvAssignedDate.setText(UiFormatHelper.formatDate(assignment.getAssignedAt()));
        tvTaskTitle.setText(assignment.getReportTitle());
        tvTaskLocation.setText(assignment.getReportLocation());
        tvAttrCategory.setText(assignment.getReportCategory());
        tvAttrPriority.setText(assignment.getReportPriority());
        tvAttrAdmin.setText(assignment.getAdminName());
        tvTaskDescription.setText(assignment.getReportDescription());
        tvAdminNotesHeader.setText("Catatan Admin (" + assignment.getAdminName() + ")");
        tvAdminNotes.setText(assignment.getAdminNotes());

        ReportStatus status = assignment.getStatus();
        if (status == ReportStatus.ASSIGNED) {
            cardRepairOutcome.setVisibility(View.GONE);
            layoutBottomActions.setVisibility(View.VISIBLE);
            btnStartWork.setVisibility(View.VISIBLE);
            btnCompleteWork.setVisibility(View.VISIBLE);
            btnCompleteWork.setEnabled(false);
            btnCompleteWork.setAlpha(0.45f);
        } else if (status == ReportStatus.IN_PROGRESS) {
            cardRepairOutcome.setVisibility(View.GONE);
            layoutBottomActions.setVisibility(View.VISIBLE);
            btnStartWork.setVisibility(View.GONE);
            btnCompleteWork.setVisibility(View.VISIBLE);
            btnCompleteWork.setEnabled(true);
            btnCompleteWork.setAlpha(1.0f);
        } else {
            layoutBottomActions.setVisibility(View.GONE);
            cardRepairOutcome.setVisibility(View.VISIBLE);
            tvRepairOutcomeNotes.setText(assignment.getRepairNotes() != null
                    ? assignment.getRepairNotes()
                    : "Perbaikan telah diselesaikan.");
        }
    }

    private void startWork() {
        try {
            assignmentService.startWork(assignmentId, currentUser);
            Toast.makeText(this, "Pengerjaan dimulai.", Toast.LENGTH_SHORT).show();
            bindTaskDetail();
        } catch (IllegalStateException | IllegalArgumentException | SecurityException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showCompleteDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_complete_task);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etNotes = dialog.findViewById(R.id.etRepairNotes);
        Button btnCancel = dialog.findViewById(R.id.btnCancelComplete);
        Button btnConfirm = dialog.findViewById(R.id.btnConfirmComplete);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            String notes = etNotes.getText().toString().trim();
            try {
                assignmentService.completeWork(assignmentId, currentUser, notes);
                dialog.dismiss();
                Toast.makeText(this, "Tugas berhasil diselesaikan!", Toast.LENGTH_SHORT).show();
                bindTaskDetail();
            } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }
}
