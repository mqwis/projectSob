package com.example.cursq.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cursq.R;
import com.example.cursq.api.ApiClient;
import com.example.cursq.api.EventApi;
import com.example.cursq.model.Event;
import com.example.cursq.model.Participant;
import com.example.cursq.reminder.ReminderScheduler;
import com.example.cursq.storage.AuthStore;
import com.google.android.material.button.MaterialButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT_ID = "event_id";

    private final ParticipantAdapter participantsAdapter = new ParticipantAdapter();

    private EventApi api;
    private ReminderScheduler scheduler;

    private TextView titleText;
    private TextView creatorText;
    private TextView dateText;
    private TextView placeText;
    private TextView descriptionText;
    private TextView participantsEmpty;
    private View ownerActions;
    private MaterialButton joinButton;
    private ProgressBar progressBar;

    private long eventId;
    private Event event;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_details);

        eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, 0);
        api = ApiClient.get(this);
        scheduler = new ReminderScheduler(this);

        titleText = findViewById(R.id.titleText);
        creatorText = findViewById(R.id.creatorText);
        dateText = findViewById(R.id.dateText);
        placeText = findViewById(R.id.placeText);
        descriptionText = findViewById(R.id.descriptionText);
        participantsEmpty = findViewById(R.id.participantsEmpty);
        ownerActions = findViewById(R.id.ownerActions);
        joinButton = findViewById(R.id.joinButton);
        progressBar = findViewById(R.id.progressBar);

        RecyclerView participantsList = findViewById(R.id.participantsList);
        participantsList.setLayoutManager(new LinearLayoutManager(this));
        participantsList.setAdapter(participantsAdapter);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        joinButton.setOnClickListener(v -> toggleJoin());
        findViewById(R.id.editButton).setOnClickListener(v -> openEditor());
        findViewById(R.id.deleteButton).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadEvent();
    }

    private void loadEvent() {
        progressBar.setVisibility(View.VISIBLE);
        api.getEvent(eventId).enqueue(new Callback<Event>() {
            @Override
            public void onResponse(@NonNull Call<Event> call, @NonNull Response<Event> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    event = response.body();
                    // Время могло измениться на сервере — переставляем напоминание под актуальные данные.
                    if (event.isJoined()) {
                        scheduler.schedule(event);
                    }
                    render();
                    loadParticipants();
                } else {
                    toast(ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Event> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                toast(R.string.error_network);
            }
        });
    }

    private void render() {
        titleText.setText(event.getTitle());
        creatorText.setText(getString(R.string.creator_label, event.getCreatorName()));
        dateText.setText(formatWhen());
        placeText.setText(event.getPlace());
        descriptionText.setText(event.getDescription());

        joinButton.setVisibility(View.VISIBLE);
        joinButton.setText(event.isJoined() ? R.string.action_cancel_join : R.string.action_join);
        int tint = event.isJoined() ? R.color.joined_green : R.color.indigo_500;
        joinButton.setBackgroundTintList(ColorStateList.valueOf(getColor(tint)));

        boolean isCreator = event.getCreatorId() == new AuthStore(this).getUserId();
        ownerActions.setVisibility(isCreator ? View.VISIBLE : View.GONE);
    }

    private String formatWhen() {
        String date = event.getFormattedDate();
        String time = event.isAllDay() ? getString(R.string.all_day) : event.getFormattedTimeRange();
        return date + " · " + time;
    }

    private void loadParticipants() {
        api.getParticipants(eventId).enqueue(new Callback<List<Participant>>() {
            @Override
            public void onResponse(@NonNull Call<List<Participant>> call,
                                   @NonNull Response<List<Participant>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    participantsAdapter.submit(response.body());
                    participantsEmpty.setVisibility(
                            response.body().isEmpty() ? View.VISIBLE : View.GONE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Participant>> call, @NonNull Throwable t) {
                participantsEmpty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void toggleJoin() {
        if (event == null) {
            return;
        }
        joinButton.setEnabled(false);
        if (event.isJoined()) {
            api.leave(eventId).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                    joinButton.setEnabled(true);
                    if (response.isSuccessful()) {
                        scheduler.cancel(eventId);
                        loadEvent();
                    } else {
                        toast(ApiClient.errorMessage(response));
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                    joinButton.setEnabled(true);
                    toast(R.string.error_network);
                }
            });
        } else {
            api.join(eventId).enqueue(new Callback<Void>() {
                @Override
                public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                    joinButton.setEnabled(true);
                    if (response.isSuccessful()) {
                        planReminder(event);
                        loadEvent();
                    } else {
                        toast(ApiClient.errorMessage(response));
                    }
                }

                @Override
                public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                    joinButton.setEnabled(true);
                    toast(R.string.error_network);
                }
            });
        }
    }

    /** После записи ставим напоминание, если его выбрали при создании события. */
    private void planReminder(Event target) {
        if (target.getReminderMinutes() == null) {
            return;
        }
        scheduler.schedule(target);
        Toast.makeText(this, R.string.reminder_planned, Toast.LENGTH_SHORT).show();
    }

    private void openEditor() {
        Intent intent = new Intent(this, EventEditActivity.class);
        intent.putExtra(EventEditActivity.EXTRA_EVENT_ID, eventId);
        startActivity(intent);
    }

    private void confirmDelete() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.dialog_delete_title)
                .setMessage(R.string.dialog_delete_message)
                .setPositiveButton(R.string.action_yes, (dialog, which) -> deleteEvent())
                .setNegativeButton(R.string.action_no, null)
                .show();
    }

    private void deleteEvent() {
        api.deleteEvent(eventId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    scheduler.cancel(eventId);
                    finish();
                } else {
                    toast(ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                toast(R.string.error_network);
            }
        });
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
