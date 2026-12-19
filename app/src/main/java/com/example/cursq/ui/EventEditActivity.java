package com.example.cursq.ui;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cursq.R;
import com.example.cursq.api.ApiClient;
import com.example.cursq.api.EventApi;
import com.example.cursq.model.Event;
import com.example.cursq.model.EventRequest;
import com.example.cursq.reminder.ReminderOptions;
import com.example.cursq.storage.AuthStore;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Создание (без extra) и редактирование (с EXTRA_EVENT_ID) события. */
public class EventEditActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";

    private static final DateTimeFormatter UI_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter UI_DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter API_DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    private EventApi api;
    private TextInputEditText titleInput;
    private TextInputEditText descriptionInput;
    private TextInputEditText placeInput;
    private MaterialSwitch allDaySwitch;
    private TextView dateValue;
    private TextView pickDateHint;
    private View endRow;
    private TextView endValue;
    private View clearEndButton;
    private Spinner reminderSpinner;
    private ArrayAdapter<CharSequence> reminderAdapter;
    private Button saveButton;

    private long eventId = 0;
    private boolean allDay;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_edit);

        api = ApiClient.get(this);
        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, 0);

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        placeInput = findViewById(R.id.placeInput);
        allDaySwitch = findViewById(R.id.allDaySwitch);
        dateValue = findViewById(R.id.dateValue);
        pickDateHint = findViewById(R.id.pickDateHint);
        endRow = findViewById(R.id.endRow);
        endValue = findViewById(R.id.endValue);
        clearEndButton = findViewById(R.id.clearEndButton);
        reminderSpinner = findViewById(R.id.reminderSpinner);
        saveButton = findViewById(R.id.saveButton);

        reminderAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        reminderAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        reminderSpinner.setAdapter(reminderAdapter);

        TextView screenTitle = findViewById(R.id.screenTitle);
        screenTitle.setText(eventId == 0 ? R.string.title_new_event : R.string.title_edit_event);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        findViewById(R.id.pickDateButton).setOnClickListener(v -> pickStart());
        endValue.setOnClickListener(v -> pickEnd());
        clearEndButton.setOnClickListener(v -> {
            endDateTime = null;
            showWhen();
        });
        allDaySwitch.setOnCheckedChangeListener((button, checked) -> onAllDayChanged(checked));
        saveButton.setOnClickListener(v -> save());

        fillReminderOptions(null);
        showWhen();

        if (eventId != 0) {
            loadEvent();
        }
    }

    private void loadEvent() {
        api.getEvent(eventId).enqueue(new Callback<Event>() {
            @Override
            public void onResponse(@NonNull Call<Event> call, @NonNull Response<Event> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Event loaded = response.body();
                    // Редактировать может только создатель; сервер это тоже проверяет.
                    if (loaded.getCreatorId() != new AuthStore(EventEditActivity.this).getUserId()) {
                        Toast.makeText(EventEditActivity.this, R.string.error_not_owner,
                                Toast.LENGTH_LONG).show();
                        finish();
                        return;
                    }
                    fill(loaded);
                } else {
                    toast(ApiClient.errorMessage(response));
                    finish();
                }
            }

            @Override
            public void onFailure(@NonNull Call<Event> call, @NonNull Throwable t) {
                toast(R.string.error_network);
                finish();
            }
        });
    }

    private void fill(Event event) {
        titleInput.setText(event.getTitle());
        descriptionInput.setText(event.getDescription());
        placeInput.setText(event.getPlace());
        allDay = event.isAllDay();
        allDaySwitch.setChecked(allDay);
        startDateTime = event.getStartTime();
        endDateTime = event.getEndTime();
        fillReminderOptions(event.getReminderMinutes());
        showWhen();
    }

    private void onAllDayChanged(boolean checked) {
        Integer reminder = selectedReminderMinutes();
        allDay = checked;
        if (allDay) {
            endDateTime = null;
        }
        fillReminderOptions(reminder);
        showWhen();
    }

    /** Варианты напоминания зависят от того, весь ли день; выбор сохраняется, если он есть в новом наборе. */
    private void fillReminderOptions(Integer minutes) {
        reminderAdapter.clear();
        reminderAdapter.addAll(ReminderOptions.labels(this, allDay));
        reminderSpinner.setSelection(ReminderOptions.positionOf(allDay, minutes));
    }

    private Integer selectedReminderMinutes() {
        return ReminderOptions.minutesAt(allDay, reminderSpinner.getSelectedItemPosition());
    }

    private void pickStart() {
        pickDateTime(startDateTime, allDay, value -> {
            startDateTime = value;
            showWhen();
        });
    }

    private void pickEnd() {
        if (startDateTime == null) {
            toast(R.string.error_pick_date);
            return;
        }
        LocalDateTime initial = endDateTime != null ? endDateTime : startDateTime.plusHours(1);
        pickDateTime(initial, false, value -> {
            endDateTime = value;
            showWhen();
        });
    }

    private void pickDateTime(LocalDateTime initial, boolean dateOnly, Consumer<LocalDateTime> onPicked) {
        LocalDateTime base = initial != null ? initial : LocalDateTime.now();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            LocalDate date = LocalDate.of(year, month + 1, dayOfMonth);
            if (dateOnly) {
                onPicked.accept(date.atStartOfDay());
                return;
            }
            new TimePickerDialog(this, (timeView, hourOfDay, minute) ->
                    onPicked.accept(LocalDateTime.of(date, LocalTime.of(hourOfDay, minute))),
                    base.getHour(), base.getMinute(), true).show();
        }, base.getYear(), base.getMonthValue() - 1, base.getDayOfMonth()).show();
    }

    private void showWhen() {
        if (startDateTime == null) {
            dateValue.setText(R.string.date_not_selected);
        } else {
            dateValue.setText(startDateTime.format(allDay ? UI_DATE : UI_DATE_TIME));
        }
        pickDateHint.setText(allDay ? R.string.pick_date_hint_all_day : R.string.pick_date_hint);
        endRow.setVisibility(allDay ? View.GONE : View.VISIBLE);
        endValue.setText(endDateTime == null
                ? getString(R.string.end_not_set)
                : getString(R.string.end_value, endDateTime.format(UI_DATE_TIME)));
        clearEndButton.setVisibility(endDateTime == null ? View.GONE : View.VISIBLE);
    }

    private void save() {
        String title = text(titleInput);
        String place = text(placeInput);
        if (title.isEmpty()) {
            toast(R.string.error_fill_title);
            return;
        }
        if (place.isEmpty()) {
            toast(R.string.error_fill_place);
            return;
        }
        if (startDateTime == null) {
            toast(R.string.error_pick_date);
            return;
        }
        if (!allDay && endDateTime != null && !endDateTime.isAfter(startDateTime)) {
            toast(R.string.error_end_before_start);
            return;
        }

        LocalDateTime start = allDay ? startDateTime.toLocalDate().atStartOfDay() : startDateTime;
        String end = !allDay && endDateTime != null ? endDateTime.format(API_DATE) : null;
        EventRequest request = new EventRequest(
                title,
                text(descriptionInput),
                start.format(API_DATE),
                end,
                allDay,
                place,
                selectedReminderMinutes());

        saveButton.setEnabled(false);
        Call<Event> call = eventId == 0 ? api.createEvent(request) : api.updateEvent(eventId, request);
        call.enqueue(new Callback<Event>() {
            @Override
            public void onResponse(@NonNull Call<Event> call, @NonNull Response<Event> response) {
                saveButton.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(EventEditActivity.this, R.string.event_saved, Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    toast(ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Event> call, @NonNull Throwable t) {
                saveButton.setEnabled(true);
                toast(R.string.error_network);
            }
        });
    }

    private String text(TextInputEditText input) {
        CharSequence value = input.getText();
        return value == null ? "" : value.toString().trim();
    }

    private void toast(String message) {
        if (message != null) {
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        }
    }

    private void toast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_LONG).show();
    }
}
