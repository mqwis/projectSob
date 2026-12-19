package com.example.cursq.storage;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Учёт событий, для которых напоминание поставлено в системе. */
public class ReminderSettings {

    private static final String PREFS = "reminders";
    private static final String KEY_SCHEDULED = "scheduled_events";

    private final SharedPreferences prefs;

    public ReminderSettings(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public Set<Long> getScheduledEvents() {
        Set<String> raw = prefs.getStringSet(KEY_SCHEDULED, Collections.emptySet());
        Set<Long> ids = new HashSet<>();
        for (String value : raw) {
            ids.add(Long.parseLong(value));
        }
        return ids;
    }

    public void addScheduled(long eventId) {
        Set<String> raw = new HashSet<>(prefs.getStringSet(KEY_SCHEDULED, Collections.emptySet()));
        raw.add(String.valueOf(eventId));
        prefs.edit().putStringSet(KEY_SCHEDULED, raw).apply();
    }

    public void removeScheduled(long eventId) {
        Set<String> raw = new HashSet<>(prefs.getStringSet(KEY_SCHEDULED, Collections.emptySet()));
        raw.remove(String.valueOf(eventId));
        prefs.edit().putStringSet(KEY_SCHEDULED, raw).apply();
    }
}
