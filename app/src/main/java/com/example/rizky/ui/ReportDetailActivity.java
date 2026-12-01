package com.example.rizky.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.adapter.ReportTimelineAdapter;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportHistory;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.List;

/**
 * Screen 7: Detail Laporan & Linimasa Progres dinamis dari SQLite.
 */
public class ReportDetailActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";

    private ReportService reportService;
    private long reportId;

    private ImageView imgHeroPhoto;
    private TextView tvStatusBadge;
    private TextView tvReportCode;
    private TextView tvCreatedDate;
    private TextView tvReportTitle;
    private TextView tvReportLocation;
    private TextView tvAttrCategory;
    private TextView tvAttrTechnician;
    private TextView tvAttrPriority;
    private TextView tvAttrReporter;
    private TextView tvDescription;
    private TextView tvAdditionalInfo;
    private View cardRejectionReason;
    private TextView tvRejectionReason;
    private View cardRepairNotes;
    private TextView tvRepairNotes;
    private ReportTimelineAdapter timelineAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_detail);

        reportService = ServiceLocator.getInstance(this).getReportService();
        reportId = getIntent().getLongExtra(EXTRA_REPORT_ID, -1L);

        imgHeroPhoto = findViewById(R.id.imgHeroPhoto);
        tvStatusBadge = findViewById(R.id.tvStatusBadge);
        tvReportCode = findViewById(R.id.tvReportCode);
        tvCreatedDate = findViewById(R.id.tvCreatedDate);
        tvReportTitle = findViewById(R.id.tvReportTitle);
        tvReportLocation = findViewById(R.id.tvReportLocation);
        tvAttrCategory = findViewById(R.id.tvAttrCategory);
        tvAttrTechnician = findViewById(R.id.tvAttrTechnician);
        tvAttrPriority = findViewById(R.id.tvAttrPriority);
        tvAttrReporter = findViewById(R.id.tvAttrReporter);
        tvDescription = findViewById(R.id.tvDescription);
        tvAdditionalInfo = findViewById(R.id.tvAdditionalInfo);
        cardRejectionReason = findViewById(R.id.cardRejectionReason);
        tvRejectionReason = findViewById(R.id.tvRejectionReason);
        cardRepairNotes = findViewById(R.id.cardRepairNotes);
        tvRepairNotes = findViewById(R.id.tvRepairNotes);

        RecyclerView rvTimeline = findViewById(R.id.rvTimeline);
        rvTimeline.setLayoutManager(new LinearLayoutManager(this));
        timelineAdapter = new ReportTimelineAdapter();
        rvTimeline.setAdapter(timelineAdapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindReportDetail();
    }

    private void bindReportDetail() {
        Report report = reportService.getReportById(reportId);
        if (report == null) {
            Toast.makeText(this, "Data laporan tidak ditemukan.", Toast.LENGTH_SHORT).show();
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
        String techName = report.getAssignedTechnicianName();
        tvAttrTechnician.setText(techName != null && !techName.isEmpty() ? techName : "Belum Ada");
        tvAttrPriority.setText(report.getPriority());
        tvAttrReporter.setText(report.getReporterName());

        tvDescription.setText(report.getDescription());

        if (report.getAdditionalInfo() != null && !report.getAdditionalInfo().trim().isEmpty()) {
            tvAdditionalInfo.setVisibility(View.VISIBLE);
            tvAdditionalInfo.setText("Info Tambahan: " + report.getAdditionalInfo());
        } else {
            tvAdditionalInfo.setVisibility(View.GONE);
        }

        if (report.getStatus() == ReportStatus.REJECTED
                && report.getRejectionReason() != null
                && !report.getRejectionReason().trim().isEmpty()) {
            cardRejectionReason.setVisibility(View.VISIBLE);
            tvRejectionReason.setText(report.getRejectionReason());
        } else {
            cardRejectionReason.setVisibility(View.GONE);
        }

        if (report.getStatus() == ReportStatus.COMPLETED
                && report.getRepairNotes() != null
                && !report.getRepairNotes().trim().isEmpty()) {
            cardRepairNotes.setVisibility(View.VISIBLE);
            tvRepairNotes.setText(report.getRepairNotes());
        } else {
            cardRepairNotes.setVisibility(View.GONE);
        }

        List<ReportHistory> historyList = reportService.getTimeline(reportId);
        timelineAdapter.submitList(historyList);
    }
}
