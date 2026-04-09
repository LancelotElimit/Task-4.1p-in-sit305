package com.example.personaleventplanner.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.personaleventplanner.R;
import com.example.personaleventplanner.data.Event;
import com.example.personaleventplanner.databinding.ItemEventBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventAdapter extends RecyclerView.Adapter<EventAdapter.EventViewHolder> {

    public interface EventActionListener {
        void onEditClicked(Event event);
        void onDeleteClicked(Event event);
    }

    private final List<Event> events = new ArrayList<>();
    private final EventActionListener actionListener;
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    public EventAdapter(EventActionListener actionListener) {
        this.actionListener = actionListener;
    }

    public void submitList(List<Event> newEvents) {
        events.clear();
        if (newEvents != null) {
            events.addAll(newEvents);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        ItemEventBinding binding = ItemEventBinding.inflate(inflater, parent, false);
        return new EventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(events.get(position));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    class EventViewHolder extends RecyclerView.ViewHolder {

        private final ItemEventBinding binding;

        EventViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Event event) {
            binding.textTitle.setText(event.getTitle());
            binding.textCategory.setText(
                    binding.getRoot().getContext().getString(R.string.category_value, event.getCategory()));
            binding.textLocation.setText(
                    binding.getRoot().getContext().getString(R.string.location_value, event.getLocation()));
            binding.textDateTime.setText(dateFormat.format(new Date(event.getEventDateTime())));

            View.OnClickListener editClickListener = view -> actionListener.onEditClicked(event);
            binding.getRoot().setOnClickListener(editClickListener);
            binding.buttonEdit.setOnClickListener(editClickListener);
            binding.buttonDelete.setOnClickListener(view -> actionListener.onDeleteClicked(event));
        }
    }
}
