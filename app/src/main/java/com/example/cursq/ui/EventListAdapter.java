package com.example.cursq.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cursq.R;
import com.example.cursq.model.Event;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventListAdapter extends RecyclerView.Adapter<EventListAdapter.EventViewHolder> {

    public interface OnEventClick {
        void onClick(Event event);
    }

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d");
    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("LLL", new Locale("ru"));

    private final List<Event> items = new ArrayList<>();
    private final OnEventClick listener;

    public EventListAdapter(OnEventClick listener) {
        this.listener = listener;
    }

    public void submit(List<Event> events) {
        items.clear();
        if (events != null) {
            items.addAll(events);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {

        private final TextView dayNumberText;
        private final TextView monthText;
        private final TextView titleText;
        private final TextView dateText;
        private final TextView placeText;
        private final TextView participantsText;
        private final TextView joinedText;

        EventViewHolder(@NonNull View itemView) {
            super(itemView);
            dayNumberText = itemView.findViewById(R.id.dayNumberText);
            monthText = itemView.findViewById(R.id.monthText);
            titleText = itemView.findViewById(R.id.titleText);
            dateText = itemView.findViewById(R.id.dateText);
            placeText = itemView.findViewById(R.id.placeText);
            participantsText = itemView.findViewById(R.id.participantsText);
            joinedText = itemView.findViewById(R.id.joinedText);
        }

        void bind(Event event, OnEventClick listener) {
            LocalDateTime start = event.getStartTime();
            if (start != null) {
                dayNumberText.setText(start.format(DAY));
                monthText.setText(start.format(MONTH));
                dateText.setText(event.isAllDay()
                        ? itemView.getContext().getString(R.string.all_day)
                        : event.getFormattedTimeRange());
            } else {
                dayNumberText.setText(R.string.date_unknown_short);
                monthText.setText("");
                dateText.setText("");
            }
            titleText.setText(event.getTitle());
            placeText.setText(event.getPlace());
            participantsText.setText(itemView.getContext()
                    .getString(R.string.participants_count, event.getParticipantCount()));
            joinedText.setVisibility(event.isJoined() ? View.VISIBLE : View.GONE);
            itemView.setOnClickListener(v -> listener.onClick(event));
        }
    }
}
