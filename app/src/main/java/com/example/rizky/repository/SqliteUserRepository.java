package com.example.rizky.repository;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.rizky.database.DatabaseHelper;
import com.example.rizky.model.Admin;
import com.example.rizky.model.Citizen;
import com.example.rizky.model.Technician;
import com.example.rizky.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementasi UserRepository berbasis SQLite.
 */
public class SqliteUserRepository implements UserRepository {
    private final DatabaseHelper dbHelper;

    public SqliteUserRepository(DatabaseHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    @Override
    public User findByEmail(String email) {
        if (email == null) {
            return null;
        }
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "LOWER(email) = LOWER(?)",
                new String[]{email.trim()},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return mapCursorToUser(cursor);
            }
        }
        return null;
    }

    @Override
    public User findById(long userId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "id = ?",
                new String[]{String.valueOf(userId)},
                null, null, null)) {
            if (cursor.moveToFirst()) {
                return mapCursorToUser(cursor);
            }
        }
        return null;
    }

    @Override
    public List<Technician> findAllTechnicians() {
        List<Technician> list = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_USERS,
                null,
                "role_code = ?",
                new String[]{User.ROLE_TECHNICIAN},
                null, null, "full_name ASC")) {
            while (cursor.moveToNext()) {
                User user = mapCursorToUser(cursor);
                if (user instanceof Technician) {
                    list.add((Technician) user);
                }
            }
        }
        return list;
    }

    @Override
    public long insertCitizen(String fullName, String email, String phone, String password) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("email", email.trim());
        cv.put("phone", phone.trim());
        cv.put("password", password);
        cv.put("role_code", User.ROLE_CITIZEN);
        cv.put("avatar_key", "citizen");
        cv.put("extra_info", "");
        return db.insert(DatabaseHelper.TABLE_USERS, null, cv);
    }

    @Override
    public boolean updateProfile(long userId, String fullName, String phone) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("full_name", fullName.trim());
        cv.put("phone", phone.trim());
        int rows = db.update(DatabaseHelper.TABLE_USERS, cv, "id = ?",
                new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    private User mapCursorToUser(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        String fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name"));
        String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
        String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
        String password = cursor.getString(cursor.getColumnIndexOrThrow("password"));
        String roleCode = cursor.getString(cursor.getColumnIndexOrThrow("role_code"));
        String avatarKey = cursor.getString(cursor.getColumnIndexOrThrow("avatar_key"));
        String extraInfo = cursor.getString(cursor.getColumnIndexOrThrow("extra_info"));

        if (User.ROLE_ADMIN.equals(roleCode)) {
            return new Admin(id, fullName, email, phone, password, avatarKey, extraInfo);
        } else if (User.ROLE_TECHNICIAN.equals(roleCode)) {
            return new Technician(id, fullName, email, phone, password, avatarKey, extraInfo);
        }
        return new Citizen(id, fullName, email, phone, password, avatarKey);
    }
}
