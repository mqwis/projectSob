package com.example.cursq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Тело запроса создания и редактирования события.
 * Даты приходят строками ISO-8601 без зоны, например "2025-12-31T18:30:00".
 * reminderMinutes — за сколько минут до начала напомнить; null означает «без напоминания».
 */
public class EventRequest {

    private static final String DATE_TIME_REGEX = "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}(:\\d{2})?";
    private static final String DATE_TIME_MESSAGE = "Дата и время должны быть в формате 2025-12-31T18:30:00";

    @NotBlank(message = "Название события обязательно")
    @Size(max = 200, message = "Название должно быть не длиннее 200 символов")
    private String title;

    @Size(max = 2000, message = "Описание должно быть не длиннее 2000 символов")
    private String description;

    @NotBlank(message = "Дата и время события обязательны")
    @Pattern(regexp = DATE_TIME_REGEX, message = DATE_TIME_MESSAGE)
    private String dateTime;

    @Pattern(regexp = DATE_TIME_REGEX, message = DATE_TIME_MESSAGE)
    private String endDateTime;

    private boolean allDay;

    @NotBlank(message = "Место события обязательно")
    @Size(max = 200, message = "Место должно быть не длиннее 200 символов")
    private String place;

    private Integer reminderMinutes;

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

    public String getPlace() {
        return place;
    }

    public Integer getReminderMinutes() {
        return reminderMinutes;
    }
}
