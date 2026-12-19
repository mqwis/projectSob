package com.example.cursq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cursq.R;
import com.example.cursq.api.ApiClient;
import com.example.cursq.api.EventApi;
import com.example.cursq.model.Event;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** «Мои события»: созданные мной и те, на которые я записан. */
public class MyEventsActivity extends AppCompatActivity {

    private final EventListAdapter adapter = new EventListAdapter(this::openDetails);
    private EventApi api;
    private TabLayout tabLayout;
    private View emptyBlock;
    private TextView emptyText;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_events);

        api = ApiClient.get(this);
        emptyBlock = findViewById(R.id.emptyBlock);
        emptyText = findViewById(R.id.emptyText);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.backButton).setOnClickListener(v -> finish());

        RecyclerView list = findViewById(R.id.eventsList);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_created));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_joined));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                load(tab.getPosition() == 1);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
                load(tab.getPosition() == 1);
            }
        });

        load(false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (tabLayout != null) {
            load(tabLayout.getSelectedTabPosition() == 1);
        }
    }

    private void load(boolean joined) {
        progressBar.setVisibility(View.VISIBLE);
        emptyBlock.setVisibility(View.GONE);
        Call<List<Event>> call = joined ? api.getJoinedEvents() : api.getMyEvents();
        call.enqueue(new Callback<List<Event>>() {
            @Override
            public void onResponse(@NonNull Call<List<Event>> call, @NonNull Response<List<Event>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    adapter.submit(response.body());
                    emptyBlock.setVisibility(response.body().isEmpty() ? View.VISIBLE : View.GONE);
                } else {
                    String message = ApiClient.errorMessage(response);
                    emptyText.setText(message == null ? getString(R.string.error_unknown) : message);
                    emptyBlock.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Event>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                emptyText.setText(R.string.error_network);
                emptyBlock.setVisibility(View.VISIBLE);
            }
        });
    }

    private void openDetails(Event event) {
        Intent intent = new Intent(this, EventDetailsActivity.class);
        intent.putExtra(EventDetailsActivity.EXTRA_EVENT_ID, event.getId());
        startActivity(intent);
    }
}
