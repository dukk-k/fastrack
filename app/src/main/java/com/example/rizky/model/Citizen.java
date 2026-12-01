package com.example.rizky.model;

/**
 * Representasi aktor Warga yang melaporkan dan memantau kerusakan fasilitas umum.
 */
public class Citizen extends User {

    public Citizen(long id, String fullName, String email, String phone, String password, String avatarKey) {
        super(id, fullName, email, phone, password, avatarKey != null ? avatarKey : "citizen");
    }

    @Override
    public String getRoleCode() {
        return ROLE_CITIZEN;
    }

    @Override
    public String getRoleDisplayName() {
        return "Warga Terdaftar";
    }

    @Override
    public String getDashboardSummaryTitle() {
        return "Ringkasan Laporan";
    }

    @Override
    public String getExtraLabel() {
        return "Status Keanggotaan";
    }

    @Override
    public String getExtraValue() {
        return "Pelapor Aktif Komunitas";
    }
}
