package com.example.rizky.ui;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.Report;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ReportService;
import com.example.rizky.service.ServiceLocator;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Screen 5: Form Buat Laporan Kerusakan oleh Warga.
 */
public class CreateReportActivity extends AppCompatActivity {

    private AuthService authService;
    private ReportService reportService;

    private Spinner spinnerCategory;
    private EditText etTitle;
    private EditText etDescription;
    private EditText etLocation;
    private EditText etAdditionalInfo;
    private ImageView imgPhotoPreview;
    private TextView tvPhotoBadge;

    private String savedPhotoPath;

    private final ActivityResultLauncher<Void> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(),
            bitmap -> {
                if (bitmap != null) {
                    saveAndDisplayBitmap(bitmap, "Foto Kamera Tersimpan");
                }
            }
    );

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    loadFromUri(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_report);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        reportService = locator.getReportService();

        spinnerCategory = findViewById(R.id.spinnerCategory);
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etLocation = findViewById(R.id.etLocation);
        etAdditionalInfo = findViewById(R.id.etAdditionalInfo);
        imgPhotoPreview = findViewById(R.id.imgPhotoPreview);
        tvPhotoBadge = findViewById(R.id.tvPhotoBadge);

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                ReportService.CATEGORIES
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (savedPhotoPath == null) {
                    String selectedCategory = ReportService.CATEGORIES.get(position);
                    UiFormatHelper.bindPhoto(imgPhotoPreview, null, selectedCategory);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
        findViewById(R.id.btnCamera).setOnClickListener(v -> cameraLauncher.launch(null));
        findViewById(R.id.btnGallery).setOnClickListener(v -> galleryLauncher.launch("image/*"));
        findViewById(R.id.btnSubmitReport).setOnClickListener(v -> submitReport());
    }

    private void loadFromUri(Uri uri) {
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input != null) {
                Bitmap bitmap = BitmapFactory.decodeStream(input);
                if (bitmap != null) {
                    saveAndDisplayBitmap(bitmap, "Foto Galeri Tersimpan");
                } else {
                    Toast.makeText(this, "Gagal membaca gambar yang dipilih.", Toast.LENGTH_SHORT).show();
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Gagal memuat foto dari galeri.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveAndDisplayBitmap(Bitmap bitmap, String badgeLabel) {
        try {
            File photoDir = new File(getFilesDir(), "report_photos");
            if (!photoDir.exists() && !photoDir.mkdirs()) {
                Toast.makeText(this, "Gagal membuat folder foto.", Toast.LENGTH_SHORT).show();
                return;
            }
            File outputFile = new File(photoDir, "photo_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(outputFile)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            }
            savedPhotoPath = outputFile.getAbsolutePath();
            imgPhotoPreview.setImageBitmap(bitmap);
            tvPhotoBadge.setText(badgeLabel);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyimpan foto lokal.", Toast.LENGTH_SHORT).show();
        }
    }

    private void submitReport() {
        User currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        String category = (String) spinnerCategory.getSelectedItem();
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String additionalInfo = etAdditionalInfo.getText().toString().trim();

        try {
            Report submitted = reportService.submitReport(
                    currentUser,
                    category,
                    title,
                    description,
                    location,
                    additionalInfo,
                    savedPhotoPath
            );
            showSubmittedDialog(submitted);
        } catch (IllegalArgumentException | IllegalStateException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showSubmittedDialog(Report submitted) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_report_submitted);
        dialog.setCancelable(false);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvCode = dialog.findViewById(R.id.tvSubmittedCode);
        Button btnViewReports = dialog.findViewById(R.id.btnViewMyReports);
        tvCode.setText(submitted.getReportCode());

        btnViewReports.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(this, CitizenReportsActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        dialog.show();
    }
}
