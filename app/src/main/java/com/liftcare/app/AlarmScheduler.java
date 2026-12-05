package com.liftcare.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.Calendar;
import java.util.Locale;

public final class AlarmScheduler {
    private static final String DB_NAME = "liftcare.db";
    private AlarmScheduler() {}

    public static void scheduleAll(Context context) {
        // Keep this version in sync with MainActivity.DB (currently 6).
        SQLiteOpenHelper helper = new SQLiteOpenHelper(context, DB_NAME, null, 6) {
            public void onCreate(SQLiteDatabase db) {}
            public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
        };
        SQLiteDatabase db = null;
        try {
            db = helper.getReadableDatabase();
            scheduleTable(context, db, "services", "date", "elevator", "موعد سرویس آسانسور");
            scheduleTable(context, db, "contracts", "end_date", "code", "پایان قرارداد نگهداری");
            scheduleTable(context, db, "elevators", "next_service", "name", "سرویس دوره‌ای آسانسور");
        } catch (Exception ignored) {
        } finally {
            if (db != null) db.close();
            helper.close();
        }
    }

    private static void scheduleTable(Context c, SQLiteDatabase db, String table, String dateCol, String titleCol, String title) {
        Cursor cur = null;
        try {
            cur = db.rawQuery("SELECT id," + dateCol + "," + titleCol + " FROM " + table, null);
            while (cur.moveToNext()) {
                int id = cur.getInt(0);
                String date = cur.isNull(1) ? "" : cur.getString(1);
                String subject = cur.isNull(2) ? "" : cur.getString(2);
                cancel(c, table, id, false);
                cancel(c, table, id, true);
                Calendar due = parseDate(date);
                if (due == null) continue;
                String detail = subject.trim().isEmpty() ? title : subject.trim();
                Calendar before = (Calendar) due.clone();
                before.add(Calendar.DAY_OF_MONTH, -1);
                set(c, table, id, true, before, "یادآوری فردا", title + " برای " + detail);
                set(c, table, id, false, due, "موعد امروز", title + " برای " + detail);
            }
        } catch (Exception ignored) {
        } finally {
            if (cur != null) cur.close();
        }
    }

    private static void set(Context c, String table, int row, boolean before, Calendar day, String heading, String text) {
        Calendar at = (Calendar) day.clone();
        at.set(Calendar.HOUR_OF_DAY, 9);
        at.set(Calendar.MINUTE, 0);
        at.set(Calendar.SECOND, 0);
        at.set(Calendar.MILLISECOND, 0);
        if (at.getTimeInMillis() <= System.currentTimeMillis()) return;
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("com.payam.liftcare.REMINDER." + table + "." + row + "." + (before ? "before" : "due"));
        i.putExtra("title", heading);
        i.putExtra("text", text);
        PendingIntent pi = PendingIntent.getBroadcast(c, requestCode(table, row, before), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.getTimeInMillis(), pi);
    }

    public static void cancelRecord(Context c, String table, int row) { cancel(c, table, row, false); cancel(c, table, row, true); }

    private static void cancel(Context c, String table, int row, boolean before) {
        Intent i = new Intent(c, ReminderReceiver.class);
        i.setAction("com.payam.liftcare.REMINDER." + table + "." + row + "." + (before ? "before" : "due"));
        PendingIntent pi = PendingIntent.getBroadcast(c, requestCode(table, row, before), i,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pi != null) {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(pi);
            pi.cancel();
        }
    }

    private static int requestCode(String table, int row, boolean before) {
        return (table + ":" + row + ":" + before).hashCode() & 0x7fffffff;
    }

    private static Calendar parseDate(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.isEmpty()) return null;
        StringBuilder normalized = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '۰' && ch <= '۹') ch = (char) ('0' + ch - '۰');
            else if (ch >= '٠' && ch <= '٩') ch = (char) ('0' + ch - '٠');
            normalized.append(ch);
        }
        String[] p = normalized.toString().split("[./\\\\-]");
        if (p.length != 3) return null;
        try {
            int a = Integer.parseInt(p[0].trim());
            int b = Integer.parseInt(p[1].trim());
            int d = Integer.parseInt(p[2].trim());
            int y, m, day;
            if (p[0].trim().length() == 4) { y = a; m = b; day = d; }
            else { day = a; m = b; y = d; }
            if (y < 1700) {
                int[] g = jalaliToGregorian(y, m, day);
                y = g[0]; m = g[1]; day = g[2];
            }
            Calendar cal = Calendar.getInstance();
            cal.clear();
            cal.setLenient(false);
            cal.set(y, m - 1, day, 9, 0, 0);
            cal.getTimeInMillis();
            return cal;
        } catch (Exception e) {
            return null;
        }
    }

    private static int[] jalaliToGregorian(int jy, int jm, int jd) {
        jy -= 979;
        int days = 365 * jy + (jy / 33) * 8 + ((jy % 33 + 3) / 4) + 78 + jd;
        for (int i = 1; i < jm; i++) days += (i <= 6 ? 31 : 30);
        int gy = 1600 + 400 * (days / 146097);
        days %= 146097;
        boolean leap = true;
        if (days > 36524) {
            days--;
            gy += 100 * (days / 36524);
            days %= 36524;
            if (days >= 365) days++;
            else leap = false;
        }
        gy += 4 * (days / 1461);
        days %= 1461;
        if (days > 365) {
            gy += (days - 1) / 365;
            days = (days - 1) % 365;
            leap = false;
        }
        int gd = days + 1;
        int[] mdays = {0,31,(leap || (gy % 4 == 0 && gy % 100 != 0) || gy % 400 == 0) ? 29 : 28,31,30,31,30,31,31,30,31,30,31};
        int gm = 1;
        while (gm <= 12 && gd > mdays[gm]) { gd -= mdays[gm]; gm++; }
        return new int[]{gy, gm, gd};
    }
}