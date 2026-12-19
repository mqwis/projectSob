package com.example.cursq.reminder;

import android.content.Context;

import com.example.cursq.R;

import java.util.Objects;

/**
 * Варианты напоминания: для обычного события и для события на весь день.
 * В каждом массиве минуты и подписи стоят на одинаковых позициях; null — без напоминания.
 */
public final class ReminderOptions {

    private static final Integer[] TIMED_MINUTES = {
            null, 0, 5, 15, 30, 60, 120, 1440, 2880, 10080};
    private static final int[] TIMED_LABELS = {
            R.string.reminder_none, R.string.reminder_at_start, R.string.reminder_5_minutes,
            R.string.reminder_15_minutes, R.string.reminder_30_minutes, R.string.reminder_one_hour,
            R.string.reminder_2_hours, R.string.reminder_one_day, R.string.reminder_2_days,
            R.string.reminder_week};

    private static final Integer[] ALL_DAY_MINUTES = {null, 0, 1440, 2880, 10080};
    private static final int[] ALL_DAY_LABELS = {
            R.string.reminder_none, R.string.reminder_on_day, R.string.reminder_one_day,
            R.string.reminder_2_days, R.string.reminder_week};

    private ReminderOptions() {
    }

    public static Integer minutesAt(boolean allDay, int position) {
        return (allDay ? ALL_DAY_MINUTES : TIMED_MINUTES)[position];
    }

    /** Позиция варианта; если минут нет в наборе, возвращается 0 — «без напоминания». */
    public static int positionOf(boolean allDay, Integer minutes) {
        Integer[] options = allDay ? ALL_DAY_MINUTES : TIMED_MINUTES;
        for (int i = 0; i < options.length; i++) {
            if (Objects.equals(options[i], minutes)) {
                return i;
            }
        }
        return 0;
    }

    public static CharSequence[] labels(Context context, boolean allDay) {
        int[] ids = allDay ? ALL_DAY_LABELS : TIMED_LABELS;
        CharSequence[] labels = new CharSequence[ids.length];
        for (int i = 0; i < ids.length; i++) {
            labels[i] = context.getString(ids[i]);
        }
        return labels;
    }
}
