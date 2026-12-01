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

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.rizky.R;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ServiceLocator;

/**
 * Screen 8: Profil Pengguna bersama untuk Warga, Admin, dan Petugas (Polimorfisme & LSP).
 */
public class ProfileActivity extends AppCompatActivity {

    private AuthService authService;
    private User currentUser;

    private ImageView imgProfileAvatar;
    private TextView tvProfileName;
    private TextView tvProfileRoleBadge;
    private TextView tvInfoName;
    private TextView tvInfoEmail;
    private TextView tvInfoPhone;
    private TextView tvInfoExtraLabel;
    private TextView tvInfoExtraValue;

    private View bottomNavCitizen;
    private View bottomNavAdmin;
    private View bottomNavTech;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        authService = ServiceLocator.getInstance(this).getAuthService();

        imgProfileAvatar = findViewById(R.id.imgProfileAvatar);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileRoleBadge = findViewById(R.id.tvProfileRoleBadge);
        tvInfoName = findViewById(R.id.tvInfoName);
        tvInfoEmail = findViewById(R.id.tvInfoEmail);
        tvInfoPhone = findViewById(R.id.tvInfoPhone);
        tvInfoExtraLabel = findViewById(R.id.tvInfoExtraLabel);
        tvInfoExtraValue = findViewById(R.id.tvInfoExtraValue);

        bottomNavCitizen = findViewById(R.id.bottomNavCitizen);
        bottomNavAdmin = findViewById(R.id.bottomNavAdmin);
        bottomNavTech = findViewById(R.id.bottomNavTech);

        findViewById(R.id.btnEditProfile).setOnClickListener(v -> showEditProfileDialog());
        findViewById(R.id.btnLogout).setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        bindProfile();
    }

    private void bindProfile() {
        currentUser = authService.getCurrentUser();
        if (currentUser == null) {
            goToLogin();
            return;
        }

        // Pemanggilan metode polimorfik melalui referensi tipe parent User (LSP)
        UiFormatHelper.bindAvatar(imgProfileAvatar, currentUser.getAvatarKey());
        tvProfileName.setText(currentUser.getFullName());
        tvProfileRoleBadge.setText(currentUser.getRoleDisplayName());
        tvInfoName.setText(currentUser.getFullName());
        tvInfoEmail.setText(currentUser.getEmail());
        tvInfoPhone.setText(currentUser.getPhone());
        tvInfoExtraLabel.setText(currentUser.getExtraLabel());
        tvInfoExtraValue.setText(currentUser.getExtraValue());

        bottomNavCitizen.setVisibility(View.GONE);
        bottomNavAdmin.setVisibility(View.GONE);
        bottomNavTech.setVisibility(View.GONE);

        if (currentUser.canManageReports()) {
            bottomNavAdmin.setVisibility(View.VISIBLE);
            BottomNavHelper.setupAdminNav(this, bottomNavAdmin, BottomNavHelper.TAB_PROFILE);
        } else if (currentUser.canHandleAssignments()) {
            bottomNavTech.setVisibility(View.VISIBLE);
            BottomNavHelper.setupTechnicianNav(this, bottomNavTech, BottomNavHelper.TAB_PROFILE);
        } else {
            bottomNavCitizen.setVisibility(View.VISIBLE);
            BottomNavHelper.setupCitizenNav(this, bottomNavCitizen, BottomNavHelper.TAB_PROFILE);
        }
    }

    private void showEditProfileDialog() {
        if (currentUser == null) {
            return;
        }
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_edit_profile);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etName = dialog.findViewById(R.id.etEditName);
        EditText etPhone = dialog.findViewById(R.id.etEditPhone);
        Button btnCancel = dialog.findViewById(R.id.btnCancelEdit);
        Button btnSave = dialog.findViewById(R.id.btnSaveProfile);

        etName.setText(currentUser.getFullName());
        etPhone.setText(currentUser.getPhone());

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();
            try {
                currentUser = authService.updateProfile(currentUser.getId(), newName, newPhone);
                dialog.dismiss();
                bindProfile();
                Toast.makeText(this, "Profil berhasil diperbarui.", Toast.LENGTH_SHORT).show();
            } catch (IllegalArgumentException | IllegalStateException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        dialog.show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Keluar Akun")
                .setMessage("Apakah Anda yakin ingin keluar dari sesi saat ini?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Keluar", (d, w) -> {
                    authService.logout();
                    goToLogin();
                })
                .show();
    }

    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
