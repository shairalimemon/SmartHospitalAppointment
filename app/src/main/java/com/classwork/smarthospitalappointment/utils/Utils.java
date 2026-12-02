package com.classwork.smarthospitalappointment.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class Utils {

    private Utils() { }

    private static final String KEY_FORMAT = "yyyy-MM-dd";

    /** Date key (yyyy-MM-dd) for today + plusDays. */
    public static String dateKey(int plusDays) {
        return new SimpleDateFormat(KEY_FORMAT, Locale.US).format(dayFromToday(plusDays));
    }

    /** Short weekday name such as Mon, Tue. */
    public static String dayName(int plusDays) {
        return new SimpleDateFormat("EEE", Locale.US).format(dayFromToday(plusDays));
    }

    /** Day of month such as 22. */
    public static String dayNumber(int plusDays) {
        return new SimpleDateFormat("d", Locale.US).format(dayFromToday(plusDays));
    }

    /** "2026-11-22" -> "Sun, 22 Nov". */
    public static String pretty(String key) {
        try {
            Date d = new SimpleDateFormat(KEY_FORMAT, Locale.US).parse(key);
            return new SimpleDateFormat("EEE, d MMM", Locale.US).format(d);
        } catch (ParseException e) {
            return key;
        }
    }

    /** True if the slot (for example 09:00 AM) on that date is already in the past. */
    public static boolean isPast(String dateKey, String slot) {
        try {
            Date when = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US)
                    .parse(dateKey + " " + slot);
            return when != null && when.before(new Date());
        } catch (ParseException e) {
            return false;
        }
    }

    private static Date dayFromToday(int plusDays) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, plusDays);
        return c.getTime();
    }

    /** "Dr. Ayesha Khan" -> "AK". */
    public static String initials(String name) {
        if (name == null) return "?";
        String clean = name.replace("Dr.", "").trim();
        if (clean.isEmpty()) return "?";
        String[] parts = clean.split("\\s+");
        String result = parts[0].substring(0, 1);
        if (parts.length > 1) result += parts[1].substring(0, 1);
        return result.toUpperCase(Locale.ROOT);
    }

    public static String firstName(String name) {
        if (name == null || name.trim().isEmpty()) return "";
        return name.trim().split("\\s+")[0];
    }

    public static boolean validEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    /** Short weekday name for today, e.g., "Mon". */
    public static String todayShort() {
        return dayName(0);
    }

    /** Formats a list of day names into a compact readable summary, e.g., "Mon–Fri". */
    public static String formatDaysSummary(java.util.List<String> days) {
        if (days == null || days.isEmpty()) return "No days";
        if (days.size() == 7) return "All week";
        if (days.size() == 6
                && days.contains("Mon") && days.contains("Tue") && days.contains("Wed")
                && days.contains("Thu") && days.contains("Fri") && days.contains("Sat")) {
            return "Mon–Sat";
        }
        if (days.size() == 5
                && days.contains("Mon") && days.contains("Tue") && days.contains("Wed")
                && days.contains("Thu") && days.contains("Fri")) {
            return "Mon–Fri";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < days.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(days.get(i));
        }
        return sb.toString();
    }

    /** Copies and downscales a picked doctor image URI into app internal filesDir. */
    public static String saveDoctorPhoto(Context ctx, Uri sourceUri) {
        return savePhoto(ctx, sourceUri, "doc_");
    }

    /** Copies and downscales a picked patient image URI into app internal filesDir. */
    public static String savePatientPhoto(Context ctx, Uri sourceUri) {
        return savePhoto(ctx, sourceUri, "patient_");
    }

    /** Copies and downscales a picked image URI into app internal filesDir. */
    public static String savePhoto(Context ctx, Uri sourceUri, String prefix) {
        if (ctx == null || sourceUri == null) return null;
        try {
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            try (InputStream is = ctx.getContentResolver().openInputStream(sourceUri)) {
                if (is == null) return null;
                BitmapFactory.decodeStream(is, null, bounds);
            }

            int maxDim = 512;
            int sample = 1;
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2;
            }

            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            Bitmap decoded;
            try (InputStream is = ctx.getContentResolver().openInputStream(sourceUri)) {
                if (is == null) return null;
                decoded = BitmapFactory.decodeStream(is, null, opts);
            }
            if (decoded == null) return null;

            Bitmap finalBmp = decoded;
            if (decoded.getWidth() > maxDim || decoded.getHeight() > maxDim) {
                float scale = Math.min((float) maxDim / decoded.getWidth(),
                        (float) maxDim / decoded.getHeight());
                int w = Math.max(1, Math.round(decoded.getWidth() * scale));
                int h = Math.max(1, Math.round(decoded.getHeight() * scale));
                finalBmp = Bitmap.createScaledBitmap(decoded, w, h, true);
                if (finalBmp != decoded) decoded.recycle();
            }

            String safePrefix = (prefix == null || prefix.isEmpty()) ? "img_" : prefix;
            File outFile = new File(ctx.getFilesDir(), safePrefix + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream fos = new FileOutputStream(outFile)) {
                finalBmp.compress(Bitmap.CompressFormat.JPEG, 88, fos);
            }
            finalBmp.recycle();
            return outFile.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    /** Shows doctor photo if available; otherwise falls back to initials avatar. */
    public static void bindAvatar(ImageView ivPhoto, TextView tvInitials, String photoPath, String name) {
        if (photoPath != null && !photoPath.isEmpty()) {
            File f = new File(photoPath);
            if (f.exists()) {
                Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
                if (bmp != null) {
                    ivPhoto.setImageBitmap(bmp);
                    ivPhoto.setVisibility(View.VISIBLE);
                    tvInitials.setVisibility(View.GONE);
                    return;
                }
            }
        }
        ivPhoto.setImageDrawable(null);
        ivPhoto.setVisibility(View.GONE);
        tvInitials.setVisibility(View.VISIBLE);
        tvInitials.setText(initials(name));
    }
}
