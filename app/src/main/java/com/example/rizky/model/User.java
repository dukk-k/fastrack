package com.example.rizky.model;

/**
 * Abstract parent class untuk seluruh aktor FasTrack (Warga, Admin, Petugas).
 * Menerapkan Abstraction, Encapsulation, Inheritance, Polymorphism, serta Liskov Substitution Principle (LSP).
 */
public abstract class User {
    public static final String ROLE_CITIZEN = "CITIZEN";
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_TECHNICIAN = "TECHNICIAN";

    private long id;
    private String fullName;
    private String email;
    private String phone;
    private String password;
    private String avatarKey;

    protected User(long id, String fullName, String email, String phone, String password, String avatarKey) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.avatarKey = avatarKey;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAvatarKey() {
        return avatarKey;
    }

    public void setAvatarKey(String avatarKey) {
        this.avatarKey = avatarKey;
    }

    public abstract String getRoleCode();

    public abstract String getRoleDisplayName();

    public abstract String getDashboardSummaryTitle();

    public abstract String getExtraLabel();

    public abstract String getExtraValue();

    public boolean canManageReports() {
        return false;
    }

    public boolean canHandleAssignments() {
        return false;
    }

    public boolean matchesPassword(String rawPassword) {
        return rawPassword != null && rawPassword.equals(this.password);
    }
}
