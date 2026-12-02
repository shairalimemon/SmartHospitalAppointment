package com.classwork.smarthospitalappointment.utils;

import android.util.Patterns;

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
}
