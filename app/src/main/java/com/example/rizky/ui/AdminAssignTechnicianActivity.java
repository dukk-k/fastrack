package com.example.rizky.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rizky.R;
import com.example.rizky.adapter.AssignmentHistoryAdapter;
import com.example.rizky.model.Assignment;
import com.example.rizky.model.Report;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.Technician;
import com.example.rizky.model.User;
import com.example.rizky.service.AssignmentService;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.util.ArrayList;
import java.util.List;

/**
 * Screen 12: Penugasan Teknisi oleh Admin + Riwayat Penugasan.
 */
public class AdminAssignTechnicianActivity extends AppCompatActivity {

    public static final String EXTRA_REPORT_ID = "extra_report_id";

    private AuthService authService;
    private ReportService reportService;
    private AssignmentService assignmentService;

    private User currentUser;
    private long passedReportId = -1L;

    private TextView tvHeaderStatusBadge;
    private TextView tvHeaderReportCode;
    private View cardReportSelector;
    private Spinner spinnerAcceptedReports;
    private View cardNoAcceptedReports;
    private View cardSelectedReport;
    private TextView tvTargetReportTitle;
    private TextView tvTargetReportMeta;
    private View cardAssignForm;
    private Spinner spinnerTechnician;
    private TextView tvSelectedTechName;
    private TextView tvSelectedTechSpecialty;
    private TextView tvSelectedTechActiveCount;
    private EditText etAdminNotes;

