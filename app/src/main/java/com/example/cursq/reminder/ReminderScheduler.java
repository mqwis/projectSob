package com.example.cursq.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.example.cursq.R;
import com.example.cursq.model.Event;
import com.example.cursq.storage.ReminderSettings;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

/** Планирование и отмена локальных уведомлений о событиях через AlarmManager. */
public class ReminderScheduler {

    /** Для события на весь день напоминание отсчитывается от этого времени дня. */
    private static final LocalTime ALL_DAY_BASE_TIME = LocalTime.of(9, 0);

    private final Context context;
    private final AlarmManager alarmManager;
    private final ReminderSettings settings;

    public ReminderScheduler(Context context) {
        this.context = context.getApplicationContext();
        this.alarmManager = (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
        this.settings = new ReminderSettings(this.context);
    }

    /** Ставит напоминание за интервал, выбранный при создании события; без интервала лишь снимает старое. */
    public void schedule(Event event) {
        cancel(event.getId());

        Integer minutes = event.getReminderMinutes();
        LocalDateTime start = event.getStartTime();
        if (minutes == null || start == null) {
            return;
        }
        LocalDateTime base = event.isAllDay() ? start.toLocalDate().atTime(ALL_DAY_BASE_TIME) : start;
        long triggerAt = base.minusMinutes(minutes)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        if (triggerAt <= System.currentTimeMillis()) {
            return;
        }

        PendingIntent intent = pendingIntent(event,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (canScheduleExact()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent);
        } else {
            // Без разрешения на точные будильники система может сдвинуть время срабатывания.
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent);
        }
        settings.addScheduled(event.getId());
    }

    public void cancel(long eventId) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(context, requestCode(eventId), intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pending != null) {
            alarmManager.cancel(pending);
            pending.cancel();
        }
        settings.removeScheduled(eventId);
    }

    public boolean canScheduleExact() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return true;
        }
        return alarmManager.canScheduleExactAlarms();
    }

    private PendingIntent pendingIntent(Event event, int flags) {
        String time = event.isAllDay()
                ? context.getString(R.string.all_day)
                : event.getFormattedTimeRange();
        Intent intent = new Intent(context, ReminderReceiver.class)
                .putExtra(ReminderReceiver.EXTRA_EVENT_ID, event.getId())
                .putExtra(ReminderReceiver.EXTRA_TITLE, event.getTitle())
                .putExtra(ReminderReceiver.EXTRA_PLACE, event.getPlace())
                .putExtra(ReminderReceiver.EXTRA_DATE, event.getFormattedDate())
                .putExtra(ReminderReceiver.EXTRA_TIME, time);
        return PendingIntent.getBroadcast(context, requestCode(event.getId()), intent, flags);
    }

    private static int requestCode(long eventId) {
        return (int) (eventId % Integer.MAX_VALUE);
    }
}
