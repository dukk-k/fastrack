package com.example.rizky.database;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Pengelola sesi login berbasis SharedPreferences (SRP).
 */
public class SessionManager {
    private static final String PREF_NAME = "fastrack_session";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ROLE_CODE = "role_code";
    private static final String KEY_REMEMBER_EMAIL = "remember_email";
    private static final String KEY_SAVED_EMAIL = "saved_email";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(long userId, String roleCode, boolean rememberEmail, String email) {
        SharedPreferences.Editor editor = prefs.edit()
                .putLong(KEY_USER_ID, userId)
                .putString(KEY_ROLE_CODE, roleCode)
                .putBoolean(KEY_REMEMBER_EMAIL, rememberEmail);
        if (rememberEmail && email != null) {
            editor.putString(KEY_SAVED_EMAIL, email);
        } else {
            editor.remove(KEY_SAVED_EMAIL);
        }
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getLong(KEY_USER_ID, -1L) > 0 && prefs.getString(KEY_ROLE_CODE, null) != null;
    }

    public long getLoggedInUserId() {
        return prefs.getLong(KEY_USER_ID, -1L);
    }

    public String getLoggedInRoleCode() {
        return prefs.getString(KEY_ROLE_CODE, null);
    }

    public boolean isRememberEmailEnabled() {
        return prefs.getBoolean(KEY_REMEMBER_EMAIL, true);
    }

    public String getSavedEmail() {
        return prefs.getString(KEY_SAVED_EMAIL, "");
    }

    public void clearSession() {
        prefs.edit()
                .remove(KEY_USER_ID)
                .remove(KEY_ROLE_CODE)
                .apply();
    }
}
