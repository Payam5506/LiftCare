package com.liftcare.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL = "liftcare_reminders";

    @Override public void onReceive(Context context, Intent intent) {
        createChannel(context);
        String title = intent.getStringExtra("title");
        String text = intent.getStringExtra("text");
        Notification.Builder builder = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(context, CHANNEL)
                : new Notification.Builder(context);
        builder.setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title == null ? "یادآوری LiftCare" : title)
                .setContentText(text == null ? "موعد ثبت‌شده فرا رسیده است." : text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setAutoCancel(true);
        if (Build.VERSION.SDK_INT < 26) builder.setPriority(Notification.PRIORITY_HIGH);
        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            try {
                int id = intent.getAction() == null ? (int) System.currentTimeMillis() : intent.getAction().hashCode();
                manager.notify(id, builder.build());
            } catch (SecurityException ignored) {}
        }
    }

    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "یادآوری‌های سرویس و قرارداد", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("یادآوری موعد سرویس آسانسورها و پایان قراردادها");
            NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }
}

class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction()) || "android.intent.action.MY_PACKAGE_REPLACED".equals(intent.getAction())) {
            AlarmScheduler.scheduleAll(context);
        }
    }
}