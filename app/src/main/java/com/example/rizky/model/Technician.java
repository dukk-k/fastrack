package com.example.rizky.model;

/**
 * Representasi aktor Petugas Lapangan / Teknisi yang mengerjakan perbaikan fasilitas.
 */
public class Technician extends User {
    private String specialty;

    public Technician(long id, String fullName, String email, String phone, String password, String avatarKey, String specialty) {
        super(id, fullName, email, phone, password, avatarKey != null ? avatarKey : "tech");
        this.specialty = specialty != null && !specialty.isEmpty()
                ? specialty
                : "Teknisi Lapangan Umum";
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    @Override
    public String getRoleCode() {
        return ROLE_TECHNICIAN;
    }

    @Override
    public String getRoleDisplayName() {
        return "Petugas Lapangan";
    }

    @Override
    public String getDashboardSummaryTitle() {
        return "Ringkasan Tugas";
    }

    @Override
    public String getExtraLabel() {
        return "Keahlian Lapangan";
    }

    @Override
    public String getExtraValue() {
        return specialty;
    }

    @Override
    public boolean canHandleAssignments() {
        return true;
    }
}
