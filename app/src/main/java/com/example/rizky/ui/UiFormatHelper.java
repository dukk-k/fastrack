package com.example.rizky.ui;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.rizky.R;
import com.example.rizky.model.ReportStatus;
import com.example.rizky.model.User;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Helper pemformatan UI bersama (tanggal, badge status, gambar lokal, dan navigasi role).
 */
public final class UiFormatHelper {

    private static final Locale ID_LOCALE = new Locale("id", "ID");

    private UiFormatHelper() {
    }

    public static String formatDate(long timestamp) {
        if (timestamp <= 0) {
            return "-";
        }
        return new SimpleDateFormat("dd MMM yyyy", ID_LOCALE).format(new Date(timestamp));
    }

    public static String formatShortDate(long timestamp) {
        if (timestamp <= 0) {
            return "-";
        }
        return new SimpleDateFormat("dd MMM", ID_LOCALE).format(new Date(timestamp));
    }

    public static String formatDateTime(long timestamp) {
        if (timestamp <= 0) {
            return "-";
        }
        return new SimpleDateFormat("dd MMM yyyy, HH:mm", ID_LOCALE).format(new Date(timestamp));
    }

    public static void styleStatusBadge(TextView badge, ReportStatus status) {
        badge.setText(status.getIndonesianLabel());
        switch (status) {
            case PENDING:
            case IN_PROGRESS:
                badge.setBackgroundResource(R.drawable.bg_pill_warning);
                badge.setTextColor(ContextCompat.getColor(badge.getContext(), R.color.on_warning_container));
                break;
            case ACCEPTED:
            case ASSIGNED:
                badge.setBackgroundResource(R.drawable.bg_pill_light_blue);
                badge.setTextColor(ContextCompat.getColor(badge.getContext(), R.color.on_light_blue));
                break;
            case COMPLETED:
                badge.setBackgroundResource(R.drawable.bg_pill_success);
                badge.setTextColor(ContextCompat.getColor(badge.getContext(), R.color.on_success_container));
                break;
            case REJECTED:
                badge.setBackgroundResource(R.drawable.bg_pill_danger);
                badge.setTextColor(ContextCompat.getColor(badge.getContext(), R.color.on_danger_container));
                break;
        }
    }

    public static void bindPhoto(ImageView imageView, String photoPath, String category) {
        if (photoPath != null && photoPath.startsWith("/")) {
            File file = new File(photoPath);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap);
                    return;
                }
            }
        }
        if ("sample_lamp".equals(photoPath) || "Lampu Jalan Mati".equals(category)) {
            imageView.setImageResource(R.drawable.img_damage_lamp);
        } else if ("sample_drain".equals(photoPath) || "Drainase Tersumbat".equals(category)) {
            imageView.setImageResource(R.drawable.img_damage_drain);
        } else if ("sample_road".equals(photoPath) || "Jalan Rusak".equals(category)) {
            imageView.setImageResource(R.drawable.img_damage_road);
        } else {
            imageView.setImageResource(R.drawable.img_damage_facility);
        }
    }

    public static void bindAvatar(ImageView imageView, String avatarKey) {
        if ("admin".equals(avatarKey)) {
            imageView.setImageResource(R.drawable.ic_avatar_admin);
        } else if ("tech".equals(avatarKey)) {
            imageView.setImageResource(R.drawable.ic_avatar_tech);
        } else {
            imageView.setImageResource(R.drawable.ic_avatar_citizen);
        }
    }

    public static void navigateToRoleHome(Activity activity, User user) {
        Class<?> target;
        if (user.canManageReports()) {
            target = AdminHomeActivity.class;
        } else if (user.canHandleAssignments()) {
            target = TechnicianHomeActivity.class;
        } else {
            target = CitizenHomeActivity.class;
        }
        Intent intent = new Intent(activity, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(intent);
        activity.finish();
    }
}
