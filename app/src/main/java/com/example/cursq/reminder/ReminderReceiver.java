package com.example.cursq.reminder;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.example.cursq.R;
import com.example.cursq.ui.EventDetailsActivity;

/** Срабатывает по будильнику, поставленному при записи на событие, и показывает уведомление. */
public class ReminderReceiver extends BroadcastReceiver {

    public static final String EXTRA_EVENT_ID = "event_id";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_PLACE = "place";
    public static final String EXTRA_DATE = "date";
    public static final String EXTRA_TIME = "time";

    public static final String CHANNEL_ID = "event_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        long eventId = intent.getLongExtra(EXTRA_EVENT_ID, 0);
        if (eventId == 0) {
            return;
        }
        String title = intent.getStringExtra(EXTRA_TITLE);
        String place = intent.getStringExtra(EXTRA_PLACE);
        String date = intent.getStringExtra(EXTRA_DATE);
        String time = intent.getStringExtra(EXTRA_TIME);

        createChannel(context);

        Intent open = new Intent(context, EventDetailsActivity.class)
                .putExtra(EventDetailsActivity.EXTRA_EVENT_ID, eventId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(context, (int) eventId, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String when = (date == null ? "" : date) + " " + (time == null ? "" : time);
        String text = place == null || place.isEmpty()
                ? when.trim()
                : context.getString(R.string.notification_text, when.trim(), place);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title == null ? context.getString(R.string.notification_title) : title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contentIntent);

        if (canPostNotifications(context)) {
            NotificationManagerCompat.from(context).notify((int) eventId, builder.build());
        }
    }

    private static boolean canPostNotifications(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true;
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED;
    }

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) {
            return;
        }
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT);
        channel.setDescription(context.getString(R.string.notification_channel_description));
        manager.createNotificationChannel(channel);
    }
}
