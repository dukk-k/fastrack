package com.example.rizky.repository;

import com.example.rizky.model.Technician;
import com.example.rizky.model.User;

import java.util.List;

/**
 * Kontrak repository khusus entitas User (ISP & DIP).
 */
public interface UserRepository {
    User findByEmail(String email);

    User findById(long userId);

    List<Technician> findAllTechnicians();

    long insertCitizen(String fullName, String email, String phone, String password);

    boolean updateProfile(long userId, String fullName, String phone);
}
