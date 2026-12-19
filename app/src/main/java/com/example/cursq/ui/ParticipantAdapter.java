package com.example.cursq.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cursq.R;
import com.example.cursq.model.Participant;

import java.util.ArrayList;
import java.util.List;

public class ParticipantAdapter extends RecyclerView.Adapter<ParticipantAdapter.ParticipantViewHolder> {

    private final List<Participant> items = new ArrayList<>();

    public void submit(List<Participant> participants) {
        items.clear();
        if (participants != null) {
            items.addAll(participants);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ParticipantViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_participant, parent, false);
        return new ParticipantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ParticipantViewHolder holder, int position) {
        Participant participant = items.get(position);
        holder.avatarText.setText(initials(participant.getName(), participant.getLogin()));
        holder.nameText.setText(participant.getName());
        holder.loginText.setText("@" + participant.getLogin());
    }

    /** Первая буква имени и фамилии, либо две буквы логина. */
    private static String initials(String name, String login) {
        String source = name == null || name.trim().isEmpty() ? login : name;
        if (source == null || source.trim().isEmpty()) {
            return "?";
        }
        String[] parts = source.trim().split("\\s+");
        StringBuilder result = new StringBuilder();
        result.append(Character.toUpperCase(parts[0].charAt(0)));
        if (parts.length > 1) {
            result.append(Character.toUpperCase(parts[1].charAt(0)));
        }
        return result.toString();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ParticipantViewHolder extends RecyclerView.ViewHolder {

        private final TextView avatarText;
        private final TextView nameText;
        private final TextView loginText;

        ParticipantViewHolder(@NonNull View itemView) {
            super(itemView);
            avatarText = itemView.findViewById(R.id.avatarText);
            nameText = itemView.findViewById(R.id.nameText);
            loginText = itemView.findViewById(R.id.loginText);
        }
    }
}
