package com.example.cursq.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "date_time", nullable = false)
    private LocalDateTime dateTime;

    @Column(name = "end_date_time")
    private LocalDateTime endDateTime;

    @Column(name = "all_day", nullable = false, columnDefinition = "boolean not null default false")
    private boolean allDay;

    @Column(name = "reminder_minutes")
    private Integer reminderMinutes;

    @Column(name = "place", length = 200)
    private String place;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_id", nullable = false)
    private User creator;

    protected Event() {
    }

    public Event(String title, String description, String place, User creator) {
        this.title = title;
        this.description = description;
        this.place = place;
        this.creator = creator;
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

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public LocalDateTime getEndDateTime() {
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

    public User getCreator() {
        return creator;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void changeSchedule(LocalDateTime start, LocalDateTime end, boolean allDay, Integer reminderMinutes) {
        this.dateTime = start;
        this.endDateTime = end;
        this.allDay = allDay;
        this.reminderMinutes = reminderMinutes;
    }

    public void setPlace(String place) {
        this.place = place;
    }
}
