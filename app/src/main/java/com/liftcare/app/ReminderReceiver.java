package com.liftcare.app;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class ReminderReceiver extends BroadcastReceiver {
    static final String CHANNEL = "liftcare_reminders";
    @Override public void onReceive(Context context, Intent intent) {
        createChannel(context);
        String title = intent.getStringExtra("title");
        String text = intent.getStringExtra("text");
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(title == null ? "یادآوری LiftCare" : title)
                .setContentText(text == null ? "موعد ثبت‌شده فرا رسیده است." : text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);
        try {
            NotificationManagerCompat.from(context).notify(intent.getAction() == null ? (int) System.currentTimeMillis() : intent.getAction().hashCode(), builder.build());
        } catch (SecurityException ignored) {}
    }
    static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "یادآوری‌های سرویس و قرارداد", NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription("یادآوری موعد سرویس آسانسورها و پایان قراردادها");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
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