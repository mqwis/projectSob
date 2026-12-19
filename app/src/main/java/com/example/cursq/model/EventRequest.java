package com.example.cursq.model;

public class EventRequest {

    private final String title;
    private final String description;
    private final String dateTime;
    private final String endDateTime;
    private final boolean allDay;
    private final String place;
    private final Integer reminderMinutes;

    public EventRequest(String title, String description, String dateTime, String endDateTime,
                        boolean allDay, String place, Integer reminderMinutes) {
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.endDateTime = endDateTime;
        this.allDay = allDay;
        this.place = place;
        this.reminderMinutes = reminderMinutes;
    }
}
