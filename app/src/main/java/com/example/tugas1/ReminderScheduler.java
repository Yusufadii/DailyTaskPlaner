package com.example.tugas1;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public final class ReminderScheduler {

    private static final String TAG = "ReminderScheduler";
    public static final String CHANNEL_ID = "task_reminders";
    private static final String ACTION_FIRE_REMINDER = "com.example.tugas1.ACTION_FIRE_REMINDER";

    private ReminderScheduler() {
    }

    public static boolean schedule(Context context, Task task) {
        long triggerAt = toMillis(task.getDate(), task.getTime());
        if (triggerAt <= System.currentTimeMillis()) {
            Log.d(TAG, "Waktu pengingat sudah lewat atau tidak valid (" + task.getDate() + " "
                    + task.getTime() + "), tidak dijadwalkan");
            return false;
        }
        ensureChannel(context);
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, triggerAt, buildPendingIntent(context, task));
        Log.d(TAG, "Pengingat dijadwalkan untuk \"" + task.getTitle() + "\" pada "
                + task.getDate() + " " + task.getTime());
        return true;
    }

    public static void cancel(Context context, Task task) {
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        alarmManager.cancel(buildPendingIntent(context, task));
    }

    private static PendingIntent buildPendingIntent(Context context, Task task) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ACTION_FIRE_REMINDER);
        intent.setData(Uri.parse("tugas1://reminder/" + task.getId()));
        intent.putExtra(ReminderReceiver.EXTRA_TITLE, task.getTitle());
        intent.putExtra(ReminderReceiver.EXTRA_NOTES, task.getNotes());
        intent.putExtra(ReminderReceiver.EXTRA_TIME, task.getDate() + " " + task.getTime());
        return PendingIntent.getBroadcast(context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static long toMillis(String date, String time) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                    .parse(date + " " + time)
                    .getTime();
        } catch (ParseException e) {
            Log.w(TAG, "Format tanggal/jam tidak valid: " + date + " " + time);
            return -1;
        }
    }

    public static void ensureChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.channel_name),
                    NotificationManager.IMPORTANCE_HIGH);
            channel.setDescription(context.getString(R.string.channel_desc));
            manager.createNotificationChannel(channel);
        }
    }
}
