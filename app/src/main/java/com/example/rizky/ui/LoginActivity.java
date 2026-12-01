package com.example.rizky.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.rizky.R;
import com.example.rizky.database.SessionManager;
import com.example.rizky.model.User;
import com.example.rizky.service.AuthService;
import com.example.rizky.service.ServiceLocator;

/**
 * Screen 2: Halaman Masuk (Login) dengan pemilih akun demo per role.
 */
public class LoginActivity extends AppCompatActivity {

    private AuthService authService;
    private SessionManager sessionManager;

    private View btnDemoCitizen;
    private View btnDemoAdmin;
    private View btnDemoTech;
    private ImageView iconDemoCitizen;
    private ImageView iconDemoAdmin;
    private ImageView iconDemoTech;
    private TextView labelDemoCitizen;
    private TextView labelDemoAdmin;
    private TextView labelDemoTech;

    private EditText etEmail;
    private EditText etPassword;
    private ImageView btnTogglePassword;
    private CheckBox cbRememberMe;
    private boolean passwordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ServiceLocator locator = ServiceLocator.getInstance(this);
        authService = locator.getAuthService();
        sessionManager = locator.getSessionManager();

        User existing = authService.getCurrentUser();
        if (existing != null) {
            UiFormatHelper.navigateToRoleHome(this, existing);
            return;
        }

        setContentView(R.layout.activity_login);

        btnDemoCitizen = findViewById(R.id.btnDemoCitizen);
        btnDemoAdmin = findViewById(R.id.btnDemoAdmin);
        btnDemoTech = findViewById(R.id.btnDemoTech);
        iconDemoCitizen = findViewById(R.id.iconDemoCitizen);
        iconDemoAdmin = findViewById(R.id.iconDemoAdmin);
        iconDemoTech = findViewById(R.id.iconDemoTech);
        labelDemoCitizen = findViewById(R.id.labelDemoCitizen);
        labelDemoAdmin = findViewById(R.id.labelDemoAdmin);
        labelDemoTech = findViewById(R.id.labelDemoTech);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        cbRememberMe = findViewById(R.id.cbRememberMe);
        TextView tvForgotPassword = findViewById(R.id.tvForgotPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvGoRegister = findViewById(R.id.tvGoRegister);

        cbRememberMe.setChecked(sessionManager.isRememberEmailEnabled());
        String savedEmail = sessionManager.getSavedEmail();
        if (savedEmail != null && !savedEmail.isEmpty()) {
            etEmail.setText(savedEmail);
            highlightRoleByEmail(savedEmail);
        } else {
            selectDemoRole(User.ROLE_CITIZEN);
        }

        btnDemoCitizen.setOnClickListener(v -> selectDemoRole(User.ROLE_CITIZEN));
        btnDemoAdmin.setOnClickListener(v -> selectDemoRole(User.ROLE_ADMIN));
        btnDemoTech.setOnClickListener(v -> selectDemoRole(User.ROLE_TECHNICIAN));

        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        tvForgotPassword.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Informasi Akun Demo")
                .setMessage("Gunakan akun demo lokal berikut (kata sandi: fastrack123):\n\n"
                        + "• Warga: budi.santoso@warga.id\n"
                        + "• Admin: admin@fastrack.go.id\n"
                        + "• Petugas: andi.teknisi@fastrack.go.id")
                .setPositiveButton("Mengerti", null)
                .show());

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvGoRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void selectDemoRole(String roleCode) {
        updateDemoSelectorUi(roleCode);
        if (User.ROLE_ADMIN.equals(roleCode)) {
            etEmail.setText("admin@fastrack.go.id");
        } else if (User.ROLE_TECHNICIAN.equals(roleCode)) {
            etEmail.setText("andi.teknisi@fastrack.go.id");
        } else {
            etEmail.setText("budi.santoso@warga.id");
        }
        etPassword.setText("fastrack123");
    }

    private void highlightRoleByEmail(String email) {
        if (email.contains("admin")) {
            updateDemoSelectorUi(User.ROLE_ADMIN);
        } else if (email.contains("teknisi")) {
            updateDemoSelectorUi(User.ROLE_TECHNICIAN);
        } else {
            updateDemoSelectorUi(User.ROLE_CITIZEN);
        }
    }

    private void updateDemoSelectorUi(String roleCode) {
        styleDemoButton(btnDemoCitizen, iconDemoCitizen, labelDemoCitizen, User.ROLE_CITIZEN.equals(roleCode));
        styleDemoButton(btnDemoAdmin, iconDemoAdmin, labelDemoAdmin, User.ROLE_ADMIN.equals(roleCode));
        styleDemoButton(btnDemoTech, iconDemoTech, labelDemoTech, User.ROLE_TECHNICIAN.equals(roleCode));
    }

    private void styleDemoButton(View container, ImageView icon, TextView label, boolean selected) {
        container.setBackgroundResource(selected
                ? R.drawable.bg_demo_role_selected
                : R.drawable.bg_demo_role_unselected);
        int color = ContextCompat.getColor(this, selected ? R.color.primary_blue : R.color.text_secondary);
        icon.setImageTintList(ColorStateList.valueOf(color));
        label.setTextColor(color);
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            btnTogglePassword.setImageResource(R.drawable.ic_visibility_off);
        } else {
            etPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            btnTogglePassword.setImageResource(R.drawable.ic_visibility);
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        boolean remember = cbRememberMe.isChecked();

        try {
            User user = authService.login(email, password, remember);
            Toast.makeText(this, "Selamat datang, " + user.getFullName(), Toast.LENGTH_SHORT).show();
            UiFormatHelper.navigateToRoleHome(this, user);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
