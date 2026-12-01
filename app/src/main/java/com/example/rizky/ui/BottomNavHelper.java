package com.example.rizky.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.rizky.R;

/**
 * Mengatur navigasi dan highlight aktif pada floating pill bottom navigation per role.
 */
public final class BottomNavHelper {

    public static final int TAB_HOME = 0;
    public static final int TAB_REPORTS = 1;
    public static final int TAB_CREATE_OR_ASSIGN = 2;
    public static final int TAB_STATS_OR_HISTORY = 3;
    public static final int TAB_PROFILE = 4;

    private BottomNavHelper() {
    }

    public static void setupCitizenNav(Activity activity, View navRoot, int activeTab) {
        View home = navRoot.findViewById(R.id.navCitizenHome);
        View reports = navRoot.findViewById(R.id.navCitizenReports);
        View create = navRoot.findViewById(R.id.navCitizenCreate);
        View profile = navRoot.findViewById(R.id.navCitizenProfile);

        styleTab(activity, navRoot.findViewById(R.id.iconCitizenHome),
                navRoot.findViewById(R.id.labelCitizenHome), activeTab == TAB_HOME);
        styleTab(activity, navRoot.findViewById(R.id.iconCitizenReports),
                navRoot.findViewById(R.id.labelCitizenReports), activeTab == TAB_REPORTS);
        styleTab(activity, navRoot.findViewById(R.id.iconCitizenCreate),
                navRoot.findViewById(R.id.labelCitizenCreate), activeTab == TAB_CREATE_OR_ASSIGN);
        styleTab(activity, navRoot.findViewById(R.id.iconCitizenProfile),
                navRoot.findViewById(R.id.labelCitizenProfile), activeTab == TAB_PROFILE);

        home.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_HOME, CitizenHomeActivity.class));
        reports.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_REPORTS, CitizenReportsActivity.class));
        create.setOnClickListener(v -> activity.startActivity(new Intent(activity, CreateReportActivity.class)));
        profile.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_PROFILE, ProfileActivity.class));
    }

    public static void setupAdminNav(Activity activity, View navRoot, int activeTab) {
        View home = navRoot.findViewById(R.id.navAdminHome);
        View reports = navRoot.findViewById(R.id.navAdminReports);
        View assign = navRoot.findViewById(R.id.navAdminAssign);
        View stats = navRoot.findViewById(R.id.navAdminStats);
        View profile = navRoot.findViewById(R.id.navAdminProfile);

        styleTab(activity, navRoot.findViewById(R.id.iconAdminHome),
                navRoot.findViewById(R.id.labelAdminHome), activeTab == TAB_HOME);
        styleTab(activity, navRoot.findViewById(R.id.iconAdminReports),
                navRoot.findViewById(R.id.labelAdminReports), activeTab == TAB_REPORTS);
        styleTab(activity, navRoot.findViewById(R.id.iconAdminAssign),
                navRoot.findViewById(R.id.labelAdminAssign), activeTab == TAB_CREATE_OR_ASSIGN);
        styleTab(activity, navRoot.findViewById(R.id.iconAdminStats),
                navRoot.findViewById(R.id.labelAdminStats), activeTab == TAB_STATS_OR_HISTORY);
        styleTab(activity, navRoot.findViewById(R.id.iconAdminProfile),
                navRoot.findViewById(R.id.labelAdminProfile), activeTab == TAB_PROFILE);

        home.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_HOME, AdminHomeActivity.class));
        reports.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_REPORTS, AdminReportsActivity.class));
        assign.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_CREATE_OR_ASSIGN, AdminAssignTechnicianActivity.class));
        stats.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_STATS_OR_HISTORY, AdminStatisticsActivity.class));
        profile.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_PROFILE, ProfileActivity.class));
    }

    public static void setupTechnicianNav(Activity activity, View navRoot, int activeTab) {
        View home = navRoot.findViewById(R.id.navTechHome);
        View tasks = navRoot.findViewById(R.id.navTechTasks);
        View history = navRoot.findViewById(R.id.navTechHistory);
        View profile = navRoot.findViewById(R.id.navTechProfile);

        styleTab(activity, navRoot.findViewById(R.id.iconTechHome),
                navRoot.findViewById(R.id.labelTechHome), activeTab == TAB_HOME);
        styleTab(activity, navRoot.findViewById(R.id.iconTechTasks),
                navRoot.findViewById(R.id.labelTechTasks), activeTab == TAB_REPORTS);
        styleTab(activity, navRoot.findViewById(R.id.iconTechHistory),
                navRoot.findViewById(R.id.labelTechHistory), activeTab == TAB_STATS_OR_HISTORY);
        styleTab(activity, navRoot.findViewById(R.id.iconTechProfile),
                navRoot.findViewById(R.id.labelTechProfile), activeTab == TAB_PROFILE);

        home.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_HOME, TechnicianHomeActivity.class));
        tasks.setOnClickListener(v -> {
            if (activeTab == TAB_REPORTS) {
                return;
            }
            Intent intent = new Intent(activity, TechnicianTasksActivity.class);
            intent.putExtra(TechnicianTasksActivity.EXTRA_FILTER, "semua");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
        });
        history.setOnClickListener(v -> {
            if (activeTab == TAB_STATS_OR_HISTORY) {
                return;
            }
            Intent intent = new Intent(activity, TechnicianTasksActivity.class);
            intent.putExtra(TechnicianTasksActivity.EXTRA_FILTER, "selesai");
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activity.startActivity(intent);
        });
        profile.setOnClickListener(v -> openIfNotActive(activity, activeTab, TAB_PROFILE, ProfileActivity.class));
    }

    private static void openIfNotActive(Activity activity, int activeTab, int targetTab, Class<?> targetActivity) {
        if (activeTab == targetTab) {
            return;
        }
        Intent intent = new Intent(activity, targetActivity);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
    }

    private static void styleTab(Activity activity, ImageView icon, TextView label, boolean active) {
        int color = ContextCompat.getColor(activity, active ? R.color.primary_blue : R.color.text_secondary);
        icon.setImageTintList(ColorStateList.valueOf(color));
        label.setTextColor(color);
    }
}
