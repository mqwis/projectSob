package com.example.cursq.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Event {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter SHORT_DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM HH:mm");
    private static final String RANGE_SEPARATOR = "\u2013";

    private long id;
    private String title;
    private String description;
    private String dateTime;
    private String endDateTime;
    private boolean allDay;
    private String place;
    private long creatorId;
    private String creatorName;
    private int participantCount;
    private boolean joined;
    private Integer reminderMinutes;

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDateTime() {
        return dateTime;
    }

    public String getPlace() {
        return place;
    }

    public long getCreatorId() {
        return creatorId;
    }

    public String getCreatorName() {
        return creatorName;
    }

    public int getParticipantCount() {
        return participantCount;
    }

    public boolean isJoined() {
        return joined;
    }

    public boolean isAllDay() {
        return allDay;
    }

    /** null — напоминание не нужно. */
    public Integer getReminderMinutes() {
        return reminderMinutes;
    }

    /** Заполнять можно не только серверу: Gson пишет в поля напрямую. */
    public void setJoined(boolean joined) {
        this.joined = joined;
    }

    public void setParticipantCount(int participantCount) {
        this.participantCount = participantCount;
    }

    /** null, если сервер прислал дату в неподдерживаемом формате. */
    public LocalDateTime getStartTime() {
        return parse(dateTime);
    }

    /** null, если конец не задан. */
    public LocalDateTime getEndTime() {
        return parse(endDateTime);
    }

    public String getFormattedDate() {
        LocalDateTime start = getStartTime();
        if (start == null) {
            return dateTime == null ? "" : dateTime;
        }
        return start.format(DATE_FORMAT);
    }

    /** «19:00», «19:00–21:00» или «19:00–02.01 10:00»; для события на весь день пусто. */
    public String getFormattedTimeRange() {
        LocalDateTime start = getStartTime();
        if (start == null || allDay) {
            return "";
        }
        String from = start.format(TIME_FORMAT);
        LocalDateTime end = getEndTime();
        if (end == null) {
            return from;
        }
        String to = end.toLocalDate().equals(start.toLocalDate())
                ? end.format(TIME_FORMAT)
                : end.format(SHORT_DATE_TIME_FORMAT);
        return from + RANGE_SEPARATOR + to;
    }

    private static LocalDateTime parse(String value) {
        if (value == null) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
