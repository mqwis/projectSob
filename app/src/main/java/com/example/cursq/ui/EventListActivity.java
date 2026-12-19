package com.example.cursq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.cursq.R;
import com.example.cursq.api.ApiClient;
import com.example.cursq.api.EventApi;
import com.example.cursq.model.Event;
import com.example.cursq.reminder.ReminderReceiver;
import com.example.cursq.reminder.ReminderScheduler;
import com.example.cursq.storage.AuthStore;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EventListActivity extends AppCompatActivity {

    private final EventListAdapter eventsAdapter = new EventListAdapter(this::openDetails);
    private EventApi api;
    private AuthStore authStore;
    private SwipeRefreshLayout swipeRefresh;
    private ProgressBar progressBar;
    private View emptyBlock;
    private TextView emptyText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);

        api = ApiClient.get(this);
        authStore = new AuthStore(this);
        if (!authStore.isLoggedIn()) {
            openLogin();
            return;
        }

        swipeRefresh = findViewById(R.id.swipeRefresh);
        progressBar = findViewById(R.id.progressBar);
        emptyBlock = findViewById(R.id.emptyBlock);
        emptyText = findViewById(R.id.emptyText);

        RecyclerView list = findViewById(R.id.eventsList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(eventsAdapter);

        ImageButton menuButton = findViewById(R.id.menuButton);
        menuButton.setOnClickListener(this::showMenu);

        swipeRefresh.setOnRefreshListener(this::loadEvents);
        findViewById(R.id.createButton).setOnClickListener(v -> {
            Intent intent = new Intent(this, EventEditActivity.class);
            startActivity(intent);
        });

        ReminderReceiver.createChannel(this);
        requestReminderPermissions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (authStore.isLoggedIn()) {
            loadEvents();
            restoreReminders();
        }
    }

    private void showMenu(View anchor) {
        PopupMenu popup = new PopupMenu(this, anchor);
        getMenuInflater().inflate(R.menu.menu_events, popup.getMenu());
        popup.setOnMenuItemClickListener(this::onMenuItemSelected);
        popup.show();
    }

    private boolean onMenuItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_my_events) {
            startActivity(new Intent(this, MyEventsActivity.class));
            return true;
        }
        if (id == R.id.action_logout) {
            authStore.clear();
            openLogin();
            return true;
        }
        return false;
    }

    private void loadEvents() {
        swipeRefresh.setRefreshing(false);
        progressBar.setVisibility(View.VISIBLE);
        api.getEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(@NonNull Call<List<Event>> call, @NonNull Response<List<Event>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    eventsAdapter.submit(response.body());
                    emptyBlock.setVisibility(response.body().isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    toast(ApiClient.errorMessage(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Event>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                toast(getString(R.string.error_network));
            }
        });
    }

    /**
     * Напоминания живут в системном будильнике, а не в базе, поэтому после перезапуска
     * приложения их нужно восстановить по списку событий, на которые пользователь записан.
     */
    private void restoreReminders() {
        api.getJoinedEvents().enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(@NonNull Call<List<Event>> call, @NonNull Response<List<Event>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    return;
                }
                ReminderScheduler scheduler = new ReminderScheduler(EventListActivity.this);
                for (Event event : response.body()) {
                    scheduler.schedule(event);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Event>> call, @NonNull Throwable t) {
                // Молча: это фоновая операция, основная загрузка уже показала ошибку.
            }
        });
    }

    private void requestReminderPermissions() {
        ReminderScheduler scheduler = new ReminderScheduler(this);
        if (scheduler.canScheduleExact()) {
            return;
        }
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setMessage(R.string.reminder_permission_missing)
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    Intent settingsIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                            .setData(android.net.Uri.parse("package:" + getPackageName()));
                    startActivity(settingsIntent);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void openDetails(Event event) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, event.getId());
        startActivity(intent);
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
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
