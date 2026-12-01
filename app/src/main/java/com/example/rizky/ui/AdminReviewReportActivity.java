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
import androidx.core.content.ContextCompat;

import com.example.rizky.R;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

/**
 * Screen 11: Peninjauan Laporan oleh Admin (Terima Laporan atau Tolak dengan alasan).
 */
public class AdminReviewReportActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";

    private AuthService authService;
    private ReportService reportService;
    private long reportId;
    private User currentUser;

    private ImageView imgHeroPhoto;
    private TextView tvStatusBadge;
    private TextView tvReportCode;
    private TextView tvCreatedDate;
    private TextView tvReportTitle;
    private TextView tvReportLocation;
    private TextView tvAttrCategory;
    private TextView tvAttrPriority;
    private TextView tvReporterName;
    private TextView tvReporterPhone;
    private TextView tvDescription;
    private View cardOutcomeInfo;
    private TextView tvOutcomeTitle;
    private TextView tvOutcomeBody;
    private View layoutBottomActions;
    private Button btnRejectReport;
    private Button btnAcceptReport;
    private Button btnGoAssign;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_review_report);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();
        reportId = getIntent().getLongExtra(EXTRA_REPORT_ID, -1L);

        imgHeroPhoto = findViewById(R.id.imgHeroPhoto);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvReportCode = findViewById(R.id.tvReportCode);
        tvCreatedDate = findViewById(R.id.tvCreatedDate);
        tvReportTitle = findViewById(R.id.tvReportTitle);
        tvReportLocation = findViewById(R.id.tvReportLocation);
        tvAttrCategory = findViewById(R.id.tvAttrCategory);
        tvAttrPriority = findViewById(R.id.tvAttrPriority);
        tvReporterName = findViewById(R.id.tvReporterName);
        tvReporterPhone = findViewById(R.id.tvReporterPhone);
        tvDescription = findViewById(R.id.tvDescription);
        cardOutcomeInfo = findViewById(R.id.cardOutcomeInfo);
        tvOutcomeTitle = findViewById(R.id.tvOutcomeTitle);
        tvOutcomeBody = findViewById(R.id.tvOutcomeBody);
        layoutBottomActions = findViewById(R.id.layoutBottomActions);
        btnRejectReport = findViewById(R.id.btnRejectReport);
        btnAcceptReport = findViewById(R.id.btnAcceptReport);
        btnGoAssign = findViewById(R.id.btnGoAssign);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnAcceptReport.setOnClickListener(v -> acceptReport());
        btnRejectReport.setOnClickListener(v -> showRejectDialog());
        btnGoAssign.setOnClickListener(v -> openAssignScreen());
    }

    @Override
    protected void onResume() {
        super.onResume();
        currentUser = authService.getCurrentUser();
        if (currentUser == null || !currentUser.canManageReports()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        bindReport();
    }

    private void bindReport() {
        Report report = reportService.getReportById(reportId);
        if (report == null) {
            Toast.makeText(this, "Laporan tidak ditemukan.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        UiFormatHelper.bindPhoto(imgHeroPhoto, report.getPhotoPath(), report.getCategory());
        UiFormatHelper.styleStatusBadge(tvStatusBadge, report.getStatus());
        tvReportCode.setText(report.getReportCode());
        tvCreatedDate.setText(UiFormatHelper.formatDate(report.getCreatedAt()));
        tvReportTitle.setText(report.getTitle());
        tvReportLocation.setText(report.getLocation());
        tvAttrCategory.setText(report.getCategory());
        tvAttrPriority.setText(report.getPriority());
        tvReporterName.setText(report.getReporterName());
        tvReporterPhone.setText(report.getReporterPhone());
        tvDescription.setText(report.getDescription());

        ReportStatus status = report.getStatus();
        if (status == ReportStatus.PENDING) {
            cardOutcomeInfo.setVisibility(View.GONE);
            layoutBottomActions.setVisibility(View.VISIBLE);
            btnRejectReport.setVisibility(View.VISIBLE);
            btnAcceptReport.setVisibility(View.VISIBLE);
            btnGoAssign.setVisibility(View.GONE);
        } else if (status == ReportStatus.ACCEPTED) {
            cardOutcomeInfo.setVisibility(View.GONE);
            layoutBottomActions.setVisibility(View.VISIBLE);
            btnRejectReport.setVisibility(View.GONE);
            btnAcceptReport.setVisibility(View.GONE);
            btnGoAssign.setVisibility(View.VISIBLE);
        } else if (status == ReportStatus.REJECTED) {
            layoutBottomActions.setVisibility(View.GONE);
            cardOutcomeInfo.setVisibility(View.VISIBLE);
            cardOutcomeInfo.setBackgroundResource(R.drawable.bg_card_danger);
            int dangerText = ContextCompat.getColor(this, R.color.on_danger_container);
            tvOutcomeTitle.setTextColor(dangerText);
            tvOutcomeBody.setTextColor(dangerText);
            tvOutcomeTitle.setText("Laporan Ditolak");
            String reason = report.getRejectionReason() != null ? report.getRejectionReason() : "-";
            tvOutcomeBody.setText("Alasan: " + reason + "\n\nLaporan yang ditolak tidak dapat ditugaskan ke petugas.");
        } else {
            layoutBottomActions.setVisibility(View.GONE);
            cardOutcomeInfo.setVisibility(View.VISIBLE);
            cardOutcomeInfo.setBackgroundResource(status == ReportStatus.COMPLETED
                    ? R.drawable.bg_card_success
                    : R.drawable.bg_card_ice_blue);
            int infoColor = ContextCompat.getColor(this, status == ReportStatus.COMPLETED
                    ? R.color.on_success_container
                    : R.color.primary_navy);
            tvOutcomeTitle.setTextColor(infoColor);
            tvOutcomeBody.setTextColor(infoColor);
            tvOutcomeTitle.setText("Status: " + status.getIndonesianLabel());
            String tech = report.getAssignedTechnicianName() != null
                    ? report.getAssignedTechnicianName()
                    : "-";
            tvOutcomeBody.setText("Petugas ditugaskan: " + tech);
        }
    }

    private void acceptReport() {
        try {
            reportService.acceptReport(reportId, currentUser);
            Toast.makeText(this, "Laporan diterima. Silakan tugaskan petugas.", Toast.LENGTH_SHORT).show();
            openAssignScreen();
        } catch (IllegalStateException | IllegalArgumentException | SecurityException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void openAssignScreen() {
        Intent intent = new Intent(this, AdminAssignTechnicianActivity.class);
        intent.putExtra(AdminAssignTechnicianActivity.EXTRA_REPORT_ID, reportId);
        startActivity(intent);
        finish();
    }

    private void showRejectDialog() {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_reject_reason);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etReason = dialog.findViewById(R.id.etRejectReason);
        Button btnCancel = dialog.findViewById(R.id.btnCancelReject);
        Button btnConfirm = dialog.findViewById(R.id.btnConfirmReject);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            String reason = etReason.getText().toString().trim();
            try {
                reportService.rejectReport(reportId, currentUser, reason);
                dialog.dismiss();
                Toast.makeText(this, "Laporan telah ditolak.", Toast.LENGTH_SHORT).show();
                bindReport();
            } catch (IllegalArgumentException | IllegalStateException | SecurityException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }
}
