package com.example.rizky.service;

import com.example.rizky.database.SessionManager;
import com.example.rizky.model.User;
import com.example.rizky.repository.UserRepository;

/**
 * Service autentikasi dan manajemen profil pengguna (SRP & DIP: bergantung pada UserRepository).
 */
public class AuthService {
    private final UserRepository userRepository;
    private final SessionManager sessionManager;

    public AuthService(UserRepository userRepository, SessionManager sessionManager) {
        this.userRepository = userRepository;
        this.sessionManager = sessionManager;
    }

    public User login(String email, String password, boolean rememberEmail) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email wajib diisi.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Kata sandi wajib diisi.");
        }
        User user = userRepository.findByEmail(email.trim());
        if (user == null || !user.matchesPassword(password)) {
            throw new IllegalArgumentException("Email atau kata sandi tidak sesuai.");
        }
        sessionManager.saveSession(user.getId(), user.getRoleCode(), rememberEmail, user.getEmail());
        return user;
    }

    public User registerCitizen(String fullName, String email, String phone,
                                String password, String confirmPassword) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap wajib diisi.");
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@") || !email.contains(".")) {
            throw new IllegalArgumentException("Masukkan format email yang valid.");
        }
        if (phone == null || phone.trim().length() < 8) {
            throw new IllegalArgumentException("Nomor telepon minimal 8 digit.");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Kata sandi minimal 8 karakter.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Konfirmasi kata sandi tidak cocok.");
        }
        if (userRepository.findByEmail(email.trim()) != null) {
            throw new IllegalArgumentException("Email sudah terdaftar. Silakan masuk.");
        }
        long id = userRepository.insertCitizen(fullName.trim(), email.trim(), phone.trim(), password);
        if (id <= 0) {
            throw new IllegalStateException("Gagal menyimpan data pendaftaran.");
        }
        User registered = userRepository.findById(id);
        if (registered != null) {
            sessionManager.saveSession(registered.getId(), registered.getRoleCode(), true, registered.getEmail());
        }
        return registered;
    }

    public User getCurrentUser() {
        if (!sessionManager.isLoggedIn()) {
            return null;
        }
        User user = userRepository.findById(sessionManager.getLoggedInUserId());
        if (user == null) {
            sessionManager.clearSession();
        }
        return user;
    }

    public User updateProfile(long userId, String fullName, String phone) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama lengkap tidak boleh kosong.");
        }
        if (phone == null || phone.trim().length() < 8) {
            throw new IllegalArgumentException("Nomor telepon minimal 8 digit.");
        }
        boolean updated = userRepository.updateProfile(userId, fullName.trim(), phone.trim());
        if (!updated) {
            throw new IllegalStateException("Gagal memperbarui profil.");
        }
        return userRepository.findById(userId);
    }

    public void logout() {
        sessionManager.clearSession();
    }
}