    private AssignmentHistoryAdapter historyAdapter;
    private final List<Report> acceptedReports = new ArrayList<>();
    private final List<Technician> technicians = new ArrayList<>();
    private Report targetReport;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_assign_technician);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();
        assignmentService = locator.getAssignmentService();

        passedReportId = getIntent().getLongExtra(EXTRA_REPORT_ID, -1L);

        tvHeaderStatusBadge = findViewById(R.id.tvHeaderStatusBadge);
        tvHeaderReportCode = findViewById(R.id.tvHeaderReportCode);
        cardReportSelector = findViewById(R.id.cardReportSelector);
        spinnerAcceptedReports = findViewById(R.id.spinnerAcceptedReports);
        cardNoAcceptedReports = findViewById(R.id.cardNoAcceptedReports);
        cardSelectedReport = findViewById(R.id.cardSelectedReport);
        tvTargetReportTitle = findViewById(R.id.tvTargetReportTitle);
        tvTargetReportMeta = findViewById(R.id.tvTargetReportMeta);
        cardAssignForm = findViewById(R.id.cardAssignForm);
        spinnerTechnician = findViewById(R.id.spinnerTechnician);
        tvSelectedTechName = findViewById(R.id.tvSelectedTechName);
        tvSelectedTechSpecialty = findViewById(R.id.tvSelectedTechSpecialty);
        tvSelectedTechActiveCount = findViewById(R.id.tvSelectedTechActiveCount);
        etAdminNotes = findViewById(R.id.etAdminNotes);

        RecyclerView rvHistory = findViewById(R.id.rvAssignmentHistory);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new AssignmentHistoryAdapter();
        rvHistory.setAdapter(historyAdapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnAssignNow).setOnClickListener(v -> submitAssignment());

        spinnerAcceptedReports.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < acceptedReports.size()) {
                    targetReport = acceptedReports.get(position);
                    bindTargetReport(targetReport);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinnerTechnician.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < technicians.size()) {
                    bindSelectedTechnician(technicians.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        BottomNavHelper.setupAdminNav(this, findViewById(R.id.bottomNavAdmin), BottomNavHelper.TAB_CREATE_OR_ASSIGN);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        passedReportId = intent.getLongExtra(EXTRA_REPORT_ID, -1L);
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
        loadScreenData();
    }

    private void loadScreenData() {
        technicians.clear();
        technicians.addAll(assignmentService.getTechnicians());
        List<String> techLabels = new ArrayList<>();
        for (Technician tech : technicians) {
            int active = assignmentService.getActiveTaskCount(tech.getId());
            techLabels.add(tech.getFullName() + " (" + active + " aktif)");
        }
        ArrayAdapter<String> techAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                techLabels
        );
        techAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTechnician.setAdapter(techAdapter);
        if (!technicians.isEmpty()) {
            bindSelectedTechnician(technicians.get(0));
        }

        Report specificReport = passedReportId > 0 ? reportService.getReportById(passedReportId) : null;
        if (specificReport != null && specificReport.getStatus() == ReportStatus.ACCEPTED) {
            targetReport = specificReport;
            cardReportSelector.setVisibility(View.GONE);
            cardNoAcceptedReports.setVisibility(View.GONE);
            cardSelectedReport.setVisibility(View.VISIBLE);
            cardAssignForm.setVisibility(View.VISIBLE);
            bindTargetReport(specificReport);
        } else {
            if (specificReport != null && specificReport.getStatus() == ReportStatus.REJECTED) {
                Toast.makeText(this, "Laporan yang ditolak tidak dapat ditugaskan.", Toast.LENGTH_SHORT).show();
            }
            passedReportId = -1L;
            acceptedReports.clear();
            acceptedReports.addAll(reportService.getAcceptedReportsReadyForAssignment());

            if (acceptedReports.isEmpty()) {
                targetReport = null;
                cardReportSelector.setVisibility(View.GONE);
                cardSelectedReport.setVisibility(View.GONE);
                cardAssignForm.setVisibility(View.GONE);
                cardNoAcceptedReports.setVisibility(View.VISIBLE);
                tvHeaderReportCode.setText("TUGAS");
                tvHeaderStatusBadge.setText("Siap: 0");
                tvHeaderStatusBadge.setBackgroundResource(R.drawable.bg_pill_light_blue);
            } else {
                cardNoAcceptedReports.setVisibility(View.GONE);
                cardReportSelector.setVisibility(View.VISIBLE);
                cardSelectedReport.setVisibility(View.VISIBLE);
                cardAssignForm.setVisibility(View.VISIBLE);

                List<String> reportLabels = new ArrayList<>();
                for (Report r : acceptedReports) {
                    reportLabels.add(r.getReportCode() + " • " + r.getTitle());
                }
                ArrayAdapter<String> reportAdapter = new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        reportLabels
                );
                reportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerAcceptedReports.setAdapter(reportAdapter);
                targetReport = acceptedReports.get(0);
                bindTargetReport(targetReport);
            }
        }

        List<Assignment> history = assignmentService.getAllAssignments();
        historyAdapter.submitList(history);
    }

    private void bindTargetReport(Report report) {
        tvHeaderReportCode.setText(report.getReportCode());
        UiFormatHelper.styleStatusBadge(tvHeaderStatusBadge, report.getStatus());
        tvTargetReportTitle.setText(report.getTitle());
        tvTargetReportMeta.setText(report.getCategory() + " • " + report.getLocation());
    }

    private void bindSelectedTechnician(Technician tech) {
        tvSelectedTechName.setText(tech.getFullName());
        tvSelectedTechSpecialty.setText(tech.getSpecialty());
        int active = assignmentService.getActiveTaskCount(tech.getId());
        tvSelectedTechActiveCount.setText(active + " Tugas Aktif");
    }

    private void submitAssignment() {
        if (targetReport == null) {
            Toast.makeText(this, "Tidak ada laporan yang dipilih.", Toast.LENGTH_SHORT).show();
            return;
        }
        int techPos = spinnerTechnician.getSelectedItemPosition();
        if (techPos < 0 || techPos >= technicians.size()) {
            Toast.makeText(this, "Pilih petugas lapangan terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }
        Technician selectedTech = technicians.get(techPos);
        String notes = etAdminNotes.getText().toString().trim();

        try {
            assignmentService.assignTechnician(targetReport.getId(), selectedTech.getId(), currentUser, notes);
            Toast.makeText(this, "Berhasil menugaskan " + selectedTech.getFullName(), Toast.LENGTH_SHORT).show();
            etAdminNotes.setText("");
            passedReportId = -1L;
            loadScreenData();
        } catch (IllegalStateException | IllegalArgumentException | SecurityException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
