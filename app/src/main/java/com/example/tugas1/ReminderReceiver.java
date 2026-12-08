package com.example.tugas1;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.Manifest;
import android.os.Build;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class ReminderReceiver extends BroadcastReceiver {

    private static final String TAG = "ReminderReceiver";
    public static final String EXTRA_TITLE = "extra_title";
    public static final String EXTRA_NOTES = "extra_notes";
    public static final String EXTRA_TIME = "extra_time";

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra(EXTRA_TITLE);
        if (title == null) return;

        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            Log.w(TAG, "Izin POST_NOTIFICATIONS belum diberikan; notifikasi dilewati");
            return;
        }

        ReminderScheduler.ensureChannel(context);

        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent contentIntent = PendingIntent.getActivity(context, 0, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String notes = intent.getStringExtra(EXTRA_NOTES);
        String time = intent.getStringExtra(EXTRA_TIME);
        String text = (notes == null || notes.isEmpty()) ? time : notes + " • " + time;

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle(title)
                        .setContentText(text)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        .setContentIntent(contentIntent)
                        .setAutoCancel(true);

        String tag = intent.getData() != null
                ? intent.getData().getLastPathSegment()
                : String.valueOf(System.currentTimeMillis());
        NotificationManagerCompat.from(context).notify(tag, 0, builder.build());
        Log.d(TAG, "Notifikasi pengingat ditampilkan: " + title);
    }
}
