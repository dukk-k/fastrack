package com.example.rizky.model;

/**
 * Representasi aktor Admin Dinas yang meninjau laporan warga dan menugaskan petugas.
 */
public class Admin extends User {
    private String department;

    public Admin(long id, String fullName, String email, String phone, String password, String avatarKey, String department) {
        super(id, fullName, email, phone, password, avatarKey != null ? avatarKey : "admin");
        this.department = department != null && !department.isEmpty()
                ? department
                : "Dinas Pekerjaan Umum & Tata Kota";
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getRoleCode() {
        return ROLE_ADMIN;
    }

    @Override
    public String getRoleDisplayName() {
        return "Admin Dinas";
    }

    @Override
    public String getDashboardSummaryTitle() {
        return "Ringkasan Operasional";
    }

    @Override
    public String getExtraLabel() {
        return "Unit Kerja";
    }

    @Override
    public String getExtraValue() {
        return department;
    }

    @Override
    public boolean canManageReports() {
        return true;
    }
}
