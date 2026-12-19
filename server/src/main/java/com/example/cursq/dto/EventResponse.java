package com.example.cursq.dto;

import com.example.cursq.entity.Event;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EventResponse {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private final Long id;
    private final String title;
    private final String description;
    private final String dateTime;
    private final String endDateTime;
    private final boolean allDay;
    private final Integer reminderMinutes;
    private final String place;
    private final Long creatorId;
    private final String creatorName;
    private final int participantCount;
    private final boolean joined;

    public EventResponse(Event event, int participantCount, boolean joined) {
        this.id = event.getId();
        this.title = event.getTitle();
        this.description = event.getDescription();
        this.dateTime = format(event.getDateTime());
        this.endDateTime = format(event.getEndDateTime());
        this.allDay = event.isAllDay();
        this.reminderMinutes = event.getReminderMinutes();
        this.place = event.getPlace();
        this.creatorId = event.getCreator().getId();
        this.creatorName = event.getCreator().getName();
        this.participantCount = participantCount;
        this.joined = joined;
    }

    private static String format(LocalDateTime value) {
        return value == null ? null : value.format(FORMAT);
    }

    public Long getId() {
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

    public String getEndDateTime() {
        return endDateTime;
    }

    public boolean isAllDay() {
        return allDay;
    }

    public Integer getReminderMinutes() {
        return reminderMinutes;
    }

    public String getPlace() {
        return place;
    }

    public Long getCreatorId() {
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
}
